package com.fx.relay;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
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
        findViewById(R.id.fShare).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity floatManagerActivity = FloatManagerActivity.this;
                floatManagerActivity.shareWin(floatManagerActivity.tab);
            }
        });
        ((CheckBox) findViewById(R.id.fDrag)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.fx.relay.FloatManagerActivity.9
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                FloatManagerActivity.this.lambda$onCreate$8(compoundButton, z);
            }
        });
        findViewById(R.id.fAllShow).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$9(view);
            }
        });
        findViewById(R.id.fAllHide).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.lambda$onCreate$10(view);
            }
        });
        findViewById(R.id.fImport).setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FloatManagerActivity.this.importDialog();
            }
        });
    }

    public void importScheme() {
        try {
            Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("*/*");
            startActivityForResult(intent, 4102);
        } catch (Throwable unused) {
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
        if (i == 4102) {
            try {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(data), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    sb.append(line);
                    sb.append('\n');
                }
                bufferedReader.close();
                String strSubstring = null;
                try {
                    Cursor cursorQuery = getContentResolver().query(data, new String[]{"_display_name"}, null, null, null);
                    if (cursorQuery != null) {
                        strSubstring = cursorQuery.moveToFirst() ? cursorQuery.getString(0) : null;
                        cursorQuery.close();
                    }
                } catch (Throwable unused) {
                }
                if (strSubstring != null && strSubstring.toLowerCase().endsWith(".json")) {
                    strSubstring = strSubstring.substring(0, strSubstring.length() - 5);
                }
                doImport(sb.toString(), strSubstring);
            } catch (Throwable th) {
                importFail(Lang.t("读文件失败：", "Failed to read file: ") + msg(th));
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
        int i;
        if (!this.deleting || (i = this.tab) < 0) {
            return;
        }
        deleteWindow(i);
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
        int i;
        if (this.binding || (i = this.tab) < 0) {
            return;
        }
        WinCfg winCfg = WinStore.get(this, i);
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
                return;
            } catch (Throwable unused) {
                return;
            }
        }
        this.deleting = false;
        withService(new WithSvc() { // from class: com.fx.relay.FloatManagerActivity.14
            @Override // com.fx.relay.FloatManagerActivity.WithSvc
            public final void run(RelayService relayService) {
                FloatManagerActivity.this.lambda$addWindow$11(relayService);
            }
        });
        this.h.postDelayed(new FloatManagerActivity$$ExternalSyntheticLambda9(this), 300L);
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
                return;
            } catch (Throwable unused) {
                return;
            }
        }
        withService(new WithSvc() { // from class: com.fx.relay.FloatManagerActivity.16
            @Override // com.fx.relay.FloatManagerActivity.WithSvc
            public final void run(RelayService relayService) {
                relayService.showWin(i);
            }
        });
        this.h.postDelayed(new FloatManagerActivity$$ExternalSyntheticLambda9(this), 200L);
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
        String str;
        String str2;
        String str3;
        String str4;
        WinCfg[] winCfgArrAll = WinStore.all(this);
        int[] iArrAssignedIds = WinStore.assignedIds(this);
        if (!has(iArrAssignedIds, this.tab)) {
            this.tab = iArrAssignedIds.length > 0 ? iArrAssignedIds[0] : -1;
        }
        buildTabs(winCfgArrAll, iArrAssignedIds);
        TextView textView = this.fDel;
        if (this.deleting) {
            str = "完成";
            str2 = "Done";
        } else {
            str = "删除";
            str2 = "Delete";
        }
        textView.setText(Lang.t(str, str2));
        this.fDel.setTextColor(this.deleting ? -1 : -15723496);
        this.fDel.setBackgroundResource(this.deleting ? R.drawable.bg_opt_on : R.drawable.bg_gray);
        this.fCardDel.setVisibility((!this.deleting || this.tab < 0) ? 8 : 0);
        View viewFindViewById = findViewById(R.id.fShow);
        View viewFindViewById2 = findViewById(R.id.fHide);
        View viewFindViewById3 = findViewById(R.id.fSet);
        View viewFindViewById4 = findViewById(R.id.fShare);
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
            viewFindViewById4.setAlpha(0.45f);
            return;
        }
        viewFindViewById3.setAlpha(1.0f);
        viewFindViewById4.setAlpha(1.0f);
        WinCfg winCfg = winCfgArrAll[this.tab];
        this.fName.setText(winCfg.name);
        boolean z = (RelayService.inst == null || RelayService.inst.win(this.tab) == null || !RelayService.inst.win(this.tab).isShown()) ? false : true;
        boolean z2 = RelayService.inst != null && RelayService.inst.isRunning(this.tab);
        boolean z3 = RelayService.inst != null && RelayService.inst.recWin() == this.tab;
        if (z) {
            str3 = "显示中";
            str4 = "Shown";
        } else {
            str3 = "已隐藏";
            str4 = "Hidden";
        }
        String strT = Lang.t(str3, str4);
        if (z3) {
            strT = strT + Lang.t(" · 录制中", " · Recording");
        } else if (z2) {
            strT = strT + Lang.t(" · 运行中", " · Running");
        }
        this.fState.setText(strT);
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
        this.tabs.removeAllViews();
        int i = 0;
        while (i < iArr.length) {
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
            layoutParams.setMarginStart(i == 0 ? 0 : Env.dp(this, 6.0f));
            textView.setLayoutParams(layoutParams);
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.19
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FloatManagerActivity.this.lambda$buildTabs$16(i2, view);
                }
            });
            this.tabs.addView(textView);
            i++;
        }
    }

    public void lambda$buildTabs$16(int i, View view) {
        this.tab = i;
        saveTab(i);
        refresh();
    }

    public void shareWin(final int i) {
        if (i < 0) {
            return;
        }
        new Thread(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.20
            @Override // java.lang.Runnable
            public void run() {
                try {
                    final String strExportWinJson = WinStore.exportWinJson(FloatManagerActivity.this, i);
                    final String str = WinStore.all(FloatManagerActivity.this)[i].name;
                    FloatManagerActivity.this.h.post(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.20.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                ClipboardManager clipboardManager = (ClipboardManager) FloatManagerActivity.this.getSystemService("clipboard");
                                if (clipboardManager != null) {
                                    clipboardManager.setPrimaryClip(ClipData.newPlainText(str, strExportWinJson));
                                }
                                Toast.makeText(FloatManagerActivity.this, Lang.t("已复制", "Copied"), 0).show();
                                Intent intent = new Intent("android.intent.action.SEND");
                                intent.setType("text/plain");
                                intent.putExtra("android.intent.extra.SUBJECT", str);
                                intent.putExtra("android.intent.extra.TEXT", strExportWinJson);
                                FloatManagerActivity.this.startActivity(Intent.createChooser(intent, Lang.t("分享配置", "Share config")));
                            } catch (Throwable th) {
                                Toast.makeText(FloatManagerActivity.this, Lang.t("分享失败：", "Share failed: ") + FloatManagerActivity.this.msg(th), 1).show();
                            }
                        }
                    });
                } catch (Throwable th) {
                    FloatManagerActivity.this.h.post(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.20.2
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(FloatManagerActivity.this, Lang.t("分享失败：", "Share failed: ") + FloatManagerActivity.this.msg(th), 1).show();
                        }
                    });
                }
            }
        }).start();
    }

    public void importDialog() {
        try {
            importDialogInner();
        } catch (Throwable th) {
            try {
                Toast.makeText(this, Lang.t("打不开导入窗口：", "Can't open import dialog: ") + msg(th), 1).show();
            } catch (Throwable unused) {
            }
        }
    }

    private void importDialogInner() {
        final EditText editText = new EditText(this);
        editText.setHint(Lang.t("长按这里手动粘贴配置文本", "Long-press here to paste config text manually"));
        editText.setMinLines(4);
        editText.setMaxLines(6);
        editText.setMaxHeight(Env.dp(this, 160.0f));
        editText.setGravity(48);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(Env.dp(this, 20.0f), Env.dp(this, 8.0f), Env.dp(this, 20.0f), 0);
        linearLayout.addView(editText);
        new AlertDialog.Builder(this).setTitle(Lang.t("导入配置", "Import Config")).setView(linearLayout).setPositiveButton(Lang.t("导入", "Import"), new DialogInterface.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.22
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                FloatManagerActivity.this.doImport(editText.getText().toString(), null);
            }
        }).setNeutralButton(Lang.t("选文件导入", "Import from file"), new DialogInterface.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.21
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                FloatManagerActivity.this.importScheme();
            }
        }).setNegativeButton(Lang.t("取消", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doImport(final String str, final String str2) {
        new Thread(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.23
            @Override // java.lang.Runnable
            public void run() {
                try {
                    FloatManagerActivity.this.doImportInner(str, str2);
                } catch (Throwable th) {
                    FloatManagerActivity.this.runOnUiThread(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.23.1
                        @Override // java.lang.Runnable
                        public void run() {
                            FloatManagerActivity.this.importFail(Lang.t("导入出错：", "Import error: ") + FloatManagerActivity.this.msg(th));
                        }
                    });
                }
            }
        }, "fxcfg-import-check").start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doImportInner(final String str, String str2) {
        final String strValidate = validate(str);
        if (strValidate != null) {
            runOnUiThread(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.24
                @Override // java.lang.Runnable
                public void run() {
                    FloatManagerActivity.this.importFail(strValidate);
                }
            });
            return;
        }
        String strOptString = null;
        try {
            strOptString = new JSONObject(str.trim()).optString("name", null);
        } catch (Throwable unused) {
        }
        if (strOptString != null && !strOptString.trim().isEmpty()) {
            str2 = strOptString;
        }
        if (str2 == null || str2.trim().isEmpty()) {
            str2 = Lang.t("导入的配置", "Imported config");
        }
        final String strReplaceAll = str2.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
        if (importNameTaken(strReplaceAll)) {
            runOnUiThread(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.25
                @Override // java.lang.Runnable
                public void run() {
                    FloatManagerActivity.this.showDupDialog(str, strReplaceAll);
                }
            });
        } else {
            doImportNamed(str, strReplaceAll, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDupDialog(final String str, final String str2) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        try {
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            int iDp = Env.dp(this, 20.0f);
            linearLayout.setPadding(iDp, Env.dp(this, 8.0f), iDp, 0);
            TextView textView = new TextView(this);
            textView.setText(Lang.t("已经有一个叫「" + str2 + "」的窗口了，怎么处理？", "A window named “" + str2 + "” already exists. What to do?"));
            linearLayout.addView(textView);
            final AlertDialog[] alertDialogArr = new AlertDialog[1];
            String[][] strArr = {new String[]{Lang.t("覆盖现有「" + str2 + "」", "Overwrite “" + str2 + "”"), "overwrite"}, new String[]{Lang.t("重命名后导入", "Rename, then import"), "rename"}, new String[]{Lang.t("追加为「" + uniqueImportName(str2) + "」", "Append as “" + uniqueImportName(str2) + "”"), "append"}, new String[]{Lang.t("取消", "Cancel"), "cancel"}};
            for (int i = 0; i < 4; i++) {
                final String[] strArr2 = strArr[i];
                TextView textView2 = new TextView(this);
                textView2.setText(strArr2[0]);
                textView2.setGravity(17);
                textView2.setPadding(0, Env.dp(this, 12.0f), 0, Env.dp(this, 12.0f));
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.topMargin = Env.dp(this, 10.0f);
                textView2.setLayoutParams(layoutParams);
                try {
                    textView2.setBackgroundResource(R.drawable.bg_card);
                } catch (Throwable unused) {
                }
                textView2.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.26
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        AlertDialog alertDialog = alertDialogArr[0];
                        if (alertDialog != null) {
                            alertDialog.dismiss();
                        }
                        if ("overwrite".equals(strArr2[1])) {
                            FloatManagerActivity.this.doImportNamed(str, str2, true);
                            return;
                        }
                        if ("append".equals(strArr2[1])) {
                            FloatManagerActivity floatManagerActivity = FloatManagerActivity.this;
                            floatManagerActivity.doImportNamed(str, floatManagerActivity.uniqueImportName(str2), false);
                        } else if ("rename".equals(strArr2[1])) {
                            FloatManagerActivity.this.showRenameImportDialog(str, str2);
                        }
                    }
                });
                linearLayout.addView(textView2);
            }
            alertDialogArr[0] = new AlertDialog.Builder(this).setTitle(Lang.t("同名配置", "Duplicate name")).setView(linearLayout).show();
        } catch (Throwable th) {
            importFail(Lang.t("导入出错：", "Import error: ") + msg(th));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showRenameImportDialog(final String str, final String str2) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        final EditText editText = new EditText(this);
        editText.setText(uniqueImportName(str2));
        editText.setSelection(editText.getText().length());
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        int iDp = Env.dp(this, 20.0f);
        linearLayout.setPadding(iDp, Env.dp(this, 8.0f), iDp, 0);
        linearLayout.addView(editText);
        new AlertDialog.Builder(this).setTitle(Lang.t("重命名导入", "Rename and import")).setView(linearLayout).setPositiveButton(Lang.t("导入", "Import"), new DialogInterface.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.27
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                String strReplaceAll = editText.getText().toString().trim().replaceAll("[\\\\/:*?\"<>|]", "_");
                if (strReplaceAll.isEmpty()) {
                    strReplaceAll = FloatManagerActivity.this.uniqueImportName(str2);
                }
                if (FloatManagerActivity.this.importNameTaken(strReplaceAll)) {
                    FloatManagerActivity.this.showDupDialog(str, strReplaceAll);
                } else {
                    FloatManagerActivity.this.doImportNamed(str, strReplaceAll, false);
                }
            }
        }).setNegativeButton(Lang.t("取消", "Cancel"), (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean importNameTaken(String str) {
        for (WinCfg winCfg : WinStore.all(this)) {
            if (winCfg.assigned && winCfg.name != null && winCfg.name.trim().equalsIgnoreCase(str)) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String uniqueImportName(String str) {
        if (!importNameTaken(str)) {
            return str;
        }
        int i = 2;
        while (true) {
            String str2 = str + "-" + i;
            if (!importNameTaken(str2)) {
                return str2;
            }
            i++;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doImportNamed(final String str, final String str2, final boolean z) {
        new Thread(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.28
            @Override // java.lang.Runnable
            public void run() {
                try {
                    WinStore.importJson(FloatManagerActivity.this, str.trim(), str2, z);
                    FloatManagerActivity.this.runOnUiThread(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.28.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                RelayService relayService = RelayService.inst;
                                if (relayService != null) {
                                    relayService.reloadWinsAfterImport();
                                }
                            } catch (Throwable unused) {
                            }
                            try {
                                FloatManagerActivity.this.refresh();
                            } catch (Throwable unused2) {
                            }
                            if (FloatManagerActivity.this.isFinishing() || FloatManagerActivity.this.isDestroyed()) {
                                return;
                            }
                            Toast.makeText(FloatManagerActivity.this, Lang.t("导入成功", "Imported"), 0).show();
                        }
                    });
                } catch (Throwable th) {
                    FloatManagerActivity.this.runOnUiThread(new Runnable() { // from class: com.fx.relay.FloatManagerActivity.28.2
                        @Override // java.lang.Runnable
                        public void run() {
                            FloatManagerActivity.this.importFail(Lang.t("解析/写入失败：", "Parse/write failed: ") + FloatManagerActivity.this.msg(th));
                        }
                    });
                }
            }
        }, "fxcfg-import").start();
    }

    private String validate(String str) {
        if (str == null || str.trim().isEmpty()) {
            return Lang.t("输入框是空的：长按输入框手动粘贴配置文本后再导入", "The box is empty: long-press it to paste the config text, then import");
        }
        String strTrim = str.trim();
        if (strTrim.length() > 16777216) {
            return Lang.t("配置文本太大（超过16MB），导入不了", "Config text too large (over 16MB)");
        }
        if (!strTrim.startsWith("{")) {
            return Lang.t("格式不对：配置文本应该以 { 开头，你粘的不是配置 JSON", "Bad format: config text should start with { — what you pasted is not config JSON");
        }
        try {
            JSONObject jSONObject = new JSONObject(strTrim);
            if (!jSONObject.has("wins")) {
                return Lang.t("格式不对：缺少 wins 字段，这不是 DSH连点器 的方案文件", "Bad format: missing the wins field — this is not a DSH Clicker profile file");
            }
            if (jSONObject.optJSONArray("wins") == null) {
                return Lang.t("格式不对：wins 不是列表，文件可能损坏", "Bad format: wins is not a list — the file may be corrupted");
            }
            if (jSONObject.optJSONArray("wins").length() == 0) {
                return Lang.t("方案里没有窗口，导入了也没用", "The profile has no windows — importing it would do nothing");
            }
            return null;
        } catch (Throwable th) {
            return Lang.t("JSON 解析失败，文本可能不完整或被截断：", "JSON parse failed — the text may be incomplete or truncated: ") + msg(th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void importFail(final String str) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        try {
            Toast.makeText(this, Lang.t("导入失败", "Import failed"), 0).show();
            new AlertDialog.Builder(this).setTitle(Lang.t("导入失败", "Import failed")).setMessage(str).setPositiveButton(Lang.t("复制失败原因", "Copy failure reason"), new DialogInterface.OnClickListener() { // from class: com.fx.relay.FloatManagerActivity.29
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    ClipboardManager clipboardManager = (ClipboardManager) FloatManagerActivity.this.getSystemService("clipboard");
                    if (clipboardManager != null) {
                        clipboardManager.setPrimaryClip(ClipData.newPlainText(Lang.t("导入失败原因", "Import failure reason"), str));
                    }
                    Toast.makeText(FloatManagerActivity.this, Lang.t("已复制", "Copied"), 0).show();
                }
            }).setNegativeButton(Lang.t("知道了", "Got it"), (DialogInterface.OnClickListener) null).show();
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String msg(Throwable th) {
        return th.getMessage() == null ? th.toString() : th.getMessage();
    }
}
