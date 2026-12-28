package com.fx.relay;

import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 配置文件统一放 Documents/DSH连点器/。
 * Android 10+ 用 MediaStore 写公共 Documents（免权限，自己建的文件可读写删改名）；
 * 失败时兜底到应用专属外部目录 Documents/DSH连点器。
 */
public final class ConfigFiles {
    public static final String DIR_NAME = "DSH连点器";
    public static final String CURRENT = "当前配置.json";

    public static final class Item {
        public String name;
        public Uri uri;      // MediaStore uri，兜底文件时为 null
        public File file;    // 兜底文件
        public long modified;
    }

    private ConfigFiles() {}

    private static Uri collection() {
        return MediaStore.Files.getContentUri("external");
    }

    private static String relPath() {
        return Environment.DIRECTORY_DOCUMENTS + "/" + DIR_NAME;
    }

    private static File fallbackDir(Context c) {
        File d = new File(c.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), DIR_NAME);
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static List<Item> list(Context c) {
        List<Item> out = new ArrayList<Item>();
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                String[] proj = {MediaStore.MediaColumns._ID,
                        MediaStore.MediaColumns.DISPLAY_NAME,
                        MediaStore.MediaColumns.DATE_MODIFIED};
                String sel = MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ?";
                Cursor cur = c.getContentResolver().query(collection(), proj, sel,
                        new String[]{relPath() + "%"}, MediaStore.MediaColumns.DATE_MODIFIED + " DESC");
                if (cur != null) {
                    while (cur.moveToNext()) {
                        Item it = new Item();
                        it.uri = ContentUris.withAppendedId(collection(), cur.getLong(0));
                        it.name = cur.getString(1);
                        it.modified = cur.getLong(2);
                        if (it.name != null) out.add(it);
                    }
                    cur.close();
                }
            } catch (Throwable ignored) {}
        }
        // 兜底目录里的也列出来（去重按名字）
        try {
            File[] fs = fallbackDir(c).listFiles();
            if (fs != null) for (File f : fs) {
                if (!f.isFile()) continue;
                boolean dup = false;
                for (Item it : out) if (it.name.equals(f.getName())) { dup = true; break; }
                if (!dup) {
                    Item it = new Item();
                    it.name = f.getName(); it.file = f; it.modified = f.lastModified() / 1000;
                    out.add(it);
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static String read(Context c, Item it) throws Exception {
        InputStream in = it.uri != null
                ? c.getContentResolver().openInputStream(it.uri)
                : new FileInputStream(it.file);
        if (in == null) throw new Exception(Lang.t("打不开这个文件", "Can't open this file"));
        BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line).append('\n');
        br.close();
        return sb.toString();
    }

    /** 写入/覆盖同名配置，返回 Item。 */
    public static Item write(Context c, String name, String text) throws Exception {
        if (!name.toLowerCase().endsWith(".json")) name = name + ".json";
        // 先找同名
        for (Item it : list(c)) {
            if (it.name.equals(name)) {
                OutputStream os = it.uri != null
                        ? c.getContentResolver().openOutputStream(it.uri, "wt")
                        : new FileOutputStream(it.file);
                if (os == null) throw new Exception(Lang.t("写不进去", "Can't write to it"));
                os.write(text.getBytes(StandardCharsets.UTF_8));
                os.close();
                return it;
            }
        }
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, relPath());
                Uri uri = c.getContentResolver().insert(collection(), v);
                if (uri != null) {
                    OutputStream os = c.getContentResolver().openOutputStream(uri, "wt");
                    if (os != null) {
                        os.write(text.getBytes(StandardCharsets.UTF_8));
                        os.close();
                        Item it = new Item(); it.name = name; it.uri = uri;
                        return it;
                    }
                }
            } catch (Throwable ignored) {}
        }
        File f = new File(fallbackDir(c), name);
        FileOutputStream fos = new FileOutputStream(f);
        fos.write(text.getBytes(StandardCharsets.UTF_8));
        fos.close();
        Item it = new Item(); it.name = name; it.file = f;
        return it;
    }

    public static boolean delete(Context c, Item it) {
        try {
            if (it.uri != null) return c.getContentResolver().delete(it.uri, null, null) > 0;
            return it.file != null && it.file.delete();
        } catch (Throwable t) { return false; }
    }

    public static boolean rename(Context c, Item it, String newName) {
        if (!newName.toLowerCase().endsWith(".json")) newName = newName + ".json";
        try {
            if (it.uri != null) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, newName);
                return c.getContentResolver().update(it.uri, v, null, null) > 0;
            }
            return it.file != null && it.file.renameTo(new File(it.file.getParent(), newName));
        } catch (Throwable t) { return false; }
    }

    /** 把当前窗口方案同步到 Documents/DSH连点器/当前配置.json，不丢现有配置。 */
    public static void syncCurrent(final Context c) {
        new Thread(new Runnable() {
            public void run() {
                try { write(c, CURRENT, WinStore.exportJson(c)); }
                catch (Throwable ignored) {}
            }
        }, "fxcfg-sync").start();
    }
}
