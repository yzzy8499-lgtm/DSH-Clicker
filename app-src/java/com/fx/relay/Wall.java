package com.fx.relay;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.WeakHashMap;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class Wall {
    public static final int REQ_ADD = 4301;
    private static Bitmap cacheBmp;
    private static String cacheId;
    static final String[] BUILTIN_IDS = {"day_girl", "night_girl", "day_lake", "night_lake"};
    static final String[] BUILTIN_FILES = {"wallpapers/bg_day_girl.jpg", "wallpapers/bg_night_girl.jpg", "wallpapers/bg_day_lake.jpg", "wallpapers/bg_night_lake.jpg"};
    private static final WeakHashMap<View, Integer> origText = new WeakHashMap<>();
    private static final WeakHashMap<View, Drawable> origBg = new WeakHashMap<>();

    public interface Done {
        void onDone();
    }

    private Wall() {
    }

    static String[] builtinNames() {
        return new String[]{Lang.t("白天·少女", "Day · Girl"), Lang.t("夜晚·少女", "Night · Girl"), Lang.t("白天·湖光", "Day · Lake"), Lang.t("夜晚·月湖", "Night · Moon Lake")};
    }

    private static SharedPreferences sp(Context context) {
        return Frost.sp(context);
    }

    public static boolean dark(Context context) {
        return sp(context).getBoolean("dark", false);
    }

    public static boolean manual(Context context) {
        return sp(context).getBoolean("wallManual", false);
    }

    public static String currentId(Context context) {
        String string = sp(context).getString("wallId", null);
        if (string == null) {
            string = dark(context) ? "builtin:night_girl" : "builtin:day_girl";
        }
        if (!string.startsWith("file:") || new File(userDir(context), string.substring(5)).exists()) {
            return string;
        }
        return dark(context) ? "builtin:night_girl" : "builtin:day_girl";
    }

    public static void setDark(Context context, boolean z) {
        SharedPreferences.Editor editorPutBoolean = sp(context).edit().putBoolean("dark", z);
        if (!manual(context)) {
            String strCurrentId = currentId(context);
            if (z && strCurrentId.equals("builtin:day_girl")) {
                editorPutBoolean.putString("wallId", "builtin:night_girl");
            } else if (!z && strCurrentId.equals("builtin:night_girl")) {
                editorPutBoolean.putString("wallId", "builtin:day_girl");
            } else if (z && strCurrentId.equals("builtin:day_lake")) {
                editorPutBoolean.putString("wallId", "builtin:night_lake");
            } else if (!z && strCurrentId.equals("builtin:night_lake")) {
                editorPutBoolean.putString("wallId", "builtin:day_lake");
            } else if (strCurrentId.startsWith("file:")) {
                editorPutBoolean.putString("wallId", z ? "builtin:night_girl" : "builtin:day_girl");
            }
        }
        editorPutBoolean.apply();
        cacheId = null;
    }

    public static void pick(Context context, String str) {
        sp(context).edit().putString("wallId", str).putBoolean("wallManual", true).apply();
        cacheId = null;
    }

    public static void autoFollow(Context context) {
        sp(context).edit().putBoolean("wallManual", false).putString("wallId", dark(context) ? "builtin:night_girl" : "builtin:day_girl").apply();
        cacheId = null;
    }

    public static File userDir(Context context) {
        File file = new File(context.getFilesDir(), "wallpapers");
        if (!file.exists()) {
            file.mkdirs();
        }
        return file;
    }

    public static List<File> userFiles(Context context) {
        ArrayList arrayList = new ArrayList();
        File[] fileArrListFiles = userDir(context).listFiles();
        if (fileArrListFiles != null) {
            Arrays.sort(fileArrListFiles, new Comparator<File>() { // from class: com.fx.relay.Wall.1
                @Override // java.util.Comparator
                public int compare(File file, File file2) {
                    return Long.compare(file.lastModified(), file2.lastModified());
                }
            });
            for (File file : fileArrListFiles) {
                if (file.isFile() && file.getName().endsWith(".jpg")) {
                    arrayList.add(file);
                }
            }
        }
        return arrayList;
    }

    public static Bitmap bitmap(Context context, String str, int i) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            int i2 = 1;
            options.inJustDecodeBounds = true;
            InputStream inputStreamOpen = open(context, str);
            if (inputStreamOpen == null) {
                return null;
            }
            BitmapFactory.decodeStream(inputStreamOpen, null, options);
            inputStreamOpen.close();
            while (true) {
                int i3 = i2 * 2;
                if (options.outWidth / i3 < i) {
                    BitmapFactory.Options options2 = new BitmapFactory.Options();
                    options2.inSampleSize = i2;
                    InputStream inputStreamOpen2 = open(context, str);
                    Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen2, null, options2);
                    inputStreamOpen2.close();
                    return bitmapDecodeStream;
                }
                i2 = i3;
            }
        } catch (Throwable unused) {
            return null;
        }
    }

    private static InputStream open(Context context, String str) throws Exception {
        if (str.startsWith("builtin:")) {
            String strSubstring = str.substring(8);
            int i = 0;
            while (true) {
                String[] strArr = BUILTIN_IDS;
                if (i < strArr.length) {
                    if (strArr[i].equals(strSubstring)) {
                        return context.getAssets().open(BUILTIN_FILES[i]);
                    }
                    i++;
                } else {
                    return context.getAssets().open(BUILTIN_FILES[0]);
                }
            }
        } else {
            return new FileInputStream(new File(userDir(context), str.substring(5)));
        }
    }

    private static Bitmap currentBitmap(Context context) {
        Bitmap bitmap;
        String strCurrentId = currentId(context);
        if (strCurrentId.equals(cacheId) && (bitmap = cacheBmp) != null && !bitmap.isRecycled()) {
            return cacheBmp;
        }
        Bitmap bitmap2 = bitmap(context, strCurrentId, 720);
        if (bitmap2 != null) {
            cacheId = strCurrentId;
            cacheBmp = bitmap2;
        }
        return bitmap2;
    }

    public static void apply(Activity activity) {
        int iArgb;
        try {
            ViewGroup viewGroup = (ViewGroup) activity.findViewById(android.R.id.content);
            if (viewGroup == null) {
                return;
            }
            boolean zDark = dark(activity);
            ImageView imageView = null;
            View view = null;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                Object tag = viewGroup.getChildAt(i).getTag();
                if ("fxwall-bg".equals(tag)) {
                    imageView = (ImageView) viewGroup.getChildAt(i);
                }
                if ("fxwall-tint".equals(tag)) {
                    view = viewGroup.getChildAt(i);
                }
            }
            if (imageView == null) {
                imageView = new ImageView(activity);
                imageView.setTag("fxwall-bg");
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                viewGroup.addView(imageView, 0, new FrameLayout.LayoutParams(-1, -1));
                view = new View(activity);
                view.setTag("fxwall-tint");
                viewGroup.addView(view, 1, new FrameLayout.LayoutParams(-1, -1));
            }
            Bitmap bitmapCurrentBitmap = currentBitmap(activity);
            if (bitmapCurrentBitmap != null) {
                imageView.setImageBitmap(bitmapCurrentBitmap);
            }
            imageView.setBackgroundColor(zDark ? -15722453 : -1182985);
            int iFrost = ((int) (Frost.frost(activity) * 1.1f)) + 30;
            if (zDark) {
                iArgb = Color.argb(iFrost, 8, 12, 24);
            } else {
                iArgb = Color.argb(iFrost, 255, 252, 247);
            }
            view.setBackgroundColor(iArgb);
            int i2 = -16051936;
            activity.getWindow().setStatusBarColor(zDark ? -16051936 : -15723496);
            Window window = activity.getWindow();
            if (!zDark) {
                i2 = -15723496;
            }
            window.setNavigationBarColor(i2);
            for (int i3 = 0; i3 < viewGroup.getChildCount(); i3++) {
                View childAt = viewGroup.getChildAt(i3);
                Object tag2 = childAt.getTag();
                if (!"fxwall-bg".equals(tag2) && !"fxwall-tint".equals(tag2)) {
                    childAt.setBackgroundColor(0);
                    themeTree(activity, childAt, zDark);
                }
            }
        } catch (Throwable unused) {
        }
    }

    private static double lum(int i) {
        return (((((double) Color.red(i)) * 0.299d) + (((double) Color.green(i)) * 0.587d)) + (((double) Color.blue(i)) * 0.114d)) / 255.0d;
    }

    private static void themeTree(Context context, View view, boolean z) {
        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            WeakHashMap<View, Integer> weakHashMap = origText;
            Integer numValueOf = weakHashMap.get(textView);
            if (numValueOf == null) {
                numValueOf = Integer.valueOf(textView.getCurrentTextColor());
                weakHashMap.put(textView, numValueOf);
            }
            if (!z) {
                textView.setTextColor(numValueOf.intValue());
            } else {
                double dLum = lum(numValueOf.intValue());
                if (dLum < 0.3d) {
                    textView.setTextColor(-657414);
                } else if (dLum < 0.65d) {
                    textView.setTextColor(-3682085);
                } else {
                    textView.setTextColor(numValueOf.intValue());
                }
            }
        }
        Drawable background = view.getBackground();
        if (background instanceof GradientDrawable) {
            WeakHashMap<View, Drawable> weakHashMap2 = origBg;
            Drawable drawable = weakHashMap2.get(view);
            if (drawable != null || background == null) {
                background = drawable;
            } else {
                weakHashMap2.put(view, background);
            }
            if (z) {
                try {
                    ColorStateList color = ((GradientDrawable) background).getColor();
                    if (color != null) {
                        int defaultColor = color.getDefaultColor();
                        int iAlpha = Color.alpha(defaultColor);
                        if (iAlpha > 200 && lum(defaultColor) > 0.82d) {
                            view.setBackground(Frost.cardBg(context, 14.0f));
                        } else if (iAlpha < 120 && lum(defaultColor) < 0.3d) {
                            view.setBackground(Frost.solidBg(872415231, 14.0f, context));
                        }
                    }
                } catch (Throwable unused) {
                }
            } else if (background != null) {
                view.setBackground(background);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                themeTree(context, viewGroup.getChildAt(i), z);
            }
        }
    }

    public static void showPicker(final Activity activity, final Done done) {
        String str;
        int size;
        Lang.en(activity);
        ScrollView scrollView = new ScrollView(activity);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(Env.dp(activity, 16.0f), Env.dp(activity, 12.0f), Env.dp(activity, 16.0f), Env.dp(activity, 12.0f));
        scrollView.addView(linearLayout);
        TextView textView = new TextView(activity);
        StringBuilder sb = new StringBuilder();
        sb.append(manual(activity) ? "○ " : "● ");
        sb.append(Lang.t("跟随深浅色自动（白天/夜晚少女图）", "Follow light/dark automatically (day/night girl)"));
        textView.setText(sb.toString());
        textView.setTextSize(14.0f);
        textView.setPadding(Env.dp(activity, 12.0f), Env.dp(activity, 12.0f), Env.dp(activity, 12.0f), Env.dp(activity, 12.0f));
        textView.setBackground(Frost.cardBg(activity, 16.0f));
        linearLayout.addView(textView);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Env.dp(activity, 12.0f);
        linearLayout2.setLayoutParams(layoutParams);
        linearLayout.addView(linearLayout2);
        TextView textView2 = new TextView(activity);
        textView2.setText(Lang.t("＋ 添加图片（可多选，不限张数）", "＋ Add images (multi-select, no limit)"));
        textView2.setTextSize(15.0f);
        textView2.setGravity(17);
        textView2.setTextColor(-1);
        textView2.setBackground(Frost.solidBg(-14326805, 18.0f, activity));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, Env.dp(activity, 50.0f));
        layoutParams2.topMargin = Env.dp(activity, 12.0f);
        textView2.setLayoutParams(layoutParams2);
        linearLayout.addView(textView2);
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setTitle(Lang.t("更换壁纸", "Change wallpaper")).setView(scrollView).setNegativeButton(Lang.t("关闭", "Close"), (DialogInterface.OnClickListener) null).create();
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.Wall.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Wall.autoFollow(activity);
                Wall.apply(activity);
                alertDialogCreate.dismiss();
                Toast.makeText(activity, Lang.t("已跟随深浅色自动", "Now following light/dark automatically"), 0).show();
                Done done2 = done;
                if (done2 != null) {
                    done2.onDone();
                }
            }
        });
        textView2.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.Wall.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
                    intent.addCategory("android.intent.category.OPENABLE");
                    intent.setType("image/*");
                    intent.putExtra("android.intent.extra.ALLOW_MULTIPLE", true);
                    activity.startActivityForResult(intent, Wall.REQ_ADD);
                    alertDialogCreate.dismiss();
                } catch (Throwable unused) {
                    Toast.makeText(activity, Lang.t("打不开相册", "Can't open the gallery"), 0).show();
                }
            }
        });
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        int i = 0;
        int i2 = 0;
        while (true) {
            String[] strArr = BUILTIN_IDS;
            if (i2 >= strArr.length) {
                break;
            }
            arrayList.add("builtin:" + strArr[i2]);
            arrayList2.add(builtinNames()[i2]);
            i2++;
        }
        Iterator<File> it = userFiles(activity).iterator();
        while (true) {
            str = "file:";
            if (!it.hasNext()) {
                break;
            }
            arrayList.add("file:" + it.next().getName());
            arrayList2.add(Lang.t("我的图片", "My image"));
        }
        String strCurrentId = currentId(activity);
        int i3 = 0;
        LinearLayout linearLayout3 = null;
        while (i3 < arrayList.size()) {
            LinearLayout linearLayout4 = linearLayout3;
            if (i3 % 3 == 0) {
                LinearLayout linearLayout5 = new LinearLayout(activity);
                linearLayout5.setOrientation(i);
                linearLayout2.addView(linearLayout5);
                linearLayout4 = linearLayout5;
            }
            final String str2 = (String) arrayList.get(i3);
            boolean zStartsWith = str2.startsWith(str);
            FrameLayout frameLayout = new FrameLayout(activity);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(i, Env.dp(activity, 150.0f), 1.0f);
            LinearLayout linearLayout6 = linearLayout2;
            String str3 = str;
            layoutParams3.setMargins(Env.dp(activity, 4.0f), Env.dp(activity, 4.0f), Env.dp(activity, 4.0f), Env.dp(activity, 4.0f));
            frameLayout.setLayoutParams(layoutParams3);
            ImageView imageView = new ImageView(activity);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Bitmap bitmap = bitmap(activity, str2, 240);
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap);
            }
            imageView.setBackground(Frost.solidBg(dark(activity) ? -14998474 : -1511949, 16.0f, activity));
            frameLayout.addView(imageView, new FrameLayout.LayoutParams(-1, -1));
            TextView textView3 = new TextView(activity);
            StringBuilder sb2 = new StringBuilder();
            sb2.append((str2.equals(strCurrentId) && manual(activity)) ? "✓ " : "");
            sb2.append((String) arrayList2.get(i3));
            textView3.setText(sb2.toString());
            textView3.setTextSize(11.0f);
            textView3.setTextColor(-1);
            textView3.setGravity(17);
            textView3.setBackgroundColor(1711276032);
            textView3.setPadding(0, Env.dp(activity, 3.0f), 0, Env.dp(activity, 3.0f));
            FrameLayout.LayoutParams layoutParams4 = new FrameLayout.LayoutParams(-1, -2);
            layoutParams4.gravity = 80;
            frameLayout.addView(textView3, layoutParams4);
            if (zStartsWith) {
                TextView textView4 = new TextView(activity);
                textView4.setText("━");
                textView4.setTextSize(13.0f);
                textView4.setTextColor(-1);
                textView4.setGravity(17);
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setShape(1);
                gradientDrawable.setColor(-1750963);
                gradientDrawable.setStroke(Env.dp(activity, 2.0f), -1);
                textView4.setBackground(gradientDrawable);
                FrameLayout.LayoutParams layoutParams5 = new FrameLayout.LayoutParams(Env.dp(activity, 28.0f), Env.dp(activity, 28.0f));
                layoutParams5.gravity = 8388661;
                layoutParams5.setMargins(0, Env.dp(activity, 4.0f), Env.dp(activity, 4.0f), 0);
                frameLayout.addView(textView4, layoutParams5);
                textView4.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.Wall.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        new AlertDialog.Builder(activity).setTitle(Lang.t("删除这张壁纸？", "Delete this wallpaper?")).setMessage(Lang.t("只删你自己添加的这张，内置图不受影响", "Only deletes this image you added; built-ins are not affected")).setPositiveButton(Lang.t("删除", "Delete"), new DialogInterface.OnClickListener() { // from class: com.fx.relay.Wall.4.1
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialogInterface, int i4) {
                                File file = new File(Wall.userDir(activity), str2.substring(5));
                                boolean zEquals = str2.equals(Wall.currentId(activity));
                                file.delete();
                                if (zEquals) {
                                    Wall.autoFollow(activity);
                                }
                                String unused = Wall.cacheId = null;
                                Wall.apply(activity);
                                alertDialogCreate.dismiss();
                                Toast.makeText(activity, Lang.t("已删除", "Deleted"), 0).show();
                                Wall.showPicker(activity, done);
                            }
                        }).setNegativeButton(Lang.t("取消", "Cancel"), (DialogInterface.OnClickListener) null).show();
                    }
                });
            }
            frameLayout.setOnClickListener(new View.OnClickListener() { // from class: com.fx.relay.Wall.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Wall.pick(activity, str2);
                    Wall.apply(activity);
                    alertDialogCreate.dismiss();
                    Toast.makeText(activity, Lang.t("壁纸已更换", "Wallpaper changed"), 0).show();
                    Done done2 = done;
                    if (done2 != null) {
                        done2.onDone();
                    }
                }
            });
            linearLayout4.addView(frameLayout);
            i3++;
            linearLayout2 = linearLayout6;
            str = str3;
            i = 0;
            linearLayout3 = linearLayout4;
        }
        if (linearLayout3 != null && (size = arrayList.size() % 3) != 0) {
            for (size = arrayList.size() % 3; size < 3; size++) {
                View view = new View(activity);
                LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(0, Env.dp(activity, 150.0f), 1.0f);
                layoutParams6.setMargins(Env.dp(activity, 4.0f), Env.dp(activity, 4.0f), Env.dp(activity, 4.0f), Env.dp(activity, 4.0f));
                view.setLayoutParams(layoutParams6);
                linearLayout3.addView(view);
            }
        }
        alertDialogCreate.show();
    }

    public static int handleAddResult(Activity activity, Intent intent) {
        int i = 0;
        if (intent == null) {
            return 0;
        }
        ArrayList arrayList = new ArrayList();
        if (intent.getClipData() != null) {
            for (int i2 = 0; i2 < intent.getClipData().getItemCount(); i2++) {
                arrayList.add(intent.getClipData().getItemAt(i2).getUri());
            }
        } else if (intent.getData() != null) {
            arrayList.add(intent.getData());
        }
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            try {
                InputStream inputStreamOpenInputStream = activity.getContentResolver().openInputStream((Uri) it.next());
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpenInputStream);
                inputStreamOpenInputStream.close();
                if (bitmapDecodeStream != null) {
                    if (bitmapDecodeStream.getWidth() > 720) {
                        bitmapDecodeStream = Bitmap.createScaledBitmap(bitmapDecodeStream, 720, Math.round((bitmapDecodeStream.getHeight() * 720.0f) / bitmapDecodeStream.getWidth()), true);
                    }
                    FileOutputStream fileOutputStream = new FileOutputStream(new File(userDir(activity), "user_" + System.currentTimeMillis() + "_" + i + ".jpg"));
                    bitmapDecodeStream.compress(Bitmap.CompressFormat.JPEG, 85, fileOutputStream);
                    fileOutputStream.close();
                    i++;
                }
            } catch (Throwable unused) {
            }
        }
        return i;
    }
}
