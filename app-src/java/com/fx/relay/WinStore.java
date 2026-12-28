package com.fx.relay;

import android.content.Context;
import android.content.SharedPreferences;
import java.lang.reflect.Array;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class WinStore {
    private static final String FILE = "fxwin";
    public static final int MAX_POINTS = 20;
    public static final int PT_COUNT_DEF = 1;
    public static final int PT_HOLD_DEF = 100;
    public static final int PT_INT_DEF = 100;
    private static WinCfg[] cache;

    private WinStore() {
    }

    public static SharedPreferences sp(Context context) {
        return context.getSharedPreferences(FILE, 0);
    }

    private static String key(int i) {
        return "w" + i;
    }

    public static synchronized WinCfg[] all(Context context) {
        if (cache != null) {
            return cache;
        }
        WinCfg[] winCfgArr = new WinCfg[30];
        int i = 0;
        while (true) {
            boolean z = true;
            if (i >= 30) {
                break;
            }
            String string = sp(context).getString(key(i), null);
            winCfgArr[i] = WinCfg.fromJson(i, string);
            WinCfg winCfg = winCfgArr[i];
            if (string == null) {
                z = false;
            }
            winCfg.assigned = z;
            i++;
        }
        if (!sp(context).getBoolean("inited", false)) {
            winCfgArr[0].assigned = true;
            winCfgArr[0].visible = true;
            save(context, winCfgArr[0]);
            sp(context).edit().putBoolean("inited", true).apply();
        }
        if (sp(context).getInt("cfgver", 0) < 3) {
            for (int i2 = 0; i2 < 30; i2++) {
                WinCfg winCfg2 = winCfgArr[i2];
                if (winCfg2.assigned) {
                    winCfg2.scale = 1.0f;
                    winCfg2.opacity = 10;
                    winCfg2.radiusDp = 25;
                    winCfg2.count = 0;
                    winCfg2.recCount = 1;
                    winCfg2.holdMs = 100;
                    winCfg2.intervalMs = 100;
                    winCfg2.speed = 1.0f;
                    winCfg2.drag = true;
                    winCfg2.dots = true;
                    save(context, winCfg2);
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
                WinCfg winCfg3 = winCfgArr[i5];
                if (winCfg3.assigned) {
                    winCfg3.drag = true;
                    save(context, winCfg3);
                }
            }
            sp(context).edit().putInt("dragver", 1).apply();
        }
        if (sp(context).getInt("cfgver", 0) < 4) {
            for (int i6 = 0; i6 < 30; i6++) {
                WinCfg winCfg4 = winCfgArr[i6];
                if (winCfg4.assigned) {
                    winCfg4.wPx = 200;
                    winCfg4.hPx = 200;
                    winCfg4.opacity = 20;
                    winCfg4.radiusDp = 10;
                    save(context, winCfg4);
                }
            }
            sp(context).edit().putInt("cfgver", 4).apply();
        }
        cache = winCfgArr;
        return winCfgArr;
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
                } catch (NumberFormatException e) {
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
        StringBuilder sb = new StringBuilder();
        int i2 = 0;
        while (true) {
            int i3 = i2 + 1;
            if (i3 < fArr.length) {
                if (i2 > 0) {
                    sb.append(';');
                }
                sb.append(Math.round(fArr[i2])).append(',').append(Math.round(fArr[i3]));
                i2 += 2;
            } else {
                sp(context).edit().putString("p" + i + "_" + Env.rotation(context), sb.toString()).apply();
                return;
            }
        }
    }

    public static boolean addPoint(Context context, int i) {
        float[] fArrPoints = points(context, i);
        if (fArrPoints.length / 2 >= 20) {
            return false;
        }
        int i2 = Env.realSize(context)[0];
        int i3 = Env.realSize(context)[1];
        float[] fArr = new float[fArrPoints.length + 2];
        System.arraycopy(fArrPoints, 0, fArr, 0, fArrPoints.length);
        int nPts = fArrPoints.length / 2;
        double radians = Math.toRadians((nPts % 6) * 60.0d);
        double dDp = Env.dp(context, ((nPts / 6) * 26) + 42);
        fArr[fArrPoints.length] = clamp((float) ((i2 * 0.5d) + (Math.cos(radians) * dDp)), 1.0f, i2 - 1);
        fArr[fArrPoints.length + 1] = clamp((float) ((i3 * 0.5d) + (Math.sin(radians) * dDp)), 1.0f, i3 - 1);
        setPoints(context, i, fArr);
        return true;
    }

    private static float clamp(float f, float f2, float f3) {
        return f < f2 ? f2 : f > f3 ? f3 : f;
    }

    public static boolean delPoint(Context context, int i) {
        float[] fArrPoints = points(context, i);
        if (fArrPoints.length / 2 <= 1) {
            return false;
        }
        int length = fArrPoints.length - 2;
        float[] fArr = new float[length];
        System.arraycopy(fArrPoints, 0, fArr, 0, length);
        setPoints(context, i, fArr);
        int[][] iArrAllPointParams = allPointParams(context, i);
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < iArrAllPointParams.length - 1; i2++) {
            if (i2 > 0) {
                sb.append(';');
            }
            sb.append(iArrAllPointParams[i2][0]).append(',').append(iArrAllPointParams[i2][1]).append(',').append(iArrAllPointParams[i2][2]);
        }
        sp(context).edit().putString(paramsKey(i, Env.rotation(context)), sb.toString()).apply();
        return true;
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
            sb.append(iArrAllPointParams[i6][0]).append(',').append(iArrAllPointParams[i6][1]).append(',').append(iArrAllPointParams[i6][2]);
        }
        sp(context).edit().putString(paramsKey(i, Env.rotation(context)), sb.toString()).apply();
    }

    public static int[][] allPointParams(Context context, int i) {
        int length = points(context, i).length / 2;
        int[][] iArr = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, length, 3);
        String string = sp(context).getString(paramsKey(i, Env.rotation(context)), "");
        String[] strArrSplit = (string == null || string.isEmpty()) ? new String[0] : string.split(";");
        for (int i2 = 0; i2 < length; i2++) {
            iArr[i2][0] = 1;
            iArr[i2][1] = 100;
            iArr[i2][2] = 100;
            if (i2 < strArrSplit.length) {
                String[] strArrSplit2 = strArrSplit[i2].split(",");
                try {
                    if (strArrSplit2.length == 3) {
                        iArr[i2][0] = Integer.parseInt(strArrSplit2[0].trim());
                        iArr[i2][1] = Integer.parseInt(strArrSplit2[1].trim());
                        iArr[i2][2] = Integer.parseInt(strArrSplit2[2].trim());
                    }
                } catch (NumberFormatException e) {
                }
            }
        }
        return iArr;
    }

    public static String recPath(int i) {
        return "/data/local/tmp/fxrec2_" + i + ".txt";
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
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("cfg", winCfgArrAll[i].toJson());
                JSONObject jSONObject3 = new JSONObject();
                JSONObject jSONObject4 = new JSONObject();
                for (int i2 = 0; i2 < 4; i2++) {
                    String string = sp(context).getString("p" + i + "_" + i2, null);
                    if (string != null) {
                        jSONObject3.put(String.valueOf(i2), string);
                    }
                    String string2 = sp(context).getString("q" + i + "_" + i2, null);
                    if (string2 != null) {
                        jSONObject4.put(String.valueOf(i2), string2);
                    }
                }
                jSONObject2.put("points", jSONObject3);
                jSONObject2.put("params", jSONObject4);
                jSONArray.put(jSONObject2);
            }
        }
        jSONObject.put("wins", jSONArray);
        return jSONObject.toString(2);
    }

    public static synchronized int importJson(Context context, String str) throws Exception {
        int i;
        JSONObject jSONObjectOptJSONObject;
        JSONArray jSONArrayOptJSONArray = new JSONObject(str).optJSONArray("wins");
        if (jSONArrayOptJSONArray == null) {
            throw new Exception(Lang.t("不是方案文件", "Not a profile file"));
        }
        SharedPreferences.Editor editorEdit = sp(context).edit();
        for (int i2 = 0; i2 < 30; i2++) {
            editorEdit.remove(key(i2));
            for (int i3 = 0; i3 < 4; i3++) {
                editorEdit.remove("p" + i2 + "_" + i3);
                editorEdit.remove("q" + i2 + "_" + i3);
            }
        }
        i = 0;
        for (int i4 = 0; i4 < jSONArrayOptJSONArray.length() && i < 30; i4++) {
            JSONObject jSONObjectOptJSONObject2 = jSONArrayOptJSONArray.optJSONObject(i4);
            if (jSONObjectOptJSONObject2 != null && (jSONObjectOptJSONObject = jSONObjectOptJSONObject2.optJSONObject("cfg")) != null) {
                int iOptInt = jSONObjectOptJSONObject.optInt("id", i);
                if (iOptInt < 0 || iOptInt >= 30) {
                    iOptInt = i;
                }
                WinCfg winCfgFromJson = WinCfg.fromJson(iOptInt, jSONObjectOptJSONObject.toString());
                winCfgFromJson.id = iOptInt;
                winCfgFromJson.hasRec = false;
                editorEdit.putString(key(iOptInt), winCfgFromJson.toJson().toString());
                JSONObject jSONObjectOptJSONObject3 = jSONObjectOptJSONObject2.optJSONObject("points");
                if (jSONObjectOptJSONObject3 != null) {
                    for (int i5 = 0; i5 < 4; i5++) {
                        String strOptString = jSONObjectOptJSONObject3.optString(String.valueOf(i5), null);
                        if (strOptString != null) {
                            editorEdit.putString("p" + iOptInt + "_" + i5, strOptString);
                        }
                    }
                }
                JSONObject jSONObjectOptJSONObject4 = jSONObjectOptJSONObject2.optJSONObject("params");
                if (jSONObjectOptJSONObject4 != null) {
                    for (int i6 = 0; i6 < 4; i6++) {
                        String strOptString2 = jSONObjectOptJSONObject4.optString(String.valueOf(i6), null);
                        if (strOptString2 != null) {
                            editorEdit.putString("q" + iOptInt + "_" + i6, strOptString2);
                        }
                    }
                }
                i++;
            }
        }
        if (i == 0) {
            throw new Exception(Lang.t("方案里没有窗口", "The profile has no windows"));
        }
        editorEdit.putBoolean("inited", true);
        editorEdit.putInt("cfgver", 4);
        editorEdit.putInt("dragver", 1);
        editorEdit.apply();
        cache = null;
        return i;
    }
}
