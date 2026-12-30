package com.fx.relay;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public class RelayService extends Service implements Relay.Listener {
    public static final String ACTION_STOP = "com.fx.relay.coexist3.STOP";
    private static final String CHANNEL = "relay2";
    private static final int NOTIF_ID = 1001;
    private static final String TAG = "fxrelay";
    public static volatile RelayService inst;
    private volatile boolean starting;
    private final FloatWin[] wins = new FloatWin[30];
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Set<Integer> jobWins = new HashSet();
    private final Map<Integer, boolean[]> swipeJobs = new HashMap();
    private final Set<Integer> playWins = new HashSet();
    private int recWin = -1;
    private String lastExcl = "";
    private final Runnable tick = new Runnable() { // from class: com.fx.relay.RelayService.1
        @Override // java.lang.Runnable
        public void run() {
            try {
                for (FloatWin floatWin : RelayService.this.wins) {
                    if (floatWin != null && floatWin.isShown()) {
                        floatWin.refresh();
                    }
                }
                RelayService.this.pushExcl();
            } catch (Throwable unused) {
            }
            RelayService.this.main.postDelayed(this, 700L);
        }
    };
    private final BroadcastReceiver screenOff = new BroadcastReceiver() { // from class: com.fx.relay.RelayService.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent == null || !"android.intent.action.SCREEN_OFF".equals(intent.getAction())) {
                return;
            }
            int i = RelayService.this.recWin;
            if (i >= 0) {
                RelayService.this.stopRec(i);
            }
            RelayService.this.stopAll();
        }
    };

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    public static void start(Context context) {
        context.startForegroundService(new Intent(context, (Class<?>) RelayService.class));
    }

    public static void stop(Context context) {
        context.stopService(new Intent(context, (Class<?>) RelayService.class));
    }

    public static boolean isRunning(Context context) {
        return Relay.get().isRunning();
    }

    public boolean isRunning(int i) {
        return this.jobWins.contains(Integer.valueOf(i));
    }

    public boolean anyRunning() {
        return !this.jobWins.isEmpty();
    }

    private int otherRunning(int i) {
        Iterator<Integer> it = this.jobWins.iterator();
        while (it.hasNext()) {
            int iIntValue = it.next().intValue();
            if (iIntValue != i) {
                return iIntValue;
            }
        }
        return -1;
    }

    public int recWin() {
        return this.recWin;
    }

    public static float[] currentAffine(Context context) {
        Relay relay = Relay.get();
        int[] iArrRealSize = Env.realSize(context);
        return Affine.defaultFor(relay.info(), iArrRealSize[0], iArrRealSize[1], Env.rotation(context));
    }

    public FloatWin win(int i) {
        return this.wins[i];
    }

    public void showWin(int i) {
        WinCfg winCfg = WinStore.get(this, i);
        winCfg.visible = true;
        WinStore.save(this, winCfg);
        FloatWin[] floatWinArr = this.wins;
        if (floatWinArr[i] == null) {
            floatWinArr[i] = new FloatWin(this, i);
        }
        this.wins[i].show();
        this.lastExcl = "";
        pushExcl();
        refreshAll();
    }

    public void hideWin(int i) {
        if (isRunning(i) || this.recWin == i) {
            stopWin(i);
        }
        WinCfg winCfg = WinStore.get(this, i);
        winCfg.visible = false;
        WinStore.save(this, winCfg);
        FloatWin floatWin = this.wins[i];
        if (floatWin != null) {
            floatWin.hide();
            this.wins[i] = null;
        }
        this.lastExcl = "";
        pushExcl();
        refreshAll();
    }

    private void restoreWins() {
        WinCfg[] winCfgArrAll = WinStore.all(this);
        for (int i = 0; i < 30; i++) {
            if (winCfgArrAll[i].assigned && winCfgArrAll[i].visible) {
                FloatWin[] floatWinArr = this.wins;
                if (floatWinArr[i] == null) {
                    floatWinArr[i] = new FloatWin(this, i);
                }
                this.wins[i].show();
            }
        }
    }

    public int addWin() {
        int iAdd = WinStore.add(this);
        if (iAdd < 0) {
            toast(Lang.t("最多 30 个悬浮窗", "Max 30 floating windows"));
            return -1;
        }
        showWin(iAdd);
        return iAdd;
    }

    public void deleteWin(int i) {
        if (isRunning(i) || this.recWin == i) {
            stopWin(i);
        }
        FloatWin floatWin = this.wins[i];
        if (floatWin != null) {
            floatWin.hide();
            this.wins[i] = null;
        }
        WinStore.remove(this, i);
        this.lastExcl = "";
        pushExcl();
        refreshAll();
    }

    public void expandWin(int i) {
        FloatWin floatWin = this.wins[i];
        if (floatWin == null || !floatWin.isShown()) {
            showWin(i);
        }
        FloatWin floatWin2 = this.wins[i];
        if (floatWin2 != null) {
            floatWin2.setExpanded(true);
        }
    }

    public void onLangChanged() {
        Lang.en(this);
        for (FloatWin floatWin : this.wins) {
            if (floatWin != null && floatWin.isShown()) {
                floatWin.rebuildLang();
            }
        }
    }

    public void refreshAll() {
        for (FloatWin floatWin : this.wins) {
            if (floatWin != null && floatWin.isShown()) {
                floatWin.refresh();
            }
        }
    }

    public void onWinCfgChanged(int i) {
        if (WinStore.get(this, i).visible) {
            FloatWin[] floatWinArr = this.wins;
            FloatWin floatWin = floatWinArr[i];
            if (floatWin == null) {
                floatWinArr[i] = new FloatWin(this, i);
                this.wins[i].show();
            } else {
                floatWin.applyCfg();
            }
        } else {
            FloatWin floatWin2 = this.wins[i];
            if (floatWin2 != null) {
                floatWin2.hide();
                this.wins[i] = null;
            }
        }
        this.lastExcl = "";
        pushExcl();
        refreshAll();
    }

    public void reloadWinsAfterImport() {
        stopAll();
        int i = 0;
        while (true) {
            FloatWin[] floatWinArr = this.wins;
            if (i < floatWinArr.length) {
                FloatWin floatWin = floatWinArr[i];
                if (floatWin != null) {
                    floatWin.hide();
                    this.wins[i] = null;
                }
                i++;
            } else {
                WinStore.reload();
                restoreWins();
                this.lastExcl = "";
                pushExcl();
                refreshAll();
                return;
            }
        }
    }

    public void toggleWin(int i) {
        if (isRunning(i) || this.recWin == i) {
            stopWin(i);
        } else {
            startWin(i);
        }
    }

    public void startWin(int i) {
        Relay relay = Relay.get();
        WinCfg winCfg = WinStore.get(this, i);
        if (!relay.isRunning()) {
            toast(Lang.t("守护进程还没就绪", "Daemon is not ready yet"));
            ensureStarted();
            return;
        }
        if (winCfg.action == 2) {
            recToggle(i);
            return;
        }
        if (WinStore.points(this, i).length == 0) {
            toast(Lang.t("没有触点，先添加触点", "No points — add one first"));
            return;
        }
        if (WinStore.hasSwipe(this, i)) {
            startSwipeWin(i, winCfg);
            return;
        }
        pushGlobal();
        pushExcl();
        relay.send("TARGET " + i);
        relay.send(pointsCmd(i));
        int length = WinStore.points(this, i).length / 2;
        for (int i2 = 0; i2 < length; i2++) {
            int[] iArrPointParams = WinStore.pointParams(this, i, i2);
            boolean z = iArrPointParams[1] < 0;
            StringBuilder sb = new StringBuilder("PSET ");
            sb.append(i2);
            sb.append(" ");
            sb.append(iArrPointParams[0]);
            sb.append(" ");
            sb.append(z ? -1 : iArrPointParams[1]);
            sb.append(" ");
            sb.append(iArrPointParams[2]);
            relay.send(sb.toString());
        }
        relay.send("MODE " + winCfg.modeName());
        relay.send("COUNT " + winCfg.count);
        relay.send("YIELD 0");
        StringBuilder sb2 = new StringBuilder("HOLD ");
        sb2.append(winCfg.trigger == 1 ? 1 : 0);
        relay.send(sb2.toString());
        FloatWin floatWin = this.wins[i];
        if (floatWin != null) {
            floatWin.hideDotsNow();
        }
        relay.send("START");
        this.jobWins.add(Integer.valueOf(i));
        refreshAll();
    }

    private void startSwipeWin(final int i, WinCfg winCfg) {
        pushGlobal();
        pushExcl();
        FloatWin floatWin = this.wins[i];
        if (floatWin != null) {
            floatWin.hideDotsNow();
        }
        final boolean[] zArr = {false};
        this.swipeJobs.put(Integer.valueOf(i), zArr);
        this.jobWins.add(Integer.valueOf(i));
        refreshAll();
        final float[] fArrPoints = WinStore.points(this, i);
        final int[][] iArrAllPointParams = WinStore.allPointParams(this, i);
        final int[][] iArrSwipeData = WinStore.swipeData(this, i);
        final int i2 = winCfg.action;
        final int i3 = winCfg.trigger == 1 ? 0 : winCfg.count;
        new Thread(new Runnable() { // from class: com.fx.relay.RelayService.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (i2 == 0) {
                        RelayService.this.runSwipeMulti(i, fArrPoints, iArrAllPointParams, iArrSwipeData, i3, zArr);
                    } else {
                        RelayService.this.runSwipeSeq(i, fArrPoints, iArrAllPointParams, iArrSwipeData, i3, zArr);
                    }
                } finally {
                    RelayService.this.main.post(new Runnable() { // from class: com.fx.relay.RelayService.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            RelayService.this.swipeJobs.remove(Integer.valueOf(i));
                            RelayService.this.jobWins.remove(Integer.valueOf(i));
                            RelayService.this.refreshAll();
                        }
                    });
                }
            }
        }, "fxswipe-" + i).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runSwipeSeq(int i, float[] fArr, int[][] iArr, int[][] iArr2, int i2, boolean[] zArr) {
        int length = fArr.length / 2;
        int i3 = 0;
        while (!zArr[0]) {
            if (i2 > 0 && i3 >= i2) {
                return;
            }
            for (int i4 = 0; i4 < length && !zArr[0]; i4++) {
                int i5 = iArr[i4][0];
                if (i5 <= 0) {
                    i5 = i2 > 0 ? 1 : Integer.MAX_VALUE;
                }
                for (int i6 = 0; i6 < i5 && !zArr[0]; i6++) {
                    execPoint(fArr, iArr, iArr2, i4);
                    sleepStop(iArr[i4][2], zArr);
                }
            }
            i3++;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runSwipeMulti(int i, final float[] fArr, final int[][] iArr, final int[][] iArr2, final int i2, final boolean[] zArr) {
        int length = fArr.length / 2;
        Thread[] threadArr = new Thread[length];
        for (int i3 = 0; i3 < length; i3++) {
            final int i4 = i3;
            Thread thread = new Thread(new Runnable() { // from class: com.fx.relay.RelayService.4
                @Override // java.lang.Runnable
                public void run() {
                    int i5 = iArr[i4][0];
                    if (i5 <= 0 && (i5 = i2) <= 0) {
                        i5 = Integer.MAX_VALUE;
                    }
                    for (int i6 = 0; i6 < i5 && !zArr[0]; i6++) {
                        RelayService.this.execPoint(fArr, iArr, iArr2, i4);
                        RelayService.sleepStop(iArr[i4][2], zArr);
                    }
                }
            }, "fxswipe-" + i + "-" + i3);
            threadArr[i3] = thread;
            thread.start();
        }
        for (int i5 = 0; i5 < length; i5++) {
            try {
                threadArr[i5].join();
            } catch (InterruptedException unused) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void execPoint(float[] fArr, int[][] iArr, int[][] iArr2, int i) {
        Relay relay = Relay.get();
        if (relay.isRunning()) {
            int i2 = i * 2;
            float f = fArr[i2];
            float f2 = fArr[i2 + 1];
            if (iArr2[i][0] == 1) {
                float[] fArrCurrentAffine = currentAffine(this);
                int iRound = Math.round(Affine.applyX(fArrCurrentAffine, f, f2));
                int iRound2 = Math.round(Affine.applyY(fArrCurrentAffine, f, f2));
                int[] iArr3 = iArr2[i];
                int iRound3 = Math.round(Affine.applyX(fArrCurrentAffine, iArr3[1], iArr3[2]));
                int[] iArr4 = iArr2[i];
                int iRound4 = Math.round(Affine.applyY(fArrCurrentAffine, iArr4[1], iArr4[2]));
                int iMax = Math.max(50, Math.min(5000, iArr2[i][3]));
                relay.send("FEED " + iRound + " " + iRound2 + " " + iRound3 + " " + iRound4 + " " + iMax);
                sleepMs((long) iMax);
                return;
            }
            int i3 = iArr[i][1];
            int iMax2 = i3 < 0 ? 100 : Math.max(1, Math.min(60000, i3));
            relay.send("TAP " + Math.round(f) + " " + Math.round(f2) + " " + iMax2);
            sleepMs((long) iMax2);
        }
    }

    private static void sleepMs(long j) {
        try {
            Thread.sleep(Math.max(0L, j));
        } catch (InterruptedException unused) {
            Thread.currentThread().interrupt();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void sleepStop(long j, boolean[] zArr) {
        long jCurrentTimeMillis = System.currentTimeMillis() + Math.max(0L, j);
        while (!zArr[0]) {
            long jCurrentTimeMillis2 = jCurrentTimeMillis - System.currentTimeMillis();
            if (jCurrentTimeMillis2 <= 0) {
                return;
            } else {
                sleepMs(Math.min(jCurrentTimeMillis2, 50L));
            }
        }
    }

    public void stopWin(int i) {
        String str;
        Relay relay = Relay.get();
        if (this.recWin == i) {
            stopRec(i);
            return;
        }
        boolean[] zArrRemove = this.swipeJobs.remove(Integer.valueOf(i));
        if (zArrRemove != null) {
            zArrRemove[0] = true;
        }
        boolean zRemove = this.playWins.remove(Integer.valueOf(i));
        if (this.jobWins.remove(Integer.valueOf(i)) && relay.isRunning()) {
            if (zRemove) {
                str = "STOP";
            } else {
                str = "STOP " + i;
            }
            relay.send(str);
        }
        refreshAll();
    }

    public void stopAll() {
        Relay relay = Relay.get();
        if (!this.jobWins.isEmpty() || this.recWin >= 0) {
            Iterator<boolean[]> it = this.swipeJobs.values().iterator();
            while (it.hasNext()) {
                it.next()[0] = true;
            }
            this.swipeJobs.clear();
            this.playWins.clear();
            this.jobWins.clear();
            if (relay.isRunning()) {
                relay.send("STOP");
            }
            refreshAll();
        }
    }

    private void recToggle(int i) {
        Relay relay = Relay.get();
        WinCfg winCfg = WinStore.get(this, i);
        if (this.recWin == i) {
            stopRec(i);
            return;
        }
        int iOtherRunning = otherRunning(i);
        if (iOtherRunning >= 0) {
            toast(Lang.t("「", "“") + WinStore.get(this, iOtherRunning).name + Lang.t("」正在运行", "” is running"));
            return;
        }
        if (isRunning(i)) {
            stopWin(i);
        }
        pushGlobal();
        pushExcl();
        relay.send("REC START");
        this.recWin = i;
        winCfg.hasRec = false;
        WinStore.save(this, winCfg);
        toast(Lang.t("录制中：再按一次录制按钮结束", "Recording: tap the record button again to finish"));
        refreshAll();
    }

    public void playWin(int i) {
        playWin(i, false);
    }

    public void playWin(int i, boolean z) {
        Relay relay = Relay.get();
        WinCfg winCfg = WinStore.get(this, i);
        int iOtherRunning = otherRunning(i);
        if (iOtherRunning >= 0) {
            toast(Lang.t("「", "“") + WinStore.get(this, iOtherRunning).name + Lang.t("」正在运行", "” is running"));
            return;
        }
        if (!winCfg.hasRec) {
            toast(Lang.t("这个窗口还没有录制", "This window has no recording yet"));
            return;
        }
        if (!relay.isRunning()) {
            toast(Lang.t("守护进程还没就绪", "Daemon is not ready yet"));
            ensureStarted();
            return;
        }
        if (this.recWin == i) {
            stopRec(i);
        }
        if (isRunning(i)) {
            stopWin(i);
        }
        pushGlobal();
        pushExcl();
        FloatWin floatWin = this.wins[i];
        if (floatWin != null) {
            floatWin.hideDotsNow();
        }
        relay.send("TARGET " + i);
        relay.send("REC LOAD " + WinStore.recPath(i));
        relay.send("HOLD " + (z ? 1 : 0));
        StringBuilder sb = new StringBuilder("YIELD ");
        sb.append(z ? 0 : 2);
        relay.send(sb.toString());
        StringBuilder sb2 = new StringBuilder("PLAY ");
        sb2.append(z ? 1000 : winCfg.recCount);
        sb2.append(" ");
        sb2.append(String.format(Locale.US, "%.2f", Float.valueOf(winCfg.speed)));
        relay.send(sb2.toString());
        this.jobWins.add(Integer.valueOf(i));
        this.playWins.add(Integer.valueOf(i));
        this.recWin = -1;
        refreshAll();
    }

    public void stopRec(int i) {
        Relay relay = Relay.get();
        WinCfg winCfg = WinStore.get(this, i);
        relay.send("REC STOP");
        relay.send("REC SAVE " + WinStore.recPath(i));
        winCfg.hasRec = true;
        WinStore.save(this, winCfg);
        this.recWin = -1;
        refreshAll();
        toast(Lang.t("录制已保存", "Recording saved"));
    }

    public void clearRec(int i) {
        WinCfg winCfg = WinStore.get(this, i);
        winCfg.hasRec = false;
        WinStore.save(this, winCfg);
        Relay relay = Relay.get();
        if (relay.isRunning()) {
            relay.send("REC CLEAR");
        }
        refreshAll();
    }

    private String pointsCmd(int i) {
        float[] fArrPoints = WinStore.points(this, i);
        int length = fArrPoints.length / 2;
        StringBuilder sb = new StringBuilder("POINTS ");
        sb.append(length);
        for (int i2 = 0; i2 < length * 2; i2++) {
            sb.append(' ');
            sb.append(Math.round(fArrPoints[i2]));
        }
        return sb.toString();
    }

    public void pushGlobal() {
        Relay relay = Relay.get();
        if (relay.isRunning()) {
            int[] iArrRealSize = Env.realSize(this);
            relay.send("SCREEN " + iArrRealSize[0] + " " + iArrRealSize[1]);
            float[] fArrCurrentAffine = currentAffine(this);
            relay.send(String.format(Locale.US, "AFF %.9f %.9f %.9f %.9f %.9f %.9f", Float.valueOf(fArrCurrentAffine[0]), Float.valueOf(fArrCurrentAffine[1]), Float.valueOf(fArrCurrentAffine[2]), Float.valueOf(fArrCurrentAffine[3]), Float.valueOf(fArrCurrentAffine[4]), Float.valueOf(fArrCurrentAffine[5])));
        }
    }

    public void pushExcl() {
        int[] iArrRecFabRect;
        int[] iArrExclRect;
        Relay relay = Relay.get();
        if (relay.isRunning()) {
            StringBuilder sb = new StringBuilder();
            int i = 0;
            for (FloatWin floatWin : this.wins) {
                if (floatWin != null && floatWin.isShown() && (iArrExclRect = floatWin.exclRect()) != null) {
                    sb.append(' ');
                    sb.append(iArrExclRect[0]);
                    sb.append(' ');
                    sb.append(iArrExclRect[1]);
                    sb.append(' ');
                    sb.append(iArrExclRect[2]);
                    sb.append(' ');
                    sb.append(iArrExclRect[3]);
                    i++;
                }
                if (floatWin != null && (iArrRecFabRect = floatWin.recFabRect()) != null) {
                    sb.append(' ');
                    sb.append(iArrRecFabRect[0]);
                    sb.append(' ');
                    sb.append(iArrRecFabRect[1]);
                    sb.append(' ');
                    sb.append(iArrRecFabRect[2]);
                    sb.append(' ');
                    sb.append(iArrRecFabRect[3]);
                    i++;
                }
            }
            String str = "EXCL " + i + ((Object) sb);
            if (str.equals(this.lastExcl)) {
                return;
            }
            this.lastExcl = str;
            relay.send(str);
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        CrashLog.install(this);
        Lang.en(this);
        inst = this;
        Relay.get().addListener(this);
        createChannel();
        try {
            IntentFilter intentFilter = new IntentFilter("android.intent.action.SCREEN_OFF");
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(this.screenOff, intentFilter, 4);
            } else {
                registerReceiver(this.screenOff, intentFilter);
            }
        } catch (Throwable unused) {
        }
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopSelf();
            return 2;
        }
        try {
            startForeground(NOTIF_ID, buildNotification());
        } catch (Throwable th) {
            Log.w(TAG, "startForeground: " + th);
        }
        restoreWins();
        ensureStarted();
        this.main.removeCallbacks(this.tick);
        this.main.postDelayed(this.tick, 700L);
        return 2;
    }

    public void ensureStarted() {
        if (this.starting) {
            return;
        }
        if (Relay.get().isRunning()) {
            pushGlobal();
            pushExcl();
            refreshAll();
        } else {
            this.starting = true;
            new Thread(new Runnable() { // from class: com.fx.relay.RelayService.5
                @Override // java.lang.Runnable
                public final void run() {
                    RelayService.this.lambda$ensureStarted$1();
                }
            }, "fxrelay-start").start();
        }
    }

    public void lambda$ensureStarted$1() {
        final boolean zStart = Relay.get().start(getApplicationContext());
        this.main.post(new Runnable() { // from class: com.fx.relay.RelayService.6
            @Override // java.lang.Runnable
            public final void run() {
                RelayService.this.lambda$ensureStarted$0(zStart);
            }
        });
    }

    public void lambda$ensureStarted$0(boolean z) {
        this.starting = false;
        if (z) {
            pushGlobal();
            pushExcl();
            toast(Lang.t("已接管触摸屏", "Touchscreen grabbed"));
        } else {
            toast(Lang.t("启动失败：", "Start failed: ") + Relay.get().lastError());
        }
        refreshAll();
    }

    private void toast(String str) {
        SysToast.show(this, str, 0);
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.main.removeCallbacks(this.tick);
        try {
            unregisterReceiver(this.screenOff);
        } catch (Throwable unused) {
        }
        for (int i = 0; i < this.wins.length; i++) {
            if (this.wins[i] != null) {
                this.wins[i].hide();
                this.wins[i] = null;
            }
        }
        Relay.get().removeListener(this);
        Relay.get().stopAsync();
        if (inst == this) {
            inst = null;
        }
        super.onDestroy();
    }

    @Override // com.fx.relay.Relay.Listener
    public void onRelayEvent(String str) {
        Log.d(TAG, "event " + str);
        if (str.startsWith("EV DONE")) {
            int iTailId = tailId(str);
            if (iTailId >= 0) {
                this.jobWins.remove(Integer.valueOf(iTailId));
                this.playWins.remove(Integer.valueOf(iTailId));
            }
            this.main.post(new Runnable() { // from class: com.fx.relay.RelayService.7
                @Override // java.lang.Runnable
                public final void run() {
                    RelayService.this.refreshAll();
                }
            });
            return;
        }
        if (str.startsWith("EV TRIGUP")) {
            int iTailId2 = tailId(str);
            if (iTailId2 >= 0) {
                this.jobWins.remove(Integer.valueOf(iTailId2));
                this.playWins.remove(Integer.valueOf(iTailId2));
            }
            this.main.post(new Runnable() { // from class: com.fx.relay.RelayService.8
                @Override // java.lang.Runnable
                public final void run() {
                    RelayService.this.refreshAll();
                }
            });
            return;
        }
        if (str.startsWith("EV RECDONE")) {
            this.recWin = -1;
            this.main.post(new Runnable() { // from class: com.fx.relay.RelayService.9
                @Override // java.lang.Runnable
                public final void run() {
                    RelayService.this.refreshAll();
                }
            });
        }
    }

    private static int tailId(String str) {
        String[] strArrSplit = str.trim().split(" +");
        if (strArrSplit.length < 3) {
            return -1;
        }
        try {
            return Integer.parseInt(strArrSplit[2]);
        } catch (NumberFormatException unused) {
            return -1;
        }
    }

    @Override // com.fx.relay.Relay.Listener
    public void onRelayLog(String str) {
        Log.d(TAG, str);
    }

    private void createChannel() {
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (notificationManager == null) {
            return;
        }
        NotificationChannel notificationChannel = new NotificationChannel(CHANNEL, Lang.t("连点器运行中", "Clicker running"), 0);
        notificationChannel.setShowBadge(false);
        notificationChannel.setSound(null, null);
        notificationChannel.enableVibration(false);
        notificationManager.createNotificationChannel(notificationChannel);
        try {
            notificationManager.deleteNotificationChannel("relay");
        } catch (Throwable unused) {
        }
    }

    private Notification buildNotification() {
        return new Notification.Builder(this, CHANNEL).setSmallIcon(android.R.drawable.ic_menu_compass).setContentTitle("DSH Clicker").setOngoing(true).setShowWhen(false).setPriority(-2).build();
    }
}
