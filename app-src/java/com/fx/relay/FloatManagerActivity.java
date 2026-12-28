package com.fx.relay;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/* loaded from: classes.dex */
public class FloatManagerActivity extends Activity {
    private boolean binding;
    private boolean deleting;
    private TextView fCardDel;
    private TextView fDel;
    private TextView fName;
    private TextView fState;
    private TextView fSummary;
    private final Handler h = new Handler(Looper.getMainLooper());
    private int tab = -1;
    private LinearLayout tabs;

    interface WithSvc {
        void run(RelayService relayService);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Lang.en(this);
        setContentView(R.layout.activity_float_manager);
        Lang.apply(findViewById(android.R.id.content));
        Frost.applyPage(this);
        Ui.pressableAll(findViewById(android.R.id.content));
        this.tabs = (LinearLayout) findViewById(R.id.fTabs);
        this.fName = (TextView) findViewById(R.id.fName);
        this.fState = (TextView) findViewById(R.id.fState);
        this.fSummary = (TextView) findViewById(R.id.fSummary);
        this.fDel = (TextView) findViewById(R.id.fDel);
        this.fCardDel = (TextView) findViewById(R.id.fCardDel);
        this.tab = getSharedPreferences("fxui", 0).getInt("tab", 0);
        findViewById(R.id.fBack).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$0(view);
            }
        });
        findViewById(R.id.fAdd).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$1(view);
            }
        });
        this.fDel.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$2(view);
            }
        });
        this.fCardDel.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$3(view);
            }
        });
        findViewById(R.id.fShow).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$4(view);
            }
        });
        findViewById(R.id.fHide).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$5(view);
            }
        });
        findViewById(R.id.fSet).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$6(view);
            }
        });
        ((CheckBox) findViewById(R.id.fDrag)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.fx.relay.FloatManagerActivity.8
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                FloatManagerActivity.this.lambda$onCreate$8(compoundButton, z);
            }
        });
        findViewById(R.id.fAllShow).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$9(view);
            }
        });
        findViewById(R.id.fAllHide).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$10(view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void exportScheme() {
        try {
            Intent intent = new Intent("android.intent.action.CREATE_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("application/json");
            intent.putExtra("android.intent.extra.TITLE", Lang.t("DSH Clicker-方案.json", "DSH Clicker-profile.json"));
            startActivityForResult(intent, 4101);
        } catch (Throwable th) {
            Toast.makeText(this, Lang.t("打不开文件选择器", "Can't open the file picker"), 0).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importScheme() {
        try {
            Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("*/*");
            startActivityForResult(intent, 4102);
        } catch (Throwable th) {
            Toast.makeText(this, Lang.t("打不开文件选择器", "Can't open the file picker"), 0).show();
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 != -1 || intent == null || intent.getData() == null) {
            return;
        }
        Uri data = intent.getData();
        if (i == 4101) {
            try {
                OutputStream outputStreamOpenOutputStream = getContentResolver().openOutputStream(data);
                outputStreamOpenOutputStream.write(WinStore.exportJson(this).getBytes(StandardCharsets.UTF_8));
                outputStreamOpenOutputStream.close();
                Toast.makeText(this, Lang.t("方案已导出，可以把这个文件分享出去", "Profile exported — you can share this file"), 1).show();
                return;
            } catch (Throwable th) {
                Toast.makeText(this, Lang.t("导出失败：", "Export failed: ") + th.getMessage(), 1).show();
                return;
            }
        }
        if (i == 4102) {
            try {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(data), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    } else {
                        sb.append(line).append('\n');
                    }
                }
                bufferedReader.close();
                int iImportJson = WinStore.importJson(this, sb.toString());
                RelayService relayService = RelayService.inst;
                if (relayService != null) {
                    relayService.reloadWinsAfterImport();
                }
                Toast.makeText(this, Lang.t("已导入 ", "Imported ") + iImportJson + Lang.t(" 个窗口方案（录制内容不随方案导入，需重新录）", " window profile(s) (recordings are not imported; record again)"), 1).show();
                refresh();
            } catch (Throwable th2) {
                Toast.makeText(this, Lang.t("导入失败：", "Import failed: ") + th2.getMessage(), 1).show();
            }
        }
    }

    public void lambda$onCreate$0(View view) {
        finish();
    }

    public void lambda$onCreate$1(View view) {
        addWindow();
    }

    public void lambda$onCreate$2(View view) {
        this.deleting = !this.deleting;
        refresh();
    }

    public void lambda$onCreate$3(View view) {
        if (this.deleting && this.tab >= 0) {
            deleteWindow(this.tab);
        }
    }

    public void lambda$onCreate$4(View view) {
        show(this.tab);
    }

    public void lambda$onCreate$5(View view) {
        hide(this.tab);
    }

    public void lambda$onCreate$6(View view) {
        if (this.tab < 0) {
            return;
        }
        Intent intent = new Intent(this, (Class<?>) WinSettingsActivity.class);
        intent.putExtra(WinSettingsActivity.EXTRA_WIN, this.tab);
        startActivity(intent);
    }

    public void lambda$onCreate$8(CompoundButton compoundButton, boolean z) {
        if (this.binding || this.tab < 0) {
            return;
        }
        WinCfg winCfg = WinStore.get(this, this.tab);
        winCfg.drag = z;
        WinStore.save(this, winCfg);
        withService(new WithSvc() { // from class: com.fx.relay.FloatManagerActivity.13
            @Override // com.fx.relay.FloatManagerActivity.WithSvc
            public final void run(RelayService relayService) {
                FloatManagerActivity.this.lambda$onCreate$7(relayService);
            }
        });
    }

    public void lambda$onCreate$7(RelayService relayService) {
        relayService.onWinCfgChanged(this.tab);
    }

    public void lambda$onCreate$9(View view) {
        for (int i : WinStore.assignedIds(this)) {
            show(i);
        }
    }

    public void lambda$onCreate$10(View view) {
        for (int i : WinStore.assignedIds(this)) {
            hide(i);
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        LastScreen.remember(this, "manager");
        refresh();
    }

    private void saveTab(int i) {
        getSharedPreferences("fxui", 0).edit().putInt("tab", i).apply();
    }

    private void addWindow() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, Lang.t("先给「显示在其他应用上层」权限", "Grant the display-over-other-apps permission first"), 1).show();
            try {
                startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + getPackageName())));
            } catch (Throwable th) {
            }
        } else {
            this.deleting = false;
            withService(new WithSvc() { // from class: com.fx.relay.FloatManagerActivity.14
                @Override // com.fx.relay.FloatManagerActivity.WithSvc
                public final void run(RelayService relayService) {
                    FloatManagerActivity.this.lambda$addWindow$11(relayService);
                }
            });
            this.h.postDelayed(new FloatManagerActivity$$ExternalSyntheticLambda9(this), 300L);
        }
    }

    public void lambda$addWindow$11(RelayService relayService) {
        int iAddWin = relayService.addWin();
        if (iAddWin >= 0) {
            this.tab = iAddWin;
            saveTab(iAddWin);
        }
    }

    private void deleteWindow(final int i) {
        withService(new WithSvc() { // from class: com.fx.relay.FloatManagerActivity.15
            @Override // com.fx.relay.FloatManagerActivity.WithSvc
            public final void run(RelayService relayService) {
                relayService.deleteWin(i);
            }
        });
        this.h.postDelayed(new FloatManagerActivity$$ExternalSyntheticLambda9(this), 300L);
    }

    private void show(final int i) {
        if (i < 0) {
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, Lang.t("先给「显示在其他应用上层」权限", "Grant the display-over-other-apps permission first"), 1).show();
            try {
                startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + getPackageName())));
            } catch (Throwable th) {
            }
        } else {
            withService(new WithSvc() { // from class: com.fx.relay.FloatManagerActivity.16
                @Override // com.fx.relay.FloatManagerActivity.WithSvc
                public final void run(RelayService relayService) {
                    relayService.showWin(i);
                }
            });
            this.h.postDelayed(new FloatManagerActivity$$ExternalSyntheticLambda9(this), 200L);
        }
    }

    private void hide(final int i) {
        if (i < 0) {
            return;
        }
        withService(new WithSvc() { // from class: com.fx.relay.FloatManagerActivity.17
            @Override // com.fx.relay.FloatManagerActivity.WithSvc
            public final void run(RelayService relayService) {
                relayService.hideWin(i);
            }
        });
        this.h.postDelayed(new FloatManagerActivity$$ExternalSyntheticLambda9(this), 200L);
    }

    private void withService(final WithSvc withSvc) {
        RelayService relayService = RelayService.inst;
        if (relayService != null) {
            withSvc.run(relayService);
        } else {
            RelayService.start(this);
            this.h.postDelayed(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.18
                @Override // java.lang.Runnable
                public final void run() {
                    FloatManagerActivity.this.lambda$withService$15(withSvc);
                }
            }, 900L);
        }
    }

    public void lambda$withService$15(WithSvc withSvc) {
        RelayService relayService = RelayService.inst;
        if (relayService != null) {
            withSvc.run(relayService);
        }
        refresh();
    }

    public void refresh() {
        WinCfg[] winCfgArrAll = WinStore.all(this);
        int[] iArrAssignedIds = WinStore.assignedIds(this);
        if (!has(iArrAssignedIds, this.tab)) {
            this.tab = iArrAssignedIds.length > 0 ? iArrAssignedIds[0] : -1;
        }
        buildTabs(winCfgArrAll, iArrAssignedIds);
        this.fDel.setText(this.deleting ? Lang.t("完成", "Done") : Lang.t("删除", "Delete"));
        this.fDel.setTextColor(this.deleting ? -1 : -15723496);
        this.fDel.setBackgroundResource(this.deleting ? R.drawable.bg_opt_on : R.drawable.bg_gray);
        this.fCardDel.setVisibility((!this.deleting || this.tab < 0) ? 8 : 0);
        View viewFindViewById = findViewById(R.id.fShow);
        View viewFindViewById2 = findViewById(R.id.fHide);
        View viewFindViewById3 = findViewById(R.id.fSet);
        if (this.tab < 0) {
            this.fName.setText(Lang.t("还没有悬浮窗", "No floating windows yet"));
            this.fState.setText("");
            this.fSummary.setText(Lang.t("点右上角「添加」新建一个", "Tap Add at the top right to create one"));
            this.binding = true;
            ((CheckBox) findViewById(R.id.fDrag)).setChecked(false);
            this.binding = false;
            viewFindViewById.setAlpha(0.45f);
            viewFindViewById2.setAlpha(0.45f);
            viewFindViewById3.setAlpha(0.45f);
            return;
        }
        viewFindViewById3.setAlpha(1.0f);
        WinCfg winCfg = winCfgArrAll[this.tab];
        this.fName.setText(winCfg.name);
        boolean z = (RelayService.inst == null || RelayService.inst.win(this.tab) == null || !RelayService.inst.win(this.tab).isShown()) ? false : true;
        boolean z2 = RelayService.inst != null && RelayService.inst.isRunning(this.tab);
        boolean z3 = RelayService.inst != null && RelayService.inst.recWin() == this.tab;
        String str = z ? Lang.t("显示中", "Shown") : Lang.t("已隐藏", "Hidden");
        if (z3) {
            str = str + Lang.t(" · 录制中", " · Recording");
        } else if (z2) {
            str = str + Lang.t(" · 运行中", " · Running");
        }
        this.fState.setText(str);
        this.binding = true;
        ((CheckBox) findViewById(R.id.fDrag)).setChecked(winCfg.drag);
        this.binding = false;
        this.fSummary.setText(winCfg.triggerName() + Lang.t("触发 · ", " trigger · ") + winCfg.summary() + " · " + winCfg.sizeName() + " · " + winCfg.opacity + Lang.t("% 透明", "% opacity"));
        viewFindViewById.setAlpha(z ? 0.45f : 1.0f);
        viewFindViewById2.setAlpha(z ? 1.0f : 0.45f);
    }

    private static boolean has(int[] iArr, int i) {
        for (int i2 : iArr) {
            if (i2 == i) {
                return true;
            }
        }
        return false;
    }

    private void buildTabs(WinCfg[] winCfgArr, int[] iArr) {
        int iDp;
        this.tabs.removeAllViews();
        for (int i = 0; i < iArr.length; i++) {
            final int i2 = iArr[i];
            boolean z = i2 == this.tab;
            TextView textView = new TextView(this);
            textView.setText(winCfgArr[i2].name);
            textView.setTextSize(12.0f);
            textView.setGravity(17);
            textView.setSingleLine(true);
            textView.setEllipsize(TextUtils.TruncateAt.END);
            textView.setMinWidth(Env.dp(this, 72.0f));
            textView.setPadding(Env.dp(this, 14.0f), 0, Env.dp(this, 14.0f), 0);
            textView.setBackgroundResource(z ? R.drawable.bg_opt_on : R.drawable.bg_opt);
            textView.setTextColor(z ? -1 : -15723496);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, Env.dp(this, 40.0f));
            if (i == 0) {
                iDp = 0;
            } else {
                iDp = Env.dp(this, 6.0f);
            }
            layoutParams.setMarginStart(iDp);
            textView.setLayoutParams(layoutParams);
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.19
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FloatManagerActivity.this.lambda$buildTabs$16(i2, view);
                }
            });
            this.tabs.addView(textView);
        }
    }

    public void lambda$buildTabs$16(int i, View view) {
        this.tab = i;
        saveTab(i);
        refresh();
    }
}
