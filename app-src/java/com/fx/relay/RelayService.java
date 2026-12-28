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
import android.widget.Toast;
import com.fx.relay.Relay;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

/* loaded from: classes.dex */
public class RelayService extends Service implements Relay.Listener {
    public static final String ACTION_STOP = "com.fx.relay.coexist2.STOP";
    private static final String CHANNEL = "relay2";
    private static final int NOTIF_ID = 1001;
    private static final String TAG = "fxrelay";
    public static volatile RelayService inst;
    private volatile boolean starting;
    private final FloatWin[] wins = new FloatWin[30];
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Set<Integer> jobWins = new HashSet();
    private int recWin = -1;
    private String lastExcl = "";
    private final Runnable tick = new Runnable() { // from class: com.fx.relay.RelayService.1
        @Override // java.lang.Runnable
        public void run() {
            for (FloatWin floatWin : RelayService.this.wins) {
                if (floatWin != null && floatWin.isShown()) {
                    floatWin.refresh();
                }
            }
            RelayService.this.pushExcl();
            RelayService.this.main.postDelayed(this, 700L);
        }
    };
    private final BroadcastReceiver screenOff = new BroadcastReceiver() { // from class: com.fx.relay.RelayService.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent != null && "android.intent.action.SCREEN_OFF".equals(intent.getAction())) {
                int i = RelayService.this.recWin;
                if (i >= 0) {
                    RelayService.this.stopRec(i);
                }
                RelayService.this.stopAll();
            }
        }
    };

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
        if (this.wins[i] == null) {
            this.wins[i] = new FloatWin(this, i);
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
        if (this.wins[i] != null) {
            this.wins[i].hide();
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
                if (this.wins[i] == null) {
                    this.wins[i] = new FloatWin(this, i);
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
        if (this.wins[i] != null) {
            this.wins[i].hide();
            this.wins[i] = null;
        }
        WinStore.remove(this, i);
        this.lastExcl = "";
        pushExcl();
        refreshAll();
    }

    public void expandWin(int i) {
        if (this.wins[i] == null || !this.wins[i].isShown()) {
            showWin(i);
        }
        if (this.wins[i] != null) {
            this.wins[i].setExpanded(true);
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
            if (this.wins[i] == null) {
                this.wins[i] = new FloatWin(this, i);
                this.wins[i].show();
            } else {
                this.wins[i].applyCfg();
            }
        } else if (this.wins[i] != null) {
            this.wins[i].hide();
            this.wins[i] = null;
        }
        this.lastExcl = "";
        pushExcl();
        refreshAll();
    }

    public void reloadWinsAfterImport() {
        stopAll();
        for (int i = 0; i < this.wins.length; i++) {
            if (this.wins[i] != null) {
                this.wins[i].hide();
                this.wins[i] = null;
            }
        }
        WinStore.reload();
        restoreWins();
        this.lastExcl = "";
        pushExcl();
        refreshAll();
    }

    public void toggleWin(int i) {
        if (isRunning(i) || this.recWin == i) {
            stopWin(i);
        } else {
            startWin(i);
        }
    }

    public void startWin(int i) {
        boolean z;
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
        pushGlobal();
        pushExcl();
        relay.send("TARGET " + i);
        relay.send(pointsCmd(i));
        int length = WinStore.points(this, i).length / 2;
        int i2 = 0;
        for (int i3 = 0; i3 < length; i3++) {
            int[] iArrPointParams = WinStore.pointParams(this, i, i3);
            if (iArrPointParams[1] >= 0) {
                z = false;
            } else {
                z = true;
            }
            relay.send("PSET " + i3 + " " + iArrPointParams[0] + " " + (z ? -1 : iArrPointParams[1]) + " " + iArrPointParams[2]);
        }
        relay.send("MODE " + winCfg.modeName());
        relay.send("COUNT " + winCfg.count);
        relay.send("YIELD 0");
        StringBuilder sbAppend = new StringBuilder().append("HOLD ");
        if (winCfg.trigger == 1) {
            i2 = 1;
        }
        relay.send(sbAppend.append(i2).toString());
        if (this.wins[i] != null) {
            this.wins[i].hideDotsNow();
        }
        relay.send("START");
        this.jobWins.add(Integer.valueOf(i));
        refreshAll();
    }

    public void stopWin(int i) {
        Relay relay = Relay.get();
        if (this.recWin == i) {
            stopRec(i);
            return;
        }
        if (this.jobWins.remove(Integer.valueOf(i)) && relay.isRunning()) {
            relay.send("STOP " + i);
        }
        refreshAll();
    }

    public void stopAll() {
        Relay relay = Relay.get();
        if (this.jobWins.isEmpty() && this.recWin < 0) {
            return;
        }
        this.jobWins.clear();
        if (relay.isRunning()) {
            relay.send("STOP");
        }
        refreshAll();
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
        if (this.wins[i] != null) {
            this.wins[i].hideDotsNow();
        }
        relay.send("TARGET " + i);
        relay.send("REC LOAD " + WinStore.recPath(i));
        relay.send("HOLD " + (z ? 1 : 0));
        relay.send("YIELD " + (z ? 0 : 2));
        relay.send("PLAY " + (z ? 1000 : winCfg.recCount) + " " + String.format(Locale.US, "%.2f", Float.valueOf(winCfg.speed)));
        this.jobWins.add(Integer.valueOf(i));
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
        StringBuilder sbAppend = new StringBuilder("POINTS ").append(length);
        for (int i2 = 0; i2 < length * 2; i2++) {
            sbAppend.append(' ').append(Math.round(fArrPoints[i2]));
        }
        return sbAppend.toString();
    }

    public void pushGlobal() {
        Relay relay = Relay.get();
        if (!relay.isRunning()) {
            return;
        }
        int[] iArrRealSize = Env.realSize(this);
        relay.send("SCREEN " + iArrRealSize[0] + " " + iArrRealSize[1]);
        float[] fArrCurrentAffine = currentAffine(this);
        relay.send(String.format(Locale.US, "AFF %.9f %.9f %.9f %.9f %.9f %.9f", Float.valueOf(fArrCurrentAffine[0]), Float.valueOf(fArrCurrentAffine[1]), Float.valueOf(fArrCurrentAffine[2]), Float.valueOf(fArrCurrentAffine[3]), Float.valueOf(fArrCurrentAffine[4]), Float.valueOf(fArrCurrentAffine[5])));
    }

    public void pushExcl() {
        int[] iArrRecFabRect;
        int[] iArrExclRect;
        Relay relay = Relay.get();
        if (!relay.isRunning()) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (FloatWin floatWin : this.wins) {
            if (floatWin != null && floatWin.isShown() && (iArrExclRect = floatWin.exclRect()) != null) {
                sb.append(' ').append(iArrExclRect[0]).append(' ').append(iArrExclRect[1]).append(' ').append(iArrExclRect[2]).append(' ').append(iArrExclRect[3]);
                i++;
            }
            if (floatWin != null && (iArrRecFabRect = floatWin.recFabRect()) != null) {
                sb.append(' ').append(iArrRecFabRect[0]).append(' ').append(iArrRecFabRect[1]).append(' ').append(iArrRecFabRect[2]).append(' ').append(iArrRecFabRect[3]);
                i++;
            }
        }
        String str = "EXCL " + i + ((Object) sb);
        if (!str.equals(this.lastExcl)) {
            this.lastExcl = str;
            relay.send(str);
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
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
        } catch (Throwable th) {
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
            new Thread(new Runnable() { // from class: com.fx.relay.RelayService.3
                @Override // java.lang.Runnable
                public final void run() {
                    RelayService.this.lambda$ensureStarted$1();
                }
            }, "fxrelay-start").start();
        }
    }

    public void lambda$ensureStarted$1() {
        final boolean zStart = Relay.get().start(getApplicationContext());
        this.main.post(new Runnable() { // from class: com.fx.relay.RelayService.4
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
        Toast.makeText(this, str, 0).show();
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.main.removeCallbacks(this.tick);
        try {
            unregisterReceiver(this.screenOff);
        } catch (Throwable th) {
        }
        if (inst == this) {
            inst = null;
        }
        for (int i = 0; i < this.wins.length; i++) {
            if (this.wins[i] != null) {
                this.wins[i].hide();
                this.wins[i] = null;
            }
        }
        Relay.get().removeListener(this);
        Relay.get().stopAsync();
        super.onDestroy();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // com.fx.relay.Relay.Listener
    public void onRelayEvent(String str) {
        Log.d(TAG, "event " + str);
        if (str.startsWith("EV DONE")) {
            int iTailId = tailId(str);
            if (iTailId >= 0) {
                this.jobWins.remove(Integer.valueOf(iTailId));
            }
            this.main.post(new Runnable() { // from class: com.fx.relay.RelayService.5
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
            }
            this.main.post(new Runnable() { // from class: com.fx.relay.RelayService.6
                @Override // java.lang.Runnable
                public final void run() {
                    RelayService.this.refreshAll();
                }
            });
            return;
        }
        if (str.startsWith("EV RECDONE")) {
            this.recWin = -1;
            this.main.post(new Runnable() { // from class: com.fx.relay.RelayService.7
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
        } catch (NumberFormatException e) {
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
        } catch (Throwable th) {
        }
    }

    private Notification buildNotification() {
        return new Notification.Builder(this, CHANNEL).setSmallIcon(android.R.drawable.ic_menu_compass).setContentTitle("DSH Clicker").setOngoing(true).setShowWhen(false).setPriority(-2).build();
    }
}
