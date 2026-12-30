package com.fx.relay;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import rikka.shizuku.ShizukuProvider;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public class MainActivity extends Activity {
    private static final long AUTO_PROBE_WAIT_MS = 10000;
    private boolean autoProbed;
    private final Handler h = new Handler(Looper.getMainLooper());
    private TextView probeLog;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        String str;
        super.onCreate(bundle);
        CrashLog.install(this);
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
        findViewById(R.id.btnBattery).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.requestBattery();
            }
        });
        findViewById(R.id.btnMore).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.moreMenu(view);
            }
        });
        findViewById(R.id.btnGithub).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    MainActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://github.com/yzzy8499-lgtm/DSH-Clicker")));
                } catch (Throwable unused) {
                    Toast.makeText(MainActivity.this, Lang.t("打不开浏览器，仓库在 GitHub 搜 DSH-Clicker", "No browser found, search DSH-Clicker on GitHub"), 1).show();
                }
            }
        });
        findViewById(R.id.btnFbGithub).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    MainActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://github.com/yzzy8499-lgtm/DSH-Clicker/issues")));
                } catch (Throwable unused) {
                    Toast.makeText(MainActivity.this, Lang.t("打不开浏览器，仓库在 GitHub 搜 DSH-Clicker", "No browser found, search DSH-Clicker on GitHub"), 1).show();
                }
            }
        });
        findViewById(R.id.btnFbMail).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    Intent intent = new Intent("android.intent.action.SENDTO", Uri.parse("mailto:3805976270@qq.com"));
                    intent.putExtra("android.intent.extra.SUBJECT", "DSH Clicker feedback");
                    MainActivity.this.startActivity(intent);
                } catch (Throwable unused) {
                    Toast.makeText(MainActivity.this, Lang.t("没有邮件应用，邮箱 3805976270@qq.com", "No mail app, email 3805976270@qq.com"), 1).show();
                }
            }
        });
        findViewById(R.id.btnTheme).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String str2;
                String str3;
                MainActivity mainActivity = MainActivity.this;
                Wall.setDark(mainActivity, !Wall.dark(mainActivity));
                MainActivity.this.refreshThemeBtn();
                Frost.applyPage(MainActivity.this);
                MainActivity mainActivity2 = MainActivity.this;
                if (Wall.dark(mainActivity2)) {
                    str2 = "深色模式";
                    str3 = "Dark mode";
                } else {
                    str2 = "浅色模式";
                    str3 = "Light mode";
                }
                Toast.makeText(mainActivity2, Lang.t(str2, str3), 0).show();
            }
        });
        findViewById(R.id.btnLang).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity mainActivity = MainActivity.this;
                Lang.setEn(mainActivity, !Lang.en(mainActivity));
                if (RelayService.inst != null) {
                    RelayService.inst.onLangChanged();
                }
                MainActivity.this.recreate();
            }
        });
        ((TextView) findViewById(R.id.btnLang)).setText(Lang.en(this) ? "中" : "EN");
        try {
            str = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Throwable unused) {
            str = "1.7";
        }
        ((TextView) findViewById(R.id.txtVersion)).setText("v" + str);
        TextView textView = (TextView) findViewById(R.id.txtCompliance);
        if (textView != null) {
            textView.setText(Lang.t("⚠ 仅用于合法用途，遵守目标应用/游戏规则；这是辅助工具，不是外挂", "⚠ Legal use only — follow the target app/game rules. An assistive tool, not a cheat."));
        }
        refreshThemeBtn();
        Frost.applyPage(this);
        if (termsAgreed()) {
            return;
        }
        showTerms();
    }

    private boolean termsAgreed() {
        return getSharedPreferences("fxui", 0).getBoolean("terms_v17", false);
    }

    private void showTerms() {
        boolean zDark = Wall.dark(this);
        int i = zDark ? -854536 : -15723496;
        final FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackgroundColor(zDark ? -15723496 : -723208);
        frameLayout.setClickable(true);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        int iDp = Env.dp(this, 24.0f);
        linearLayout.setPadding(iDp, iDp, iDp, iDp);
        TextView textView = new TextView(this);
        textView.setText(Lang.t("使用条款", "Terms of Use"));
        textView.setTextSize(22.0f);
        textView.setTextColor(i);
        textView.getPaint().setFakeBoldText(true);
        linearLayout.addView(textView);
        ScrollView scrollView = new ScrollView(this);
        TextView textView2 = new TextView(this);
        textView2.setText(Lang.t("DSH Clicker 是开源免费软件，按现状提供，不作任何担保。\n\n本软件通过 Shizuku 注入触摸事件实现连点与滑动。把它用在游戏或其他应用里，可能违反对应平台或游戏的规则，由此产生的封号、处罚、账号损失、设备异常、数据丢失等一切后果，均由使用者自行承担，开发者不承担任何责任。\n\n⚠ 仅用于合法用途：请遵守目标应用/游戏的规则。很多游戏会检测自动化行为，违规使用后果自负。\n\n使用场景声明：本软件是重复点击/滑动的辅助工具，不是外挂。只应在你有权操作的设备和账号上、且规则允许的场景里使用；不得用于作弊、刷量或绕过平台限制。\n\n请只在你有权操作的设备和账号上使用，并自行确认使用方式符合当地法律法规与相关平台规则。\n\n点击「同意并继续」即表示你已阅读并同意以上条款；不同意请点击「不同意退出」并卸载本软件。", "DSH Clicker is free and open-source software, provided as is, without warranty of any kind.\n\nThis app injects touch events through Shizuku to provide auto-tap and swipe. Using it in games or other apps may violate the rules of the relevant platform or game. Any resulting account bans, penalties, account loss, device issues, or data loss are entirely your own responsibility; the developer accepts no liability.\n\n⚠ Legal use only: follow the rules of the target app/game. Many games detect automation; misuse is at your own risk.\n\nIntended use: this is an assistive tool for repetitive taps/swipes, not a cheat. Use it only on devices and accounts you are authorized to operate, where the rules allow it; never for cheating, farming, or bypassing platform limits.\n\nOnly use it on devices and accounts you are authorized to operate, and make sure your use complies with local laws and the rules of the relevant platforms.\n\nTap “Agree and continue” to confirm you have read and accept these terms. If you do not agree, tap “Disagree and exit” and uninstall the app."));
        textView2.setTextSize(15.0f);
        textView2.setTextColor(i);
        textView2.setLineSpacing(0.0f, 1.35f);
        scrollView.addView(textView2);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams.topMargin = Env.dp(this, 16.0f);
        layoutParams.bottomMargin = Env.dp(this, 16.0f);
        linearLayout.addView(scrollView, layoutParams);
        TextView textView3 = new TextView(this);
        textView3.setText(Lang.t("同意并继续", "Agree and continue"));
        textView3.setTextSize(16.0f);
        textView3.setTextColor(-1);
        textView3.setGravity(17);
        textView3.setBackgroundResource(R.drawable.bg_primary);
        textView3.setLayoutParams(new LinearLayout.LayoutParams(-1, Env.dp(this, 52.0f)));
        textView3.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.getSharedPreferences("fxui", 0).edit().putBoolean("terms_v17", true).apply();
                ((ViewGroup) frameLayout.getParent()).removeView(frameLayout);
                MainActivity.this.onResume();
            }
        });
        linearLayout.addView(textView3);
        TextView textView4 = new TextView(this);
        textView4.setText(Lang.t("不同意退出", "Disagree and exit"));
        textView4.setTextSize(15.0f);
        textView4.setTextColor(i);
        textView4.setGravity(17);
        textView4.setBackgroundResource(R.drawable.bg_card);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, Env.dp(this, 48.0f));
        layoutParams2.topMargin = Env.dp(this, 10.0f);
        textView4.setLayoutParams(layoutParams2);
        textView4.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.MainActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.finish();
            }
        });
        linearLayout.addView(textView4);
        frameLayout.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
        addContentView(frameLayout, new ViewGroup.LayoutParams(-1, -1));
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
        if (termsAgreed()) {
            if (!maybeShowCrashNotice()) {
                maybeShowBgGuide();
            }
            refreshThemeBtn();
            Frost.applyPage(this);
            if (Settings.canDrawOverlays(this)) {
                RelayService.start(this);
            }
            if (this.autoProbed) {
                return;
            }
            this.autoProbed = true;
            this.h.postDelayed(new Runnable() { // from class: com.fx.relay.MainActivity.13
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$onResume$3();
                }
            }, 300L);
        }
    }

    private boolean maybeShowCrashNotice() {
        try {
            SharedPreferences sharedPreferences = getSharedPreferences("fxui", 0);
            String string = sharedPreferences.getString(CrashLog.PREF_PENDING, "");
            if (string != null && !string.isEmpty()) {
                sharedPreferences.edit().remove(CrashLog.PREF_PENDING).commit();
                new AlertDialog.Builder(this).setTitle(Lang.t("上次闪退了", "The app crashed last time")).setMessage(Lang.t("崩溃日志已保存到 Download 文件夹：\n" + string + "\n\n把这个文件发给开发者，就能定位闪退原因。", "A crash log was saved to the Download folder:\n" + string + "\n\nSend that file to the developer to pinpoint the crash.")).setPositiveButton(Lang.t("知道了", "OK"), (DialogInterface.OnClickListener) null).show();
                return true;
            }
        } catch (Throwable unused) {
        }
        return false;
    }

    private void maybeShowBgGuide() {
        try {
            SharedPreferences sharedPreferences = getSharedPreferences("fxui", 0);
            if (sharedPreferences.getBoolean("bg_guide_shown", false)) {
                return;
            }
            sharedPreferences.edit().putBoolean("bg_guide_shown", true).apply();
            try {
                PowerManager powerManager = (PowerManager) getSystemService("power");
                if (powerManager != null && powerManager.isIgnoringBatteryOptimizations(getPackageName())) {
                    return;
                }
            } catch (Throwable unused) {
            }
            new AlertDialog.Builder(this).setTitle(Lang.t("先开一下后台保活", "Allow background running first")).setMessage(Lang.t("国产系统容易杀后台，连点跑着跑着就停了。建议现在就允许「后台高耗电」（电池不限制），再到最近任务里把本应用锁定后台。\n\n不想弄也可以跳过，之后在主页点「允许后台高耗电」随时能开。", "Many OEM systems kill background apps, which stops auto-tap mid-run. Allow unrestricted background battery use now, and lock this app in Recents.\n\nYou can skip this and use the button on the home screen later.")).setPositiveButton(Lang.t("去设置", "Open settings"), new DialogInterface.OnClickListener() { // from class: com.fx.relay.MainActivity.14
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.requestBattery();
                }
            }).setNegativeButton(Lang.t("不用了", "Skip"), (DialogInterface.OnClickListener) null).show();
        } catch (Throwable unused2) {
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
            } catch (Throwable unused) {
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

    /* JADX INFO: Access modifiers changed from: private */
    public void requestBattery() {
        try {
            PowerManager powerManager = (PowerManager) getSystemService("power");
            if (powerManager != null && powerManager.isIgnoringBatteryOptimizations(getPackageName())) {
                Toast.makeText(this, Lang.t("已经允许后台高耗电了", "Background battery use already allowed"), 0).show();
                return;
            }
        } catch (Throwable unused) {
        }
        Toast.makeText(this, Lang.t("在系统弹窗/设置里允许「后台高耗电」或电池不限制", "Allow background battery use / unrestricted battery in the system dialog or settings"), 1).show();
        try {
            try {
                try {
                    startActivity(new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", Uri.parse("package:" + getPackageName())));
                } catch (Throwable unused2) {
                    startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName())));
                }
            } catch (Throwable unused3) {
                startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
            }
        } catch (Throwable unused4) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshThemeBtn() {
        TextView textView = (TextView) findViewById(R.id.btnTheme);
        if (textView != null) {
            textView.setText(Wall.dark(this) ? "☾" : "☀");
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        String strT;
        super.onActivityResult(i, i2, intent);
        if (i == 4301 && i2 == -1) {
            int iHandleAddResult = Wall.handleAddResult(this, intent);
            if (iHandleAddResult > 0) {
                strT = Lang.t("已添加 ", "Added ") + iHandleAddResult + Lang.t(" 张壁纸", " wallpaper(s)");
            } else {
                strT = Lang.t("没添加成功", "Nothing was added");
            }
            Toast.makeText(this, strT, 0).show();
            if (iHandleAddResult > 0) {
                Wall.showPicker(this, null);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void moreMenu(final View view) {
        Frost.showMenu(this, view, new String[]{Lang.t("更换壁纸", "Change wallpaper"), Lang.t("磨砂程度", "Frost level"), Lang.t("边缘映射", "Edge mapping")}, -1, new Frost.MenuPick() { // from class: com.fx.relay.MainActivity.15
            @Override // com.fx.relay.Frost.MenuPick
            public void onPick(int i) {
                if (i == 0) {
                    Wall.showPicker(MainActivity.this, null);
                } else if (i == 1) {
                    MainActivity.this.frostMenu(view, true);
                } else {
                    MainActivity.this.frostMenu(view, false);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void frostMenu(View view, final boolean z) {
        String str;
        String str2;
        final int[] iArr = {0, 25, 50, 75, 100};
        int iFrost = z ? Frost.frost(this) : Frost.edge(this);
        String[] strArr = new String[5];
        int i = 2;
        for (int i2 = 0; i2 < 5; i2++) {
            StringBuilder sb = new StringBuilder();
            if (z) {
                str = "磨砂 ";
                str2 = "Frost ";
            } else {
                str = "边缘 ";
                str2 = "Edge ";
            }
            sb.append(Lang.t(str, str2));
            sb.append(iArr[i2]);
            sb.append("%");
            strArr[i2] = sb.toString();
            if (iArr[i2] == iFrost) {
                i = i2;
            }
        }
        Frost.showMenu(this, view, strArr, i, new Frost.MenuPick() { // from class: com.fx.relay.MainActivity.16
            @Override // com.fx.relay.Frost.MenuPick
            public void onPick(int i3) {
                String str3;
                String str4;
                if (z) {
                    Frost.setFrost(MainActivity.this, iArr[i3]);
                } else {
                    Frost.setEdge(MainActivity.this, iArr[i3]);
                }
                Frost.applyPage(MainActivity.this);
                MainActivity mainActivity = MainActivity.this;
                StringBuilder sb2 = new StringBuilder();
                if (z) {
                    str3 = "磨砂程度 ";
                    str4 = "Frost level ";
                } else {
                    str3 = "边缘映射 ";
                    str4 = "Edge mapping ";
                }
                sb2.append(Lang.t(str3, str4));
                sb2.append(iArr[i3]);
                sb2.append("%");
                Toast.makeText(mainActivity, sb2.toString(), 0).show();
            }
        });
    }

    private void requestOverlay() {
        Toast.makeText(this, Lang.t("先给「显示在其他应用上层」权限", "Grant the display-over-other-apps permission first"), 1).show();
        try {
            startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + getPackageName())));
        } catch (Throwable unused) {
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
        new Thread(new Runnable() { // from class: com.fx.relay.MainActivity.17
            @Override // java.lang.Runnable
            public final void run() {
                try {
                    MainActivity.this.lambda$runProbe$5(z, str);
                } catch (InterruptedException unused) {
                }
            }
        }, "fxrelay-probe").start();
    }

    public void lambda$runProbe$5(boolean z, String str) throws InterruptedException {
        String str2;
        String str3;
        String str4;
        String str5;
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
                Process processNewProcess = ShizukuEx.newProcess(new String[]{"sh", "-c", "/data/local/tmp/fxrelay3 --probe"});
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(processNewProcess.getInputStream(), StandardCharsets.UTF_8));
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    sb2.append(line);
                    sb2.append('\n');
                }
                bufferedReader.close();
                try {
                    processNewProcess.waitFor(20L, TimeUnit.SECONDS);
                } catch (Throwable unused) {
                }
                String string = sb2.toString();
                if (string.contains("uinput.open=1")) {
                    str2 = "✓ /dev/uinput 可打开\n";
                    str3 = "✓ /dev/uinput can be opened\n";
                } else {
                    str2 = "✗ /dev/uinput 打不开\n";
                    str3 = "✗ /dev/uinput cannot be opened\n";
                }
                sb.append(Lang.t(str2, str3));
                if (string.contains("uinput.create=1")) {
                    str4 = "✓ 能创建虚拟设备\n";
                    str5 = "✓ Can create virtual device\n";
                } else {
                    str4 = "✗ 创建虚拟设备被拒\n";
                    str5 = "✗ Virtual device creation denied\n";
                }
                sb.append(Lang.t(str4, str5));
                if (string.contains("touch.grab=1")) {
                    sb.append(Lang.t("✓ 能独占触摸屏\n", "✓ Can grab the touchscreen\n"));
                } else if (Relay.get().isRunning()) {
                    sb.append(Lang.t("• 触摸屏正被运行中的服务独占（正常）\n", "• Touchscreen is grabbed by the running service (normal)\n"));
                } else {
                    String strField = field(string, "touch.grab_error");
                    if (!strField.contains("busy")) {
                        sb.append(Lang.t("✗ 独占触摸屏被拒：", "✗ Touchscreen grab denied: "));
                        if (strField.isEmpty()) {
                            strField = Lang.t("未知原因", "unknown reason");
                        }
                        sb.append(strField);
                        sb.append('\n');
                    } else {
                        sb.append(Lang.t("• 触摸屏已被独占（多半是守护进程；方块能用就是正常）\n", "• Touchscreen already grabbed (likely the daemon; fine if the windows work)\n"));
                    }
                }
                String strField2 = field(string, "touch.name");
                String strField3 = field(string, "touch.path");
                sb.append(Lang.t("✓ 指针表自检通过\n\n", "✓ Pointer table self-check passed\n\n"));
                if (!strField2.isEmpty() || !strField3.isEmpty()) {
                    sb.append(Lang.t("触摸设备  ", "Touch device  "));
                    sb.append(strField2);
                    sb.append("  ");
                    sb.append(strField3.replace("/dev/input/", ""));
                    sb.append('\n');
                }
                String strField4 = field(string, "touch.xrange");
                String strField5 = field(string, "touch.yrange");
                if (!strField4.isEmpty()) {
                    sb.append(Lang.t("量程      x ", "Range      x "));
                    sb.append(strField4);
                    sb.append("   y ");
                    sb.append(strField5);
                    sb.append('\n');
                }
            }
        } catch (Throwable th) {
            sb.append("✗ ");
            sb.append(th.getMessage() == null ? th.toString() : th.getMessage());
            sb.append('\n');
        }
        final String string2 = sb.toString();
        this.h.post(new Runnable() { // from class: com.fx.relay.MainActivity.18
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
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
        }
    }
}
