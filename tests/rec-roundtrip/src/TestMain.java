import android.content.Context;
import android.content.SharedPreferences;
import com.fx.relay.WinCfg;
import com.fx.relay.WinStore;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

public class TestMain {
    static class FakePrefs implements SharedPreferences {
        final Map<String, Object> map = new HashMap<>();
        public String getString(String k, String d) { Object v = map.get(k); return v == null ? d : (String) v; }
        public boolean getBoolean(String k, boolean d) { Object v = map.get(k); return v == null ? d : (Boolean) v; }
        public int getInt(String k, int d) { Object v = map.get(k); return v == null ? d : (Integer) v; }
        public Editor edit() {
            return new Editor() {
                public Editor putString(String k, String v) { map.put(k, v); return this; }
                public Editor putBoolean(String k, boolean v) { map.put(k, v); return this; }
                public Editor putInt(String k, int v) { map.put(k, v); return this; }
                public Editor remove(String k) { map.remove(k); return this; }
                public void apply() {}
            };
        }
    }
    static class FakeContext extends Context {
        final FakePrefs prefs = new FakePrefs();
        FakeContext() {
            prefs.map.put("inited", true);
            prefs.map.put("cfgver", 4);
            prefs.map.put("dragver", 1);
        }
        public SharedPreferences getSharedPreferences(String name, int mode) { return prefs; }
    }

    static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError("FAIL: " + label);
        System.out.println("PASS: " + label);
    }

    static WinCfg findByName(Context ctx, String name) {
        for (WinCfg c : WinStore.all(ctx)) {
            if (c.assigned && name.equals(c.name)) return c;
        }
        return null;
    }

    public static void main(String[] args) throws Exception {
        Path dir = Paths.get(System.getProperty("dsh.fxrec.dir"));
        Files.createDirectories(dir);
        byte[] rec = "REC synthetic\n0 100 200 0\n50 110 210 1\n".getBytes(StandardCharsets.UTF_8);

        // Source window with a recording, as the old v1.7 app would export it.
        FakeContext src = new FakeContext();
        WinStore.reload();
        WinCfg w = WinStore.all(src)[0];
        w.assigned = true; w.visible = true; w.name = "测试窗口"; w.action = 2; w.hasRec = true;
        WinStore.save(src, w);
        src.prefs.map.put("p0_0", "100,200;300,400");
        src.prefs.map.put("q0_0", "1,100,100;1,100,100");
        src.prefs.map.put("s0_0", "0,220,200,300;1,420,400,300");
        Files.write(Paths.get(WinStore.recPath(0)), rec);

        String exported = WinStore.exportWinJson(src, 0);
        JSONObject root = new JSONObject(exported);
        JSONObject win = root.getJSONArray("wins").getJSONObject(0);
        check(win.has("rec"), "export contains rec field");
        check(Arrays.equals(rec, java.util.Base64.getDecoder().decode(win.getString("rec"))),
                "exported rec bytes identical");
        check(win.getJSONObject("cfg").getBoolean("hasRec"), "exported cfg.hasRec=true");
        check("测试窗口".equals(root.getString("name")), "export carries window name");

        // Append into a fresh install (old exported config -> coexist edition).
        FakeContext dst = new FakeContext();
        WinStore.reload();
        Files.deleteIfExists(Paths.get(WinStore.recPath(0)));
        WinStore.importJson(dst, exported, "测试窗口", false);
        WinCfg imported = findByName(dst, "测试窗口");
        check(imported != null && imported.hasRec, "append import sets hasRec");
        check(Arrays.equals(rec, Files.readAllBytes(Paths.get(WinStore.recPath(imported.id)))),
                "append import rec file bytes identical");

        // Rename import keeps the recording under the new name/slot.
        WinStore.importJson(dst, exported, "改名窗口", false);
        WinCfg renamed = findByName(dst, "改名窗口");
        check(renamed != null && renamed.hasRec, "rename import sets hasRec");
        check(Arrays.equals(rec, Files.readAllBytes(Paths.get(WinStore.recPath(renamed.id)))),
                "rename import rec file bytes identical");

        // Overwrite import replaces the same-name window and its recording.
        byte[] rec2 = "REC overwritten\n".getBytes(StandardCharsets.UTF_8);
        JSONObject root2 = new JSONObject(exported);
        root2.getJSONArray("wins").getJSONObject(0).put("rec",
                java.util.Base64.getEncoder().encodeToString(rec2));
        WinStore.importJson(dst, root2.toString(), "测试窗口", true);
        WinCfg overwritten = findByName(dst, "测试窗口");
        check(overwritten != null && overwritten.hasRec, "overwrite import sets hasRec");
        check(Arrays.equals(rec2, Files.readAllBytes(Paths.get(WinStore.recPath(overwritten.id)))),
                "overwrite import rec file bytes identical");
        int count = 0;
        for (WinCfg c : WinStore.all(dst)) if (c.assigned && "测试窗口".equals(c.name)) count++;
        check(count == 1, "overwrite leaves exactly one same-name window");

        // Config without a recording imports without error, hasRec stays false.
        JSONObject root3 = new JSONObject(exported);
        root3.getJSONArray("wins").getJSONObject(0).remove("rec");
        root3.getJSONArray("wins").getJSONObject(0).getJSONObject("cfg").put("hasRec", false);
        WinStore.importJson(dst, root3.toString(), "无录制窗口", false);
        WinCfg noRec = findByName(dst, "无录制窗口");
        check(noRec != null && !noRec.hasRec, "no-recording import ok, hasRec=false");
        check(!Files.exists(Paths.get(WinStore.recPath(noRec.id))), "no stale rec file for no-recording import");

        System.out.println("ALL REC ROUND-TRIP TESTS PASSED");
    }
}
