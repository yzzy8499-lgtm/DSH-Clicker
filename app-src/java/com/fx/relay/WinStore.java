package com.fx.relay;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.util.HashSet;
import org.json.JSONArray;
import org.json.JSONObject;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class WinStore {
    private static final String FILE = "fxwin";
    public static final int MAX_POINTS = 20;
    public static final int PT_COUNT_DEF = 1;
    public static final int PT_HOLD_DEF = 100;
    public static final int PT_INT_DEF = 100;
    public static final int PT_SWIPE = 1;
    public static final int PT_TAP = 0;
    public static final int SWIPE_DUR_DEF = 300;
    private static WinCfg[] cache;

    private static float clamp(float f, float f2, float f3) {
        if (f < f2) {
            return f2;
        }
        return f > f3 ? f3 : f;
    }

    private WinStore() {
    }

    public static SharedPreferences sp(Context context) {
        return context.getSharedPreferences(FILE, 0);
    }

    private static String key(int i) {
        return "w" + i;
    }

    public static synchronized WinCfg[] all(Context context) {
        WinCfg[] winCfgArr = cache;
        if (winCfgArr != null) {
            return winCfgArr;
        }
        WinCfg[] winCfgArr2 = new WinCfg[30];
        int i = 0;
        while (true) {
            if (i >= 30) {
                break;
            }
            String string = sp(context).getString(key(i), null);
            WinCfg winCfgFromJson = WinCfg.fromJson(i, string);
            winCfgArr2[i] = winCfgFromJson;
            winCfgFromJson.assigned = string != null;
            i++;
        }
        if (!sp(context).getBoolean("inited", false)) {
            winCfgArr2[0].assigned = true;
            winCfgArr2[0].visible = true;
            save(context, winCfgArr2[0]);
            sp(context).edit().putBoolean("inited", true).apply();
        }
        if (sp(context).getInt("cfgver", 0) < 3) {
            for (int i2 = 0; i2 < 30; i2++) {
                WinCfg winCfg = winCfgArr2[i2];
                if (winCfg.assigned) {
                    winCfg.scale = 1.0f;
                    winCfg.opacity = 10;
                    winCfg.radiusDp = 25;
                    winCfg.count = 0;
                    winCfg.recCount = 1;
                    winCfg.holdMs = 100;
                    winCfg.intervalMs = 100;
                    winCfg.speed = 1.0f;
                    winCfg.drag = true;
                    winCfg.dots = true;
                    save(context, winCfg);
                }
            }
            SharedPreferences.Editor editorEdit = sp(context).edit();
            for (int i3 = 0; i3 < 30; i3++) {
                for (int i4 = 0; i4 < 4; i4++) {
                    editorEdit.remove("p" + i3 + "_" + i4);
                }
            }
            editorEdit.putInt("cfgver", 3).apply();
        }
        if (sp(context).getInt("dragver", 0) < 1) {
            for (int i5 = 0; i5 < 30; i5++) {
                WinCfg winCfg2 = winCfgArr2[i5];
                if (winCfg2.assigned) {
                    winCfg2.drag = true;
                    save(context, winCfg2);
                }
            }
            sp(context).edit().putInt("dragver", 1).apply();
        }
        if (sp(context).getInt("cfgver", 0) < 4) {
            for (int i6 = 0; i6 < 30; i6++) {
                WinCfg winCfg3 = winCfgArr2[i6];
                if (winCfg3.assigned) {
                    winCfg3.wPx = 200;
                    winCfg3.hPx = 200;
                    winCfg3.opacity = 20;
                    winCfg3.radiusDp = 10;
                    save(context, winCfg3);
                }
            }
            sp(context).edit().putInt("cfgver", 4).apply();
        }
        cache = winCfgArr2;
        return winCfgArr2;
    }

    public static synchronized int[] assignedIds(Context context) {
        int[] iArr;
        WinCfg[] winCfgArrAll = all(context);
        int i = 0;
        for (WinCfg winCfg : winCfgArrAll) {
            if (winCfg.assigned) {
                i++;
            }
        }
        iArr = new int[i];
        int i2 = 0;
        for (WinCfg winCfg2 : winCfgArrAll) {
            if (winCfg2.assigned) {
                int i3 = i2 + 1;
                iArr[i2] = winCfg2.id;
                i2 = i3;
            }
        }
        return iArr;
    }

    public static synchronized int add(Context context) {
        WinCfg[] winCfgArrAll = all(context);
        for (int i = 0; i < 30; i++) {
            if (!winCfgArrAll[i].assigned) {
                WinCfg winCfg = new WinCfg(i);
                winCfg.assigned = true;
                winCfgArrAll[i] = winCfg;
                save(context, winCfg);
                return i;
            }
        }
        return -1;
    }

    public static synchronized void remove(Context context, int i) {
        if (i < 0 || i >= 30) {
            return;
        }
        WinCfg[] winCfgArrAll = all(context);
        if (winCfgArrAll[i].assigned) {
            winCfgArrAll[i].assigned = false;
            winCfgArrAll[i] = new WinCfg(i);
            SharedPreferences.Editor editorEdit = sp(context).edit();
            editorEdit.remove(key(i));
            for (int i2 = 0; i2 < 4; i2++) {
                editorEdit.remove("p" + i + "_" + i2);
                editorEdit.remove("q" + i + "_" + i2);
                editorEdit.remove(swipeKey(i, i2));
            }
            editorEdit.apply();
        }
    }

    public static synchronized WinCfg get(Context context, int i) {
        return all(context)[Math.max(0, Math.min(29, i))];
    }

    public static synchronized void save(Context context, WinCfg winCfg) {
        sp(context).edit().putString(key(winCfg.id), winCfg.toJson().toString()).apply();
    }

    public static synchronized void reload() {
        cache = null;
    }

    public static float[] points(Context context, int i) {
        return points(context, i, Env.rotation(context));
    }

    public static float[] points(Context context, int i, int i2) {
        String string = sp(context).getString("p" + i + "_" + i2, null);
        int[] iArrRealSize = Env.realSize(context);
        if ("none".equals(string)) {
            return new float[0];
        }
        if (string == null || string.isEmpty()) {
            return new float[]{iArrRealSize[0] * 0.5f, iArrRealSize[1] * 0.5f};
        }
        String[] strArrSplit = string.split(";");
        float[] fArr = new float[strArrSplit.length * 2];
        int i3 = 0;
        for (String str : strArrSplit) {
            String[] strArrSplit2 = str.split(",");
            if (strArrSplit2.length == 2) {
                int i4 = i3 * 2;
                try {
                    fArr[i4] = Float.parseFloat(strArrSplit2[0]);
                    fArr[i4 + 1] = Float.parseFloat(strArrSplit2[1]);
                    i3++;
                } catch (NumberFormatException unused) {
                }
            }
        }
        if (i3 == 0) {
            return new float[]{iArrRealSize[0] * 0.5f, iArrRealSize[1] * 0.5f};
        }
        int i5 = i3 * 2;
        float[] fArr2 = new float[i5];
        System.arraycopy(fArr, 0, fArr2, 0, i5);
        return fArr2;
    }

    public static void setPoints(Context context, int i, float[] fArr) {
        if (fArr == null || fArr.length < 2) {
            sp(context).edit().putString("p" + i + "_" + Env.rotation(context), "none").apply();
            return;
        }
        StringBuilder sb = new StringBuilder();
        int i2 = 0;
        while (true) {
            int i3 = i2 + 1;
            if (i3 < fArr.length) {
                if (i2 > 0) {
                    sb.append(';');
                }
                sb.append(Math.round(fArr[i2]));
                sb.append(',');
                sb.append(Math.round(fArr[i3]));
                i2 += 2;
            } else {
                sp(context).edit().putString("p" + i + "_" + Env.rotation(context), sb.toString()).apply();
                return;
            }
        }
    }

    private static String swipeKey(int i, int i2) {
        return "s" + i + "_" + i2;
    }

    public static int[][] swipeData(Context context, int i) {
        float[] fArrPoints = points(context, i);
        int length = fArrPoints.length / 2;
        int[][] iArr = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, length, 4);
        int[] iArrRealSize = Env.realSize(context);
        for (int i2 = 0; i2 < length; i2++) {
            int[] iArr2 = iArr[i2];
            iArr2[0] = 0;
            int i3 = i2 * 2;
            iArr2[1] = Math.round(Math.min(iArrRealSize[0] - 1, fArrPoints[i3] + Env.dp(context, 120.0f)));
            iArr[i2][2] = Math.round(fArrPoints[i3 + 1]);
            iArr[i2][3] = 300;
        }
        String string = sp(context).getString(swipeKey(i, Env.rotation(context)), null);
        if (string != null && !string.isEmpty()) {
            String[] strArrSplit = string.split(";");
            for (int i4 = 0; i4 < length && i4 < strArrSplit.length; i4++) {
                String[] strArrSplit2 = strArrSplit[i4].split(",");
                if (strArrSplit2.length == 4) {
                    try {
                        iArr[i4][0] = Integer.parseInt(strArrSplit2[0].trim()) == 1 ? 1 : 0;
                        iArr[i4][1] = Integer.parseInt(strArrSplit2[1].trim());
                        iArr[i4][2] = Integer.parseInt(strArrSplit2[2].trim());
                        iArr[i4][3] = Math.max(50, Math.min(5000, Integer.parseInt(strArrSplit2[3].trim())));
                    } catch (NumberFormatException unused) {
                    }
                }
            }
        }
        return iArr;
    }

    public static void setSwipeData(Context context, int i, int[][] iArr) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < iArr.length; i2++) {
            if (i2 > 0) {
                sb.append(';');
            }
            sb.append(iArr[i2][0]);
            sb.append(',');
            sb.append(iArr[i2][1]);
            sb.append(',');
            sb.append(iArr[i2][2]);
            sb.append(',');
            sb.append(iArr[i2][3]);
        }
        sp(context).edit().putString(swipeKey(i, Env.rotation(context)), sb.toString()).apply();
    }

    public static boolean hasSwipe(Context context, int i) {
        for (int[] iArr : swipeData(context, i)) {
            if (iArr[0] == 1) {
                return true;
            }
        }
        return false;
    }

    public static boolean addPoint(Context context, int i) {
        return addPoint(context, i, 0);
    }

    public static boolean addPoint(Context context, int i, int i2) {
        float[] fArrPoints = points(context, i);
        if (fArrPoints.length / 2 >= 20) {
            return false;
        }
        int i3 = Env.realSize(context)[0];
        int i4 = Env.realSize(context)[1];
        float[] fArr = new float[fArrPoints.length + 2];
        System.arraycopy(fArrPoints, 0, fArr, 0, fArrPoints.length);
        int length = fArrPoints.length / 2;
        double radians = Math.toRadians(((double) (length % 6)) * 60.0d);
        double dDp = Env.dp(context, ((length / 6) * 26) + 42);
        int length2 = fArrPoints.length;
        float fCos = (float) ((((double) i3) * 0.5d) + (Math.cos(radians) * dDp));
        float f = i3 - 1;
        fArr[length2] = clamp(fCos, 1.0f, f);
        fArr[fArrPoints.length + 1] = clamp((float) ((((double) i4) * 0.5d) + (Math.sin(radians) * dDp)), 1.0f, i4 - 1);
        int[][] iArrSwipeData = swipeData(context, i);
        setPoints(context, i, fArr);
        int[][] iArr = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, iArrSwipeData.length + 1, 4);
        System.arraycopy(iArrSwipeData, 0, iArr, 0, iArrSwipeData.length);
        iArr[iArrSwipeData.length][0] = i2 == 1 ? 1 : 0;
        iArr[iArrSwipeData.length][1] = Math.round(clamp(fArr[fArrPoints.length] + Env.dp(context, 120.0f), 1.0f, f));
        iArr[iArrSwipeData.length][2] = Math.round(fArr[fArrPoints.length + 1]);
        iArr[iArrSwipeData.length][3] = 300;
        setSwipeData(context, i, iArr);
        return true;
    }

    public static boolean delPointAt(Context context, int i, int i2) {
        float[] fArrPoints = points(context, i);
        int length = fArrPoints.length / 2;
        if (i2 < 0 || i2 >= length) {
            return false;
        }
        int[][] iArrAllPointParams = allPointParams(context, i);
        int[][] iArrSwipeData = swipeData(context, i);
        int i3 = length - 1;
        float[] fArr = new float[i3 * 2];
        int[][] iArr = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, i3, 3);
        int[][] iArr2 = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, i3, 4);
        int i4 = 0;
        for (int i5 = 0; i5 < length; i5++) {
            if (i5 != i2) {
                int i6 = i4 * 2;
                int i7 = i5 * 2;
                fArr[i6] = fArrPoints[i7];
                fArr[i6 + 1] = fArrPoints[i7 + 1];
                iArr[i4] = iArrAllPointParams[i5];
                iArr2[i4] = iArrSwipeData[i5];
                i4++;
            }
        }
        setPoints(context, i, fArr);
        StringBuilder sb = new StringBuilder();
        for (int i8 = 0; i8 < iArr.length; i8++) {
            if (i8 > 0) {
                sb.append(';');
            }
            sb.append(iArr[i8][0]);
            sb.append(',');
            sb.append(iArr[i8][1]);
            sb.append(',');
            sb.append(iArr[i8][2]);
        }
        sp(context).edit().putString(paramsKey(i, Env.rotation(context)), sb.toString()).apply();
        setSwipeData(context, i, iArr2);
        return true;
    }

    public static boolean delPoint(Context context, int i) {
        int length = points(context, i).length / 2;
        return length > 0 && delPointAt(context, i, length - 1);
    }

    private static String paramsKey(int i, int i2) {
        return "q" + i + "_" + i2;
    }

    public static int[] pointParams(Context context, int i, int i2) {
        int[][] iArrAllPointParams = allPointParams(context, i);
        if (i2 < 0 || i2 >= iArrAllPointParams.length) {
            return new int[]{1, 100, 100};
        }
        return iArrAllPointParams[i2];
    }

    public static void setPointParams(Context context, int i, int i2, int i3, int i4, int i5) {
        int length = points(context, i).length / 2;
        int[][] iArrAllPointParams = allPointParams(context, i);
        if (i2 < 0 || i2 >= length) {
            return;
        }
        iArrAllPointParams[i2][0] = Math.max(0, Math.min(1000000, i3));
        iArrAllPointParams[i2][1] = i4 < 0 ? -1 : Math.max(1, Math.min(60000, i4));
        iArrAllPointParams[i2][2] = Math.max(1, Math.min(60000, i5));
        StringBuilder sb = new StringBuilder();
        for (int i6 = 0; i6 < length; i6++) {
            if (i6 > 0) {
                sb.append(';');
            }
            sb.append(iArrAllPointParams[i6][0]);
            sb.append(',');
            sb.append(iArrAllPointParams[i6][1]);
            sb.append(',');
            sb.append(iArrAllPointParams[i6][2]);
        }
        sp(context).edit().putString(paramsKey(i, Env.rotation(context)), sb.toString()).apply();
    }

    public static int[][] allPointParams(Context context, int i) {
        int length = points(context, i).length / 2;
        int[][] iArr = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, length, 3);
        String string = sp(context).getString(paramsKey(i, Env.rotation(context)), "");
        String[] strArrSplit = (string == null || string.isEmpty()) ? new String[0] : string.split(";");
        for (int i2 = 0; i2 < length; i2++) {
            int[] iArr2 = iArr[i2];
            iArr2[0] = 1;
            iArr2[1] = 100;
            iArr2[2] = 100;
            if (i2 < strArrSplit.length) {
                String[] strArrSplit2 = strArrSplit[i2].split(",");
                try {
                    if (strArrSplit2.length == 3) {
                        iArr[i2][0] = Integer.parseInt(strArrSplit2[0].trim());
                        iArr[i2][1] = Integer.parseInt(strArrSplit2[1].trim());
                        iArr[i2][2] = Integer.parseInt(strArrSplit2[2].trim());
                    }
                } catch (NumberFormatException unused) {
                }
            }
        }
        return iArr;
    }

    public static String recPath(int i) {
        // Coexist edition recordings live next to fxrelay3. The system property
        // only exists so JVM round-trip tests can redirect this to a temp dir;
        // on Android it is unset and the path is /data/local/tmp/fxrec3_<id>.txt.
        String dir = System.getProperty("dsh.fxrec.dir", "/data/local/tmp");
        return dir + "/fxrec3_" + i + ".txt";
    }

    private static String recDir() {
        return System.getProperty("dsh.fxrec.dir", "/data/local/tmp");
    }

    private static JSONObject winJson(Context context, int i) throws Exception {
        byte[] recBytes;
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("cfg", all(context)[i].toJson());
        JSONObject jSONObject2 = new JSONObject();
        JSONObject jSONObject3 = new JSONObject();
        JSONObject jSONObject4 = new JSONObject();
        for (int i2 = 0; i2 < 4; i2++) {
            String string = sp(context).getString("p" + i + "_" + i2, null);
            if (string != null) {
                jSONObject2.put(String.valueOf(i2), string);
            }
            String string2 = sp(context).getString("q" + i + "_" + i2, null);
            if (string2 != null) {
                jSONObject3.put(String.valueOf(i2), string2);
            }
            String string3 = sp(context).getString(swipeKey(i, i2), null);
            if (string3 != null) {
                jSONObject4.put(String.valueOf(i2), string3);
            }
        }
        jSONObject.put("points", jSONObject2);
        jSONObject.put("params", jSONObject3);
        jSONObject.put("swipes", jSONObject4);
        if (all(context)[i].hasRec) {
            // A shared config must carry its recording. Fail loudly instead of
            // silently exporting a config whose recording is missing (for
            // example when Shizuku is not authorized yet).
            recBytes = readRecBytes(i);
            if (recBytes == null || recBytes.length == 0) {
                throw new Exception(Lang.t("这个窗口有录制，但读不到录制文件。请先启动并授权 Shizuku，再重新分享", "This window has a recording, but the recording file could not be read. Start and authorize Shizuku, then share again"));
            }
            // Base64.NO_WRAP (2), same "rec" field as the original v1.7 export.
            jSONObject.put("rec", Base64.encodeToString(recBytes, 2));
        }
        return jSONObject;
    }

    public static byte[] readRecBytes(int i) {
        if (!ShizukuEx.ready()) {
            return null;
        }
        try {
            Process processNewProcess = ShizukuEx.newProcess(new String[]{"sh", "-c", "cat " + recPath(i) + " 2>/dev/null"});
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            InputStream inputStream = processNewProcess.getInputStream();
            byte[] bArr = new byte[8192];
            do {
                int i2 = inputStream.read(bArr);
                if (i2 > 0) {
                    byteArrayOutputStream.write(bArr, 0, i2);
                } else {
                    processNewProcess.waitFor();
                    byte[] byteArray = byteArrayOutputStream.toByteArray();
                    if (byteArray.length > 0) {
                        return byteArray;
                    }
                    return null;
                }
            } while (byteArrayOutputStream.size() <= 8388608);
            processNewProcess.destroy();
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }

    public static boolean writeRecBytes(int i, byte[] bArr) {
        if (ShizukuEx.ready() && bArr != null && bArr.length != 0) {
            try {
                Process processNewProcess = ShizukuEx.newProcess(new String[]{"sh", "-c", "mkdir -p " + recDir() + "; cat > " + recPath(i) + " && wc -c < " + recPath(i)});
                OutputStream outputStream = processNewProcess.getOutputStream();
                outputStream.write(bArr);
                outputStream.flush();
                outputStream.close();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                InputStream inputStream = processNewProcess.getInputStream();
                byte[] bArr2 = new byte[1024];
                while (true) {
                    int i2 = inputStream.read(bArr2);
                    if (i2 <= 0) {
                        processNewProcess.waitFor();
                        return new String(byteArrayOutputStream.toByteArray(), "UTF-8").trim().equals(String.valueOf(bArr.length));
                    }
                    byteArrayOutputStream.write(bArr2, 0, i2);
                }
            } catch (Throwable unused) {
            }
        }
        return false;
    }

    public static void deleteRecBytes(int i) {
        if (!ShizukuEx.ready()) {
            return;
        }
        try {
            Process process = ShizukuEx.newProcess(new String[]{"sh", "-c", "rm -f " + recPath(i)});
            process.waitFor();
        } catch (Throwable unused) {
        }
    }

    public static synchronized String exportJson(Context context) throws Exception {
        JSONObject jSONObject;
        jSONObject = new JSONObject();
        jSONObject.put("app", "DSH Clicker");
        jSONObject.put("version", 1);
        JSONArray jSONArray = new JSONArray();
        WinCfg[] winCfgArrAll = all(context);
        for (int i = 0; i < winCfgArrAll.length; i++) {
            if (winCfgArrAll[i].assigned) {
                jSONArray.put(winJson(context, i));
            }
        }
        jSONObject.put("wins", jSONArray);
        return jSONObject.toString(2);
    }

    public static synchronized String exportWinJson(Context context, int i) throws Exception {
        JSONObject jSONObject;
        jSONObject = new JSONObject();
        jSONObject.put("app", "DSH Clicker");
        jSONObject.put("version", 1);
        jSONObject.put("name", all(context)[i].name);
        JSONArray jSONArray = new JSONArray();
        jSONArray.put(winJson(context, i));
        jSONObject.put("wins", jSONArray);
        return jSONObject.toString(2);
    }

    public static synchronized int importJson(Context context, String str) throws Exception {
        return importJson(context, str, null);
    }

    public static synchronized int importJson(Context context, String str, String str2) throws Exception {
        return importJson(context, str, str2, false);
    }

    /**
     * Import shared windows without wiping existing ones.
     *
     * @param nameOverride name for the first imported window (rename/append), or
     *                     the existing name to replace when {@code overwrite} is true
     * @param overwrite    remove the existing window with {@code nameOverride} first
     *
     * Recording data travels in each window's Base64 "rec" field (the original
     * v1.7 format). It is written back to the new window's recording file and
     * hasRec is set only after the write is verified. If a config carries a
     * recording that cannot be written, the import fails instead of silently
     * dropping the recording. Configs without a recording import normally.
     */
    public static synchronized int importJson(Context context, String str, String nameOverride, boolean overwrite) throws Exception {
        JSONObject root = new JSONObject(str);
        JSONArray wins = root.optJSONArray("wins");
        if (wins == null) {
            throw new Exception(Lang.t("不是方案文件", "Not a profile file"));
        }
        WinCfg[] all = all(context);
        SharedPreferences.Editor editor = sp(context).edit();
        try {
            if (overwrite && nameOverride != null) {
                for (int i = 0; i < all.length; i++) {
                    if (all[i].assigned && all[i].name != null
                            && all[i].name.trim().equalsIgnoreCase(nameOverride.trim())) {
                        all[i] = new WinCfg(i);
                        editor.remove(key(i));
                        for (int r = 0; r < 4; r++) {
                            editor.remove("p" + i + "_" + r);
                            editor.remove("q" + i + "_" + r);
                            editor.remove(swipeKey(i, r));
                        }
                    }
                }
            }
            HashSet<String> usedNames = new HashSet<>();
            for (WinCfg cfg : all) {
                if (cfg.assigned && cfg.name != null) {
                    usedNames.add(cfg.name.trim().toLowerCase());
                }
            }
            String firstName = nameOverride != null ? nameOverride : root.optString("name", null);
            if (firstName != null && firstName.trim().isEmpty()) {
                firstName = null;
            }
            int imported = 0;
            for (int w = 0; w < wins.length(); w++) {
                JSONObject win = wins.optJSONObject(w);
                if (win == null) {
                    continue;
                }
                JSONObject cfgJson = win.optJSONObject("cfg");
                if (cfgJson == null) {
                    continue;
                }
                int slot = -1;
                for (int i = 0; i < 30; i++) {
                    if (!all[i].assigned) {
                        slot = i;
                        break;
                    }
                }
                if (slot < 0) {
                    break;
                }
                WinCfg cfg = WinCfg.fromJson(slot, cfgJson.toString());
                cfg.id = slot;
                cfg.assigned = true;
                if (imported == 0 && firstName != null) {
                    cfg.name = firstName.trim();
                }
                String baseName = cfg.name == null ? "" : cfg.name.trim();
                if (baseName.isEmpty()) {
                    baseName = Lang.t("窗口", "Window ") + (slot + 1);
                }
                String uniqueName = baseName;
                int suffix = 2;
                while (usedNames.contains(uniqueName.toLowerCase())) {
                    uniqueName = baseName + "-" + suffix;
                    suffix++;
                }
                cfg.name = uniqueName;
                usedNames.add(uniqueName.toLowerCase());

                cfg.hasRec = false;
                String rec = win.optString("rec", null);
                if (rec != null && !rec.isEmpty()) {
                    if (rec.length() > 12582912) {
                        throw new Exception(Lang.t("录制数据太大，导入不了", "Recording data is too large to import"));
                    }
                    byte[] recBytes;
                    try {
                        recBytes = Base64.decode(rec, 0);
                    } catch (Throwable e) {
                        throw new Exception(Lang.t("录制数据损坏，导入不了", "Recording data is corrupted and cannot be imported"));
                    }
                    if (recBytes.length == 0 || !writeRecBytes(slot, recBytes)) {
                        throw new Exception(Lang.t("配置里有录制，但写不进录制文件。请先启动并授权 Shizuku，再重新导入", "This config has a recording, but it could not be written. Start and authorize Shizuku, then import again"));
                    }
                    cfg.hasRec = true;
                } else {
                    // No recording in the config: clear any stale file left in
                    // this slot so it can never be replayed by accident.
                    deleteRecBytes(slot);
                }

                editor.putString(key(slot), cfg.toJson().toString());
                JSONObject points = win.optJSONObject("points");
                if (points != null) {
                    for (int r = 0; r < 4; r++) {
                        String v = points.optString(String.valueOf(r), null);
                        if (v != null) {
                            editor.putString("p" + slot + "_" + r, v);
                        }
                    }
                }
                JSONObject params = win.optJSONObject("params");
                if (params != null) {
                    for (int r = 0; r < 4; r++) {
                        String v = params.optString(String.valueOf(r), null);
                        if (v != null) {
                            editor.putString("q" + slot + "_" + r, v);
                        }
                    }
                }
                JSONObject swipes = win.optJSONObject("swipes");
                if (swipes != null) {
                    for (int r = 0; r < 4; r++) {
                        String v = swipes.optString(String.valueOf(r), null);
                        if (v != null) {
                            editor.putString(swipeKey(slot, r), v);
                        }
                    }
                }
                all[slot] = cfg;
                imported++;
            }
            if (imported == 0) {
                throw new Exception(Lang.t("方案里没有窗口，或窗口已满（最多30个）", "The profile has no windows, or the window list is full (30 max)"));
            }
            editor.putBoolean("inited", true);
            editor.putInt("cfgver", 4);
            editor.putInt("dragver", 1);
            editor.apply();
            cache = null;
            return imported;
        } catch (Exception e) {
            // Do not keep half-imported in-memory state; reload from prefs.
            cache = null;
            throw e;
        }
    }
}
