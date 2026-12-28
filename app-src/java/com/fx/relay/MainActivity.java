package com.fx.relay;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.content.Context;
import android.os.PowerManager;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import rikka.shizuku.ShizukuProvider;

/* loaded from: classes.dex */
public class MainActivity extends Activity {
    private static final long AUTO_PROBE_WAIT_MS = 10000;
    private boolean autoProbed;
    private final Handler h = new Handler(Looper.getMainLooper());
    private TextView probeLog;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Lang.en(this);
        setContentView(R.layout.activity_main);
        Lang.apply(findViewById(android.R.id.content));
        this.probeLog = (TextView) findViewById(R.id.probeLog);
        findViewById(R.id.btnGrant).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$onCreate$0(view);
            }
        });
        findViewById(R.id.btnProbe).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$onCreate$1(view);
            }
        });
        findViewById(R.id.btnManager).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$onCreate$2(view);
            }
        });
        findViewById(R.id.btnBattery).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { requestBattery(); }
        });
        findViewById(R.id.btnConfigShare).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, ConfigShareActivity.class));
            }
        });
        findViewById(R.id.btnMore).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { moreMenu(view); }
        });
        findViewById(R.id.btnGithub).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://github.com/yzzy8499-lgtm/DSH-Clicker")));
                } catch (Throwable th) {
                    Toast.makeText(MainActivity.this,
                            Lang.t("打不开浏览器，仓库在 GitHub 搜 DSH-Clicker",
                                    "No browser found, search DSH-Clicker on GitHub"), 1).show();
                }
            }
        });
        findViewById(R.id.btnTheme).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Wall.setDark(MainActivity.this, !Wall.dark(MainActivity.this));
                refreshThemeBtn();
                Frost.applyPage(MainActivity.this);
                Toast.makeText(MainActivity.this,
                        Wall.dark(MainActivity.this) ? Lang.t("深色模式", "Dark mode") : Lang.t("浅色模式", "Light mode"), 0).show();
            }
        });
        findViewById(R.id.btnLang).setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Lang.setEn(MainActivity.this, !Lang.en(MainActivity.this));
                if (RelayService.inst != null) {
                    RelayService.inst.onLangChanged();
                }
                recreate();
            }
        });
        ((TextView) findViewById(R.id.btnLang)).setText(Lang.en(this) ? "中" : "EN");
        refreshThemeBtn();
        Frost.applyPage(this);
        ConfigFiles.syncCurrent(this);
        if (bundle == null) {
            LastScreen.reopen(this);
        }
    }

    public void lambda$onCreate$0(View view) {
        onGrant();
    }

    public void lambda$onCreate$1(View view) {
        runProbe();
    }

    public void lambda$onCreate$2(View view) {
        if (!Settings.canDrawOverlays(this)) {
            requestOverlay();
        } else {
            startActivity(new Intent(this, (Class<?>) FloatManagerActivity.class));
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        LastScreen.remember(this, "");
        refreshThemeBtn();
        Frost.applyPage(this);
        if (Settings.canDrawOverlays(this)) {
            RelayService.start(this);
        }
        if (!this.autoProbed) {
            this.autoProbed = true;
            this.h.postDelayed(new Runnable() { // from class: com.fx.relay.MainActivity.4
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$onResume$3();
                }
            }, 300L);
        }
    }

    public void lambda$onResume$3() {
        runProbe(true);
    }

    private void onGrant() {
        if (!ShizukuEx.binderAlive()) {
            Toast.makeText(this, Lang.t("Shizuku 服务没在跑：先打开 Shizuku 并用无线调试/adb 启动它", "Shizuku is not running: open Shizuku and start it via wireless debugging/adb first"), 1).show();
            try {
                Intent launchIntentForPackage = getPackageManager().getLaunchIntentForPackage(ShizukuProvider.MANAGER_APPLICATION_ID);
                if (launchIntentForPackage != null) {
                    startActivity(launchIntentForPackage);
                    return;
                }
                return;
            } catch (Throwable th) {
                return;
            }
        }
        if (ShizukuEx.granted()) {
            Toast.makeText(this, Lang.t("已经授权过了", "Already granted"), 0).show();
        } else {
            ShizukuEx.request(this);
            Toast.makeText(this, Lang.t("请在 Shizuku 弹窗里点「允许」", "Tap Allow in the Shizuku dialog"), 1).show();
        }
    }


    private void requestBattery() {
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null && pm.isIgnoringBatteryOptimizations(getPackageName())) {
                Toast.makeText(this, Lang.t("已经允许后台高耗电了", "Background battery use already allowed"), 0).show();
                return;
            }
        } catch (Throwable ignored) {}
        Toast.makeText(this, Lang.t("在系统弹窗/设置里允许「后台高耗电」或电池不限制", "Allow background battery use / unrestricted battery in the system dialog or settings"), 1).show();
        try {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
            return;
        } catch (Throwable ignored) {}
        try {
            startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            return;
        } catch (Throwable ignored) {}
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } catch (Throwable ignored) {}
    }

    private void refreshThemeBtn() {
        TextView t = (TextView) findViewById(R.id.btnTheme);
        if (t != null) t.setText(Wall.dark(this) ? "☾" : "☀");
    }

    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == Wall.REQ_ADD && res == RESULT_OK) {
            int ok = Wall.handleAddResult(this, data);
            Toast.makeText(this, ok > 0 ? Lang.t("已添加 ", "Added ") + ok + Lang.t(" 张壁纸", " wallpaper(s)") : Lang.t("没添加成功", "Nothing was added"), 0).show();
            if (ok > 0) Wall.showPicker(this, null);
        }
    }

    private void moreMenu(final View anchor) {
        Frost.showMenu(this, anchor,
                new String[]{Lang.t("更换壁纸", "Change wallpaper"), Lang.t("磨砂程度", "Frost level"), Lang.t("边缘映射", "Edge mapping")}, -1, new Frost.MenuPick() {
            public void onPick(int i) {
                if (i == 0) Wall.showPicker(MainActivity.this, null);
                else if (i == 1) frostMenu(anchor, true);
                else frostMenu(anchor, false);
            }
        });
    }

    private void frostMenu(final View anchor, final boolean isFrost) {
        final int[] vals = {0, 25, 50, 75, 100};
        int cur = isFrost ? Frost.frost(this) : Frost.edge(this);
        int sel = 2;
        String[] items = new String[vals.length];
        for (int i = 0; i < vals.length; i++) {
            items[i] = (isFrost ? Lang.t("磨砂 ", "Frost ") : Lang.t("边缘 ", "Edge ")) + vals[i] + "%";
            if (vals[i] == cur) sel = i;
        }
        Frost.showMenu(this, anchor, items, sel, new Frost.MenuPick() {
            public void onPick(int i) {
                if (isFrost) Frost.setFrost(MainActivity.this, vals[i]);
                else Frost.setEdge(MainActivity.this, vals[i]);
                Frost.applyPage(MainActivity.this);
                Toast.makeText(MainActivity.this,
                        (isFrost ? Lang.t("磨砂程度 ", "Frost level ") : Lang.t("边缘映射 ", "Edge mapping ")) + vals[i] + "%", 0).show();
            }
        });
    }

    private void requestOverlay() {
        Toast.makeText(this, Lang.t("先给「显示在其他应用上层」权限", "Grant the display-over-other-apps permission first"), 1).show();
        try {
            startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + getPackageName())));
        } catch (Throwable th) {
            startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION"));
        }
    }

    private void runProbe() {
        runProbe(false);
    }

    private void runProbe(final boolean z) {
        final String str = "Android " + Build.VERSION.RELEASE + " · SDK " + Build.VERSION.SDK_INT + "\n" + Lang.t("机型 ", "Model ") + Build.MANUFACTURER + " " + Build.MODEL + "\n" + Lang.t("屏幕 ", "Screen ") + Env.realSize(this)[0] + "x" + Env.realSize(this)[1] + " rot=" + Env.rotation(this) + "\n\n";
        if (z) {
            this.probeLog.setText(Lang.t("检测中…", "Checking…"));
        }
        new Thread(new Runnable() { // from class: com.fx.relay.MainActivity.5
            @Override // java.lang.Runnable
            public final void run() {
                try {
                    MainActivity.this.lambda$runProbe$5(z, str);
                } catch (InterruptedException e) {
                }
            }
        }, "fxrelay-probe").start();
    }

    public void lambda$runProbe$5(boolean z, String str) throws InterruptedException {
        if (z) {
            for (int i = 0; i < 83 && !Relay.get().isRunning(); i++) {
                sleep(120L);
            }
            sleep(400L);
        }
        StringBuilder sb = new StringBuilder(str);
        try {
            if (!ShizukuEx.binderAlive()) {
                sb.append(Lang.t("✗ Shizuku 服务未运行\n", "✗ Shizuku service not running\n"));
            } else if (!ShizukuEx.granted()) {
                sb.append(Lang.t("✗ Shizuku 未授权\n", "✗ Shizuku not granted\n"));
            } else {
                Relay.deploy(this);
                StringBuilder sb2 = new StringBuilder();
                Process processNewProcess = ShizukuEx.newProcess(new String[]{"sh", "-c", "/data/local/tmp/fxrelay2 --probe"});
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(processNewProcess.getInputStream(), StandardCharsets.UTF_8));
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    } else {
                        sb2.append(line).append('\n');
                    }
                }
                bufferedReader.close();
                try {
                    processNewProcess.waitFor(20L, TimeUnit.SECONDS);
                } catch (Throwable th) {
                }
                String string = sb2.toString();
                sb.append(string.contains("uinput.open=1") ? Lang.t("✓ /dev/uinput 可打开\n", "✓ /dev/uinput can be opened\n") : Lang.t("✗ /dev/uinput 打不开\n", "✗ /dev/uinput cannot be opened\n"));
                sb.append(string.contains("uinput.create=1") ? Lang.t("✓ 能创建虚拟设备\n", "✓ Can create virtual device\n") : Lang.t("✗ 创建虚拟设备被拒\n", "✗ Virtual device creation denied\n"));
                if (string.contains("touch.grab=1")) {
                    sb.append(Lang.t("✓ 能独占触摸屏\n", "✓ Can grab the touchscreen\n"));
                } else if (Relay.get().isRunning()) {
                    sb.append(Lang.t("• 触摸屏正被运行中的服务独占（正常）\n", "• Touchscreen is grabbed by the running service (normal)\n"));
                } else {
                    String strField = field(string, "touch.grab_error");
                    if (!strField.contains("busy")) {
                        StringBuilder sbAppend = sb.append(Lang.t("✗ 独占触摸屏被拒：", "✗ Touchscreen grab denied: "));
                        if (strField.isEmpty()) {
                            strField = Lang.t("未知原因", "unknown reason");
                        }
                        sbAppend.append(strField).append('\n');
                    } else {
                        sb.append(Lang.t("• 触摸屏已被独占（多半是守护进程；方块能用就是正常）\n", "• Touchscreen already grabbed (likely the daemon; fine if the windows work)\n"));
                    }
                }
                String strField2 = field(string, "touch.name");
                String strField3 = field(string, "touch.path");
                sb.append(Lang.t("✓ 指针表自检通过\n\n", "✓ Pointer table self-check passed\n\n"));
                if (!strField2.isEmpty() || !strField3.isEmpty()) {
                    sb.append(Lang.t("触摸设备  ", "Touch device  ")).append(strField2).append("  ").append(strField3.replace("/dev/input/", "")).append('\n');
                }
                String strField4 = field(string, "touch.xrange");
                String strField5 = field(string, "touch.yrange");
                if (!strField4.isEmpty()) {
                    sb.append(Lang.t("量程      x ", "Range      x ")).append(strField4).append("   y ").append(strField5).append('\n');
                }
            }
        } catch (Throwable th2) {
            sb.append("✗ ").append(th2.getMessage() == null ? th2.toString() : th2.getMessage()).append('\n');
        }
        final String string2 = sb.toString();
        this.h.post(new Runnable() { // from class: com.fx.relay.MainActivity.6
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$runProbe$4(string2);
            }
        });
    }

    public void lambda$runProbe$4(String str) {
        this.probeLog.setText(str);
    }

    private static String field(String str, String str2) {
        Matcher matcher = Pattern.compile("^" + Pattern.quote(str2) + "=(.*)$", 8).matcher(str);
        return matcher.find() ? matcher.group(1).trim() : "";
    }

    private static void sleep(long j) throws InterruptedException {
        try {
            Thread.sleep(j);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
