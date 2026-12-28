package com.fx.relay;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONObject;

/** 配置分享页：Documents/DSH连点器 里的配置文件卡片列表。 */
public class ConfigShareActivity extends Activity {
    private LinearLayout listBox;
    private TextView multiBar;
    private TextView importBtn;
    private LinearLayout multiBottom;
    private boolean multiMode = false;
    private final Set<String> checked = new HashSet<String>();
    private List<ConfigFiles.Item> items = new ArrayList<ConfigFiles.Item>();

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Lang.en(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Env.dp(this, 20), Env.dp(this, 20), Env.dp(this, 20), Env.dp(this, 16));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = btn(Lang.t("‹ 返回", "‹ Back"), 0);
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        head.addView(back);
        TextView title = new TextView(this);
        title.setText(Lang.t("配置分享", "Share Configs"));
        title.setTextSize(22);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(0xFF101418);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = Env.dp(this, 12);
        title.setLayoutParams(tlp);
        head.addView(title);
        root.addView(head);

        TextView hint = new TextView(this);
        hint.setText(Lang.t("配置都在 Documents/", "Configs live in Documents/") + ConfigFiles.DIR_NAME + Lang.t(" 文件夹里，长按卡片可多选", " — long-press a card to multi-select"));
        hint.setTextSize(12);
        hint.setTextColor(0xFF5A6470);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = Env.dp(this, 8);
        hint.setLayoutParams(hlp);
        root.addView(hint);

        multiBar = new TextView(this);
        multiBar.setTextSize(14);
        multiBar.setTextColor(0xFF4D3800);
        multiBar.setGravity(Gravity.CENTER);
        multiBar.setBackground(Frost.solidBg(0xFFF1BF26, 16, this));
        multiBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Env.dp(this, 46));
        mlp.topMargin = Env.dp(this, 10);
        multiBar.setLayoutParams(mlp);
        multiBar.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { multiActions(v); }
        });
        root.addView(multiBar);

        ScrollView sv = new ScrollView(this);
        listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        sv.addView(listBox);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = Env.dp(this, 12);
        sv.setLayoutParams(slp);
        root.addView(sv);

        importBtn = new TextView(this);
        importBtn.setText(Lang.t("导入配置", "Import Config"));
        importBtn.setTextSize(17);
        importBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        importBtn.setTextColor(0xFFFFFFFF);
        importBtn.setGravity(Gravity.CENTER);
        importBtn.setBackground(Frost.solidBg(0xFF2563EB, 20, this));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Env.dp(this, 56));
        ilp.topMargin = Env.dp(this, 12);
        importBtn.setLayoutParams(ilp);
        importBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { importDialog(); }
        });
        root.addView(importBtn);

        multiBottom = new LinearLayout(this);
        multiBottom.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mblp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Env.dp(this, 56));
        mblp.topMargin = Env.dp(this, 12);
        multiBottom.setLayoutParams(mblp);
        multiBottom.setVisibility(View.GONE);
        TextView delSel = new TextView(this);
        delSel.setText(Lang.t("删除", "Delete"));
        delSel.setTextSize(17);
        delSel.setTypeface(null, android.graphics.Typeface.BOLD);
        delSel.setTextColor(0xFFFFFFFF);
        delSel.setGravity(Gravity.CENTER);
        delSel.setBackground(Frost.solidBg(0xFFDC2626, 20, this));
        delSel.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        delSel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (checked.isEmpty()) toast(Lang.t("还没选配置", "No config selected yet"));
                else confirmDelete(checkedItems());
            }
        });
        multiBottom.addView(delSel);
        TextView exitSel = new TextView(this);
        exitSel.setText(Lang.t("退出删除", "Exit Delete"));
        exitSel.setTextSize(17);
        exitSel.setTypeface(null, android.graphics.Typeface.BOLD);
        exitSel.setTextColor(0xFF101418);
        exitSel.setGravity(Gravity.CENTER);
        exitSel.setBackground(Frost.cardBg(this, 20));
        LinearLayout.LayoutParams eslp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        eslp.leftMargin = Env.dp(this, 10);
        exitSel.setLayoutParams(eslp);
        exitSel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                multiMode = false; checked.clear(); refresh();
            }
        });
        multiBottom.addView(exitSel);
        root.addView(multiBottom);

        setContentView(root);
        Frost.applyPage(this);
        ConfigFiles.syncCurrent(this);
        refresh();
    }

    protected void onResume() {
        super.onResume();
        Frost.applyPage(this);
        refresh();
    }

    private TextView btn(String text, int bgColor) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(14);
        t.setTextColor(0xFF101418);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Env.dp(this, 16), Env.dp(this, 10), Env.dp(this, 16), Env.dp(this, 10));
        t.setBackground(bgColor == 0 ? Frost.cardBg(this, 16) : Frost.solidBg(bgColor, 16, this));
        return t;
    }

    private void refresh() {
        items = ConfigFiles.list(this);
        listBox.removeAllViews();
        if (items.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(Lang.t("还没有配置文件，当前方案会自动同步进来", "No config files yet — the current profile syncs here automatically"));
            empty.setTextColor(0xFF5A6470);
            empty.setPadding(Env.dp(this, 8), Env.dp(this, 24), Env.dp(this, 8), Env.dp(this, 24));
            listBox.addView(empty);
        }
        for (final ConfigFiles.Item it : items) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(Env.dp(this, 16), Env.dp(this, 14), Env.dp(this, 16), Env.dp(this, 14));
            card.setBackground(Frost.cardBg(this, 24));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = Env.dp(this, 12);
            card.setLayoutParams(clp);

            LinearLayout row1 = new LinearLayout(this);
            row1.setOrientation(LinearLayout.HORIZONTAL);
            row1.setGravity(Gravity.CENTER_VERTICAL);
            TextView name = new TextView(this);
            String shown = it.name.endsWith(".json")
                    ? it.name.substring(0, it.name.length() - 5) : it.name;
            name.setText((multiMode ? (checked.contains(it.name) ? "☑ " : "☐ ") : "") + shown);
            name.setTextSize(16);
            name.setTypeface(null, android.graphics.Typeface.BOLD);
            name.setTextColor(0xFF101418);
            name.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row1.addView(name);
            final TextView more = btn(Lang.t("更多", "More"), 0);
            more.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { cardMore(more, it); }
            });
            row1.addView(more);
            card.addView(row1);

            LinearLayout row2 = new LinearLayout(this);
            row2.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            r2lp.topMargin = Env.dp(this, 12);
            row2.setLayoutParams(r2lp);
            TextView share = btn(Lang.t("分享配置", "Share Config"), 0xFFDBEAFE);
            share.setLayoutParams(new LinearLayout.LayoutParams(0, Env.dp(this, 44), 1f));
            share.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { shareItems(single(it)); }
            });
            row2.addView(share);
            TextView del = btn(Lang.t("删除配置", "Delete Config"), 0xFFFEE2E2);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, Env.dp(this, 44), 1f);
            dlp.leftMargin = Env.dp(this, 10);
            del.setLayoutParams(dlp);
            del.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { confirmDelete(single(it)); }
            });
            row2.addView(del);
            card.addView(row2);

            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (!multiMode) return;
                    if (checked.contains(it.name)) checked.remove(it.name);
                    else checked.add(it.name);
                    updateMultiBar();
                    refresh();
                }
            });
            card.setOnLongClickListener(new View.OnLongClickListener() {
                public boolean onLongClick(View v) {
                    multiMode = true;
                    checked.add(it.name);
                    updateMultiBar();
                    refresh();
                    return true;
                }
            });
            listBox.addView(card);
        }
        updateMultiBar();
        Frost.applyPage(this);
    }

    private List<ConfigFiles.Item> single(ConfigFiles.Item it) {
        List<ConfigFiles.Item> l = new ArrayList<ConfigFiles.Item>();
        l.add(it);
        return l;
    }

    private void updateMultiBar() {
        if (multiMode) {
            multiBar.setVisibility(View.VISIBLE);
            multiBar.setText(Lang.t("已选 ", "") + checked.size() + Lang.t(" 个", " selected"));
            if (importBtn != null) importBtn.setVisibility(View.GONE);
            if (multiBottom != null) multiBottom.setVisibility(View.VISIBLE);
        } else {
            multiBar.setVisibility(View.GONE);
            if (importBtn != null) importBtn.setVisibility(View.VISIBLE);
            if (multiBottom != null) multiBottom.setVisibility(View.GONE);
        }
    }

    private List<ConfigFiles.Item> checkedItems() {
        List<ConfigFiles.Item> out = new ArrayList<ConfigFiles.Item>();
        for (ConfigFiles.Item it : items) if (checked.contains(it.name)) out.add(it);
        return out;
    }

    private void multiActions(View anchor) {
        Frost.showMenu(this, anchor, new String[]{Lang.t("删除所选", "Delete selected"), Lang.t("退出多选", "Exit multi-select")}, -1,
                new Frost.MenuPick() {
                    public void onPick(int i) {
                        if (i == 0) {
                            if (checked.isEmpty()) toast(Lang.t("还没选配置", "No config selected yet"));
                            else confirmDelete(checkedItems());
                        } else {
                            multiMode = false; checked.clear(); refresh();
                        }
                    }
                });
    }

    private void cardMore(View anchor, final ConfigFiles.Item it) {
        Frost.showMenu(this, anchor, new String[]{Lang.t("重命名", "Rename"), Lang.t("多选", "Multi-select")}, -1, new Frost.MenuPick() {
            public void onPick(int i) {
                if (i == 0) renameDialog(it);
                else {
                    multiMode = true; checked.add(it.name); refresh();
                }
            }
        });
    }

    private void renameDialog(final ConfigFiles.Item it) {
        final EditText et = new EditText(this);
        et.setText(it.name.endsWith(".json")
                ? it.name.substring(0, it.name.length() - 5) : it.name);
        et.setSelection(et.getText().length());
        new AlertDialog.Builder(this)
                .setTitle(Lang.t("重命名", "Rename"))
                .setView(et)
                .setPositiveButton(Lang.t("确定", "OK"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String nn = et.getText().toString().trim();
                        if (nn.isEmpty()) { toast(Lang.t("名字不能为空", "Name can't be empty")); return; }
                        if (ConfigFiles.rename(ConfigShareActivity.this, it, nn)) {
                            toast(Lang.t("已重命名", "Renamed"));
                        } else toast(Lang.t("重命名失败，可能重名了", "Rename failed — name may already exist"));
                        refresh();
                    }
                })
                .setNegativeButton(Lang.t("取消", "Cancel"), null)
                .show();
    }

    private void confirmDelete(final List<ConfigFiles.Item> list) {
        StringBuilder names = new StringBuilder();
        for (ConfigFiles.Item it : list) {
            if (names.length() > 0) names.append("\n");
            names.append("• ").append(it.name);
        }
        String msg = Lang.t("确定要删除下面 ", "Are you sure you want to delete these ")
                + list.size()
                + Lang.t(" 个配置吗？\n\n", " config(s)?\n\n")
                + names.toString()
                + Lang.t("\n\n⚠ 删除后不可恢复，删了就没了！", "\n\n⚠ This cannot be undone!");
        new AlertDialog.Builder(this)
                .setTitle(Lang.t("⚠ 确认删除配置", "⚠ Confirm Delete"))
                .setMessage(msg)
                .setCancelable(false)
                .setPositiveButton(Lang.t("确认删除", "Yes, Delete"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        int ok = 0;
                        for (ConfigFiles.Item it : list) {
                            if (ConfigFiles.delete(ConfigShareActivity.this, it)) ok++;
                            checked.remove(it.name);
                        }
                        if (checked.isEmpty()) multiMode = false;
                        toast(Lang.t("已删除 ", "Deleted ") + ok + Lang.t(" 个", ""));
                        refresh();
                    }
                })
                .setNegativeButton(Lang.t("取消", "Cancel"), null)
                .show();
    }

    private void shareItems(List<ConfigFiles.Item> list) {
        try {
            StringBuilder sb = new StringBuilder();
            for (ConfigFiles.Item it : list) {
                if (sb.length() > 0) sb.append("\n\n");
                String raw = ConfigFiles.read(this, it);
                try {
                    JSONObject o = new JSONObject(raw.trim());
                    String nm = it.name.endsWith(".json")
                            ? it.name.substring(0, it.name.length() - 5) : it.name;
                    o.put("name", nm);
                    raw = o.toString(2);
                } catch (Throwable ignored) {}
                sb.append(raw);
            }
            String text = sb.toString();
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("DSH Clicker Config", text));
            toast(Lang.t("已复制", "Copied"));
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, text);
            send.putExtra(Intent.EXTRA_SUBJECT,
                    list.size() == 1 ? list.get(0).name : "DSH Clicker Config");
            startActivity(Intent.createChooser(send, Lang.t("分享配置", "Share Config")));
        } catch (Throwable t) {
            toast(Lang.t("分享失败：", "Share failed: ") + msg(t));
        }
    }

    private void importDialog() {
        final EditText et = new EditText(this);
        et.setHint(Lang.t("长按这里手动粘贴配置文本", "Long-press here to paste config text manually"));
        et.setMinLines(4);
        et.setGravity(Gravity.TOP);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Env.dp(this, 20), Env.dp(this, 8), Env.dp(this, 20), 0);
        box.addView(et);
        new AlertDialog.Builder(this)
                .setTitle(Lang.t("导入配置", "Import Config"))
                .setView(box)
                .setPositiveButton(Lang.t("粘贴导入", "Import from paste"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        doImport(et.getText().toString());
                    }
                })
                .setNeutralButton(Lang.t("选文件导入", "Import from file"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        try {
                            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                            i.addCategory(Intent.CATEGORY_OPENABLE);
                            i.setType("*/*");
                            startActivityForResult(i, 4201);
                        } catch (Throwable t) { toast(Lang.t("打不开文件选择器", "Can't open the file picker")); }
                    }
                })
                .setNegativeButton(Lang.t("取消", "Cancel"), null)
                .show();
    }

    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != 4201 || res != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    getContentResolver().openInputStream(uri), StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
            br.close();
            String fname = null;
            try {
                android.database.Cursor cur = getContentResolver().query(uri,
                        new String[]{android.provider.OpenableColumns.DISPLAY_NAME},
                        null, null, null);
                if (cur != null) {
                    if (cur.moveToFirst()) fname = cur.getString(0);
                    cur.close();
                }
            } catch (Throwable ignored) {}
            if (fname != null && fname.toLowerCase().endsWith(".json"))
                fname = fname.substring(0, fname.length() - 5);
            doImport(sb.toString(), fname);
        } catch (Throwable t) {
            importFail(Lang.t("读文件失败：", "Failed to read file: ") + msg(t));
        }
    }

    private void doImport(String text) { doImport(text, null); }

    private void doImport(final String text, String fileName) {
        String reason = validate(text);
        if (reason != null) { importFail(reason); return; }
        // 名称：配置里带的 name 优先，其次文件名，最后默认名
        String name = null;
        try { name = new JSONObject(text.trim()).optString("name", null); }
        catch (Throwable ignored) {}
        if (name == null || name.trim().isEmpty()) name = fileName;
        if (name == null || name.trim().isEmpty()) name = Lang.t("导入的配置", "Imported config");
        name = name.trim().replaceAll("[\\/:*?\"<>|]", "_");
        // 重名弹窗让用户改名，不静默覆盖
        boolean dup = false;
        for (ConfigFiles.Item it : ConfigFiles.list(this))
            if (it.name.equals(name + ".json")) { dup = true; break; }
        if (dup) {
            final EditText et = new EditText(this);
            et.setText(name);
            et.setSelection(et.getText().length());
            new AlertDialog.Builder(this)
                    .setTitle(Lang.t("名字重复了", "Name already exists"))
                    .setMessage(Lang.t("已经有叫「", "A config named “") + name + Lang.t("」的配置，改个名字再导入", "” already exists — rename it to import"))
                    .setView(et)
                    .setPositiveButton(Lang.t("用这个名字导入", "Import with this name"), new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) {
                            String nn = et.getText().toString().trim()
                                    .replaceAll("[\\/:*?\"<>|]", "_");
                            if (nn.isEmpty()) { toast(Lang.t("名字不能为空", "Name can't be empty")); return; }
                            for (ConfigFiles.Item it : ConfigFiles.list(ConfigShareActivity.this))
                                if (it.name.equals(nn + ".json")) {
                                    toast(Lang.t("这个名字也重复了，换一个", "That name is taken too — try another"));
                                    doImport(text, nn);
                                    return;
                                }
                            doImportNamed(text, nn);
                        }
                    })
                    .setNegativeButton(Lang.t("取消导入", "Cancel import"), null)
                    .show();
            return;
        }
        doImportNamed(text, name);
    }

    private void doImportNamed(String text, String name) {
        try {
            int n = WinStore.importJson(this, text.trim());
            RelayService svc = RelayService.inst;
            if (svc != null) svc.reloadWinsAfterImport();
            try {
                JSONObject o = new JSONObject(text.trim());
                o.put("name", name);
                ConfigFiles.write(this, name + ".json", o.toString(2));
            } catch (Throwable ignored) {}
            ConfigFiles.syncCurrent(this);
            toast(Lang.t("导入成功", "Imported"));
            refresh();
        } catch (Throwable t) {
            importFail(Lang.t("解析/写入失败：", "Parse/write failed: ") + msg(t));
        }
    }


    /** 返回 null 表示可用，否则是具体失败原因。 */
    private String validate(String text) {
        if (text == null || text.trim().isEmpty()) return Lang.t("输入框是空的：长按输入框手动粘贴配置文本后再导入", "The box is empty: long-press it to paste the config text, then import");
        String t = text.trim();
        if (!t.startsWith("{")) return Lang.t("格式不对：配置文本应该以 { 开头，你粘的不是配置 JSON", "Bad format: config text should start with { — what you pasted is not config JSON");
        try {
            JSONObject o = new JSONObject(t);
            if (!o.has("wins")) return Lang.t("格式不对：缺少 wins 字段，这不是 DSH连点器 的方案文件", "Bad format: missing the wins field — this is not a DSH Clicker profile file");
            if (o.optJSONArray("wins") == null) return Lang.t("格式不对：wins 不是列表，文件可能损坏", "Bad format: wins is not a list — the file may be corrupted");
            if (o.optJSONArray("wins").length() == 0) return Lang.t("方案里没有窗口，导入了也没用", "The profile has no windows — importing it would do nothing");
        } catch (Throwable e) {
            return Lang.t("JSON 解析失败，文本可能不完整或被截断：", "JSON parse failed — the text may be incomplete or truncated: ") + msg(e);
        }
        return null;
    }

    private void importFail(final String reason) {
        toast(Lang.t("导入失败", "Import failed"));
        new AlertDialog.Builder(this)
                .setTitle(Lang.t("导入失败", "Import failed"))
                .setMessage(reason)
                .setPositiveButton(Lang.t("复制失败原因", "Copy failure reason"), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        ClipboardManager cm = (ClipboardManager)
                                getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(
                                ClipData.newPlainText(Lang.t("导入失败原因", "Import failure reason"), reason));
                        toast(Lang.t("已复制", "Copied"));
                    }
                })
                .setNegativeButton(Lang.t("知道了", "Got it"), null)
                .show();
    }

    private String msg(Throwable t) {
        return t.getMessage() == null ? t.toString() : t.getMessage();
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
