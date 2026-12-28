package com.fx.relay;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * 壁纸 + 深浅色。
 * 内置 4 张在 assets/wallpapers/（白天少女/夜晚少女/白天湖光/夜晚月湖），不可删；
 * 用户自添加图复制压缩到 files/wallpapers/，不限张数，可删，重启还在。
 * 深浅色逻辑：没手动选过壁纸时，切换深浅色自动换对应白天/夜晚内置图；
 * 手动选过（内置或自添加）后切换只换 UI 配色、不动壁纸；
 * 在壁纸选择里点「跟随深浅色自动」恢复自动。
 */
public final class Wall {
    private Wall() {}

    public static final int REQ_ADD = 4301;
    static final String[] BUILTIN_IDS = {"day_girl", "night_girl", "day_lake", "night_lake"};
    static String[] builtinNames() {
        return new String[]{Lang.t("白天·少女", "Day · Girl"), Lang.t("夜晚·少女", "Night · Girl"),
                Lang.t("白天·湖光", "Day · Lake"), Lang.t("夜晚·月湖", "Night · Moon Lake")};
    }
    static final String[] BUILTIN_FILES = {
            "wallpapers/bg_day_girl.jpg", "wallpapers/bg_night_girl.jpg",
            "wallpapers/bg_day_lake.jpg", "wallpapers/bg_night_lake.jpg"};

    private static SharedPreferences sp(Context c) { return Frost.sp(c); }
    public static boolean dark(Context c) { return sp(c).getBoolean("dark", false); }
    public static boolean manual(Context c) { return sp(c).getBoolean("wallManual", false); }
    /** 当前壁纸 id：builtin:day_girl 等，或 file:<文件名>。 */
    public static String currentId(Context c) {
        String id = sp(c).getString("wallId", null);
        if (id == null) id = dark(c) ? "builtin:night_girl" : "builtin:day_girl";
        if (id.startsWith("file:") && !new File(userDir(c), id.substring(5)).exists()) {
            id = dark(c) ? "builtin:night_girl" : "builtin:day_girl";
        }
        return id;
    }
    public static void setDark(Context c, boolean d) {
        SharedPreferences.Editor e = sp(c).edit().putBoolean("dark", d);
        if (!manual(c)) {
            String id = currentId(c);
            if (d && id.equals("builtin:day_girl")) e.putString("wallId", "builtin:night_girl");
            else if (!d && id.equals("builtin:night_girl")) e.putString("wallId", "builtin:day_girl");
            else if (d && id.equals("builtin:day_lake")) e.putString("wallId", "builtin:night_lake");
            else if (!d && id.equals("builtin:night_lake")) e.putString("wallId", "builtin:day_lake");
            else if (id.startsWith("file:")) e.putString("wallId", d ? "builtin:night_girl" : "builtin:day_girl");
        }
        e.apply();
        cacheId = null;
    }
    public static void pick(Context c, String id) {
        sp(c).edit().putString("wallId", id).putBoolean("wallManual", true).apply();
        cacheId = null;
    }
    public static void autoFollow(Context c) {
        sp(c).edit().putBoolean("wallManual", false)
                .putString("wallId", dark(c) ? "builtin:night_girl" : "builtin:day_girl").apply();
        cacheId = null;
    }

    public static File userDir(Context c) {
        File d = new File(c.getFilesDir(), "wallpapers");
        if (!d.exists()) d.mkdirs();
        return d;
    }
    public static List<File> userFiles(Context c) {
        List<File> out = new ArrayList<File>();
        File[] fs = userDir(c).listFiles();
        if (fs != null) {
            java.util.Arrays.sort(fs, new java.util.Comparator<File>() {
                public int compare(File a, File b) {
                    return Long.compare(a.lastModified(), b.lastModified());
                }
            });
            for (File f : fs) if (f.isFile() && f.getName().endsWith(".jpg")) out.add(f);
        }
        return out;
    }

    private static String cacheId;
    private static Bitmap cacheBmp;

    public static Bitmap bitmap(Context c, String id, int maxW) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            InputStream in = open(c, id);
            if (in == null) return null;
            BitmapFactory.decodeStream(in, null, o);
            in.close();
            int sample = 1;
            while (o.outWidth / (sample * 2) >= maxW) sample *= 2;
            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = sample;
            in = open(c, id);
            Bitmap b = BitmapFactory.decodeStream(in, null, o2);
            in.close();
            return b;
        } catch (Throwable t) { return null; }
    }
    private static InputStream open(Context c, String id) throws Exception {
        if (id.startsWith("builtin:")) {
            String key = id.substring(8);
            for (int i = 0; i < BUILTIN_IDS.length; i++)
                if (BUILTIN_IDS[i].equals(key)) return c.getAssets().open(BUILTIN_FILES[i]);
            return c.getAssets().open(BUILTIN_FILES[0]);
        }
        return new java.io.FileInputStream(new File(userDir(c), id.substring(5)));
    }
    private static Bitmap currentBitmap(Context c) {
        String id = currentId(c);
        if (id.equals(cacheId) && cacheBmp != null && !cacheBmp.isRecycled()) return cacheBmp;
        Bitmap b = bitmap(c, id, 720);
        if (b != null) { cacheId = id; cacheBmp = b; }
        return b;
    }

    // ---------- 页面背景 + 深浅色配色 ----------
    private static final WeakHashMap<View, Integer> origText = new WeakHashMap<View, Integer>();
    private static final WeakHashMap<View, Drawable> origBg = new WeakHashMap<View, Drawable>();

    public static void apply(final Activity a) {
        try {
            ViewGroup content = (ViewGroup) a.findViewById(android.R.id.content);
            if (content == null) return;
            boolean d = dark(a);
            ImageView bg = null;
            View tint = null;
            for (int i = 0; i < content.getChildCount(); i++) {
                Object tag = content.getChildAt(i).getTag();
                if ("fxwall-bg".equals(tag)) bg = (ImageView) content.getChildAt(i);
                if ("fxwall-tint".equals(tag)) tint = content.getChildAt(i);
            }
            if (bg == null) {
                bg = new ImageView(a);
                bg.setTag("fxwall-bg");
                bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                content.addView(bg, 0, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                tint = new View(a);
                tint.setTag("fxwall-tint");
                content.addView(tint, 1, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            Bitmap bmp = currentBitmap(a);
            if (bmp != null) bg.setImageBitmap(bmp);
            bg.setBackgroundColor(d ? 0xFF10182B : 0xFFEDF2F7);
            int f = Frost.frost(a);
            // 磨砂层：浅色压奶白、深色压深蓝，程度跟磨砂设置走，背景图始终铺满不露黑块
            int alpha = 30 + (int) (f * 1.1f); // 30..140
            tint.setBackgroundColor(d ? Color.argb(alpha, 8, 12, 24)
                    : Color.argb(alpha, 255, 252, 247));
            a.getWindow().setStatusBarColor(d ? 0xFF0B1120 : 0xFF101418);
            a.getWindow().setNavigationBarColor(d ? 0xFF0B1120 : 0xFF101418);
            // 内容层透明，让壁纸透出来
            for (int i = 0; i < content.getChildCount(); i++) {
                View child = content.getChildAt(i);
                Object tag = child.getTag();
                if ("fxwall-bg".equals(tag) || "fxwall-tint".equals(tag)) continue;
                child.setBackgroundColor(Color.TRANSPARENT);
                themeTree(a, child, d);
            }
        } catch (Throwable ignored) {}
    }

    private static double lum(int color) {
        return (0.299 * Color.red(color) + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255.0;
    }

    private static void themeTree(Context c, View v, boolean d) {
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            Integer orig = origText.get(tv);
            if (orig == null) {
                orig = tv.getCurrentTextColor();
                origText.put(tv, orig);
            }
            if (!d) tv.setTextColor(orig);
            else {
                double l = lum(orig);
                if (l < 0.30) tv.setTextColor(0xFFF5F7FA);
                else if (l < 0.65) tv.setTextColor(0xFFC7D0DB);
                else tv.setTextColor(orig);
            }
        }
        Drawable bgd = v.getBackground();
        if (bgd instanceof GradientDrawable) {
            Drawable orig = origBg.get(v);
            if (orig == null && bgd != null) { orig = bgd; origBg.put(v, orig); }
            if (!d) {
                if (orig != null) v.setBackground(orig);
            } else {
                try {
                    android.content.res.ColorStateList csl = ((GradientDrawable) orig).getColor();
                    if (csl != null) {
                        int col = csl.getDefaultColor();
                        int alpha = Color.alpha(col);
                        if (alpha > 200 && lum(col) > 0.82) {
                            v.setBackground(Frost.cardBg(c, 14));
                        } else if (alpha < 120 && lum(col) < 0.3) {
                            GradientDrawable g = Frost.solidBg(0x33FFFFFF, 14, c);
                            v.setBackground(g);
                        }
                    }
                } catch (Throwable ignored) {}
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) themeTree(c, g.getChildAt(i), d);
        }
    }

    // ---------- 壁纸选择（网格 + 添加多选 + 删除角标） ----------
    public interface Done { void onDone(); }

    public static void showPicker(final Activity a, final Done done) {
        Lang.en(a);
        ScrollView sv = new ScrollView(a);
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Env.dp(a, 16), Env.dp(a, 12), Env.dp(a, 16), Env.dp(a, 12));
        sv.addView(root);

        TextView auto = new TextView(a);
        auto.setText((manual(a) ? "○ " : "● ") + Lang.t("跟随深浅色自动（白天/夜晚少女图）", "Follow light/dark automatically (day/night girl)"));
        auto.setTextSize(14);
        auto.setPadding(Env.dp(a, 12), Env.dp(a, 12), Env.dp(a, 12), Env.dp(a, 12));
        auto.setBackground(Frost.cardBg(a, 16));
        root.addView(auto);

        LinearLayout grid = new LinearLayout(a);
        grid.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = Env.dp(a, 12);
        grid.setLayoutParams(glp);
        root.addView(grid);

        TextView add = new TextView(a);
        add.setText(Lang.t("＋ 添加图片（可多选，不限张数）", "＋ Add images (multi-select, no limit)"));
        add.setTextSize(15);
        add.setGravity(Gravity.CENTER);
        add.setTextColor(0xFFFFFFFF);
        add.setBackground(Frost.solidBg(0xFF2563EB, 18, a));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Env.dp(a, 50));
        alp.topMargin = Env.dp(a, 12);
        add.setLayoutParams(alp);
        root.addView(add);

        final AlertDialog dlg = new AlertDialog.Builder(a)
                .setTitle(Lang.t("更换壁纸", "Change wallpaper"))
                .setView(sv)
                .setNegativeButton(Lang.t("关闭", "Close"), null)
                .create();

        auto.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                autoFollow(a); apply(a); dlg.dismiss();
                Toast.makeText(a, Lang.t("已跟随深浅色自动", "Now following light/dark automatically"), Toast.LENGTH_SHORT).show();
                if (done != null) done.onDone();
            }
        });
        add.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("image/*");
                    i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                    a.startActivityForResult(i, REQ_ADD);
                    dlg.dismiss();
                } catch (Throwable t) {
                    Toast.makeText(a, Lang.t("打不开相册", "Can't open the gallery"), Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 收集全部壁纸：内置4 + 自添加
        final List<String> ids = new ArrayList<String>();
        final List<String> names = new ArrayList<String>();
        for (int i = 0; i < BUILTIN_IDS.length; i++) {
            ids.add("builtin:" + BUILTIN_IDS[i]); names.add(builtinNames()[i]);
        }
        for (File f : userFiles(a)) { ids.add("file:" + f.getName()); names.add(Lang.t("我的图片", "My image")); }

        String cur = currentId(a);
        LinearLayout row = null;
        for (int i = 0; i < ids.size(); i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(a);
                row.setOrientation(LinearLayout.HORIZONTAL);
                grid.addView(row);
            }
            final String id = ids.get(i);
            final boolean isUser = id.startsWith("file:");
            FrameLayout cell = new FrameLayout(a);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, Env.dp(a, 150), 1f);
            clp.setMargins(Env.dp(a, 4), Env.dp(a, 4), Env.dp(a, 4), Env.dp(a, 4));
            cell.setLayoutParams(clp);

            ImageView iv = new ImageView(a);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Bitmap thumb = bitmap(a, id, 240);
            if (thumb != null) iv.setImageBitmap(thumb);
            iv.setBackground(Frost.solidBg(dark(a) ? 0xFF1B2436 : 0xFFE8EDF3, 16, a));
            cell.addView(iv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            TextView label = new TextView(a);
            label.setText((id.equals(cur) && manual(a) ? "✓ " : "") + names.get(i));
            label.setTextSize(11);
            label.setTextColor(0xFFFFFFFF);
            label.setGravity(Gravity.CENTER);
            label.setBackgroundColor(0x66000000);
            label.setPadding(0, Env.dp(a, 3), 0, Env.dp(a, 3));
            FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            llp.gravity = Gravity.BOTTOM;
            cell.addView(label, llp);

            if (isUser) {
                // 删除角标：右上角红圆圈 + 白色横杠（禁止牌样式）
                TextView del = new TextView(a);
                del.setText("━");
                del.setTextSize(13);
                del.setTextColor(0xFFFFFFFF);
                del.setGravity(Gravity.CENTER);
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(0xFFE5484D);
                circle.setStroke(Env.dp(a, 2), 0xFFFFFFFF);
                del.setBackground(circle);
                FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(
                        Env.dp(a, 28), Env.dp(a, 28));
                dlp.gravity = Gravity.TOP | Gravity.END;
                dlp.setMargins(0, Env.dp(a, 4), Env.dp(a, 4), 0);
                cell.addView(del, dlp);
                del.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        new AlertDialog.Builder(a)
                                .setTitle(Lang.t("删除这张壁纸？", "Delete this wallpaper?"))
                                .setMessage(Lang.t("只删你自己添加的这张，内置图不受影响", "Only deletes this image you added; built-ins are not affected"))
                                .setPositiveButton(Lang.t("删除", "Delete"), new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dd, int w) {
                                        File f = new File(userDir(a), id.substring(5));
                                        boolean wasCurrent = id.equals(currentId(a));
                                        f.delete();
                                        if (wasCurrent) autoFollow(a);
                                        cacheId = null;
                                        apply(a);
                                        dlg.dismiss();
                                        Toast.makeText(a, Lang.t("已删除", "Deleted"), Toast.LENGTH_SHORT).show();
                                        showPicker(a, done);
                                    }
                                })
                                .setNegativeButton(Lang.t("取消", "Cancel"), null)
                                .show();
                    }
                });
            }
            cell.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    pick(a, id); apply(a); dlg.dismiss();
                    Toast.makeText(a, Lang.t("壁纸已更换", "Wallpaper changed"), Toast.LENGTH_SHORT).show();
                    if (done != null) done.onDone();
                }
            });
            row.addView(cell);
        }
        // 补齐最后一行空格，保持三列等宽
        if (row != null) {
            int rem = ids.size() % 3;
            if (rem != 0) for (int i = rem; i < 3; i++) {
                View spacer = new View(a);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, Env.dp(a, 150), 1f);
                slp.setMargins(Env.dp(a, 4), Env.dp(a, 4), Env.dp(a, 4), Env.dp(a, 4));
                spacer.setLayoutParams(slp);
                row.addView(spacer);
            }
        }
        dlg.show();
    }

    /** 处理相册多选结果：逐张复制压缩存入，返回成功张数。 */
    public static int handleAddResult(final Activity a, Intent data) {
        if (data == null) return 0;
        final List<Uri> uris = new ArrayList<Uri>();
        if (data.getClipData() != null) {
            for (int i = 0; i < data.getClipData().getItemCount(); i++)
                uris.add(data.getClipData().getItemAt(i).getUri());
        } else if (data.getData() != null) uris.add(data.getData());
        int ok = 0;
        for (Uri uri : uris) {
            try {
                InputStream in = a.getContentResolver().openInputStream(uri);
                Bitmap bmp = BitmapFactory.decodeStream(in);
                in.close();
                if (bmp == null) continue;
                // 压缩到宽720以内再存，省空间
                if (bmp.getWidth() > 720) {
                    int h = Math.round(bmp.getHeight() * 720f / bmp.getWidth());
                    bmp = Bitmap.createScaledBitmap(bmp, 720, h, true);
                }
                File out = new File(userDir(a),
                        "user_" + System.currentTimeMillis() + "_" + ok + ".jpg");
                FileOutputStream fos = new FileOutputStream(out);
                bmp.compress(Bitmap.CompressFormat.JPEG, 85, fos);
                fos.close();
                ok++;
            } catch (Throwable ignored) {}
        }
        return ok;
    }
}
