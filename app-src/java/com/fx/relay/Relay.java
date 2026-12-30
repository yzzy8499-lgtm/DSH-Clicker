package com.fx.relay;

import android.content.Context;
import android.os.Build;
import android.util.Log;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class Relay {
    private static final Relay INSTANCE = new Relay();
    private static final Pattern READY = Pattern.compile("name=(.*?) xr=(-?\\d+),(-?\\d+) yr=(-?\\d+),(-?\\d+) slots=(\\d+) synth=(\\d+) grab=(\\d+)");
    public static final String REMOTE = "/data/local/tmp/fxrelay3";
    private static final String TAG = "fxrelay";
    private volatile Info info;
    private Process proc;
    private volatile boolean running;
    private int tapCounter;
    private BufferedWriter writer;
    private volatile String lastError = "";
    private final List<Listener> listeners = new CopyOnWriteArrayList();
    private final AtomicBoolean startingGuard = new AtomicBoolean(false);

    public interface Listener {
        void onRelayEvent(String str);

        void onRelayLog(String str);
    }

    public static final class Info {
        public boolean grab;
        public int slots;
        public int synth;
        public int xmax;
        public int xmin;
        public int ymax;
        public int ymin;
        public String dev = "";
        public String name = "";

        public String shortName() {
            StringBuilder sb = new StringBuilder();
            sb.append(this.name);
            sb.append(" · ");
            sb.append(this.dev.startsWith("/dev/input/") ? this.dev.substring(11) : this.dev);
            return sb.toString();
        }

        public String toString() {
            return shortName() + " · x[" + this.xmin + ".." + this.xmax + "] y[" + this.ymin + ".." + this.ymax + "]";
        }
    }

    public static Relay get() {
        return INSTANCE;
    }

    private Relay() {
    }

    public boolean isRunning() {
        return this.running;
    }

    public Info info() {
        return this.info;
    }

    public String lastError() {
        return this.lastError;
    }

    public void bumpTaps() {
        this.tapCounter++;
    }

    public int taps() {
        return this.tapCounter;
    }

    public void addListener(Listener listener) {
        if (listener == null || this.listeners.contains(listener)) {
            return;
        }
        this.listeners.add(listener);
    }

    public void removeListener(Listener listener) {
        this.listeners.remove(listener);
    }

    private void fireEvent(String str) {
        Iterator<Listener> it = this.listeners.iterator();
        while (it.hasNext()) {
            try {
                it.next().onRelayEvent(str);
            } catch (Throwable unused) {
            }
        }
    }

    private void fireLog(String str) {
        Iterator<Listener> it = this.listeners.iterator();
        while (it.hasNext()) {
            try {
                it.next().onRelayLog(str);
            } catch (Throwable unused) {
            }
        }
    }

    public static String abiTag() {
        for (String str : Build.SUPPORTED_ABIS) {
            if (str.startsWith("arm64")) {
                return "arm64";
            }
            if (str.startsWith("armeabi")) {
                return "arm";
            }
            if (str.startsWith("x86_64")) {
                return "x86_64";
            }
        }
        return null;
    }

    public static byte[] assetBinary(Context context) throws IOException {
        String strAbiTag = abiTag();
        if (strAbiTag == null) {
            throw new IOException(Lang.t("不支持的 ABI: ", "Unsupported ABI: ") + Build.SUPPORTED_ABIS[0]);
        }
        InputStream inputStreamOpen = context.getAssets().open("bin/fxrelay-" + strAbiTag);
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(98304);
            byte[] bArr = new byte[8192];
            while (true) {
                int i = inputStreamOpen.read(bArr);
                if (i <= 0) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, i);
            }
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            if (inputStreamOpen != null) {
                inputStreamOpen.close();
            }
            return byteArray;
        } catch (Throwable th) {
            if (inputStreamOpen != null) {
                try {
                    inputStreamOpen.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static void deploy(Context context) throws Exception {
        byte[] bArrAssetBinary = assetBinary(context);
        final Process processNewProcess = ShizukuEx.newProcess(new String[]{"sh", "-c", "mkdir -p /data/local/tmp; head -c " + bArrAssetBinary.length + " > /data/local/tmp/.fxrelay3.new && chmod 700 /data/local/tmp/.fxrelay3.new && mv -f /data/local/tmp/.fxrelay3.new /data/local/tmp/fxrelay3 && wc -c < /data/local/tmp/fxrelay3"});
        final StringBuilder sb = new StringBuilder();
        Thread thread = new Thread(new Runnable() { // from class: com.fx.relay.Relay.1
            @Override // java.lang.Runnable
            public final void run() {
                try {
                    Relay.lambda$deploy$0(processNewProcess, sb);
                } catch (IOException unused) {
                }
            }
        }, "fxrelay-deploy");
        thread.setDaemon(true);
        thread.start();
        OutputStream outputStream = processNewProcess.getOutputStream();
        outputStream.write(bArrAssetBinary);
        outputStream.flush();
        thread.join(20000L);
        if (thread.isAlive()) {
            processNewProcess.destroy();
            throw new IOException(Lang.t("部署超时（shell 未结束）", "Deploy timed out (shell did not finish)"));
        }
        String strDrain = drain(processNewProcess.getErrorStream());
        long j = -1;
        for (String str : sb.toString().split("\\s+")) {
            if (str.matches("\\d+")) {
                j = Long.parseLong(str);
            }
        }
        if (j == bArrAssetBinary.length) {
            return;
        }
        throw new IOException(Lang.t("部署校验失败: 期望 ", "Deploy verify failed: expected ") + bArrAssetBinary.length + Lang.t(" 字节, 实际 ", " bytes, got ") + j + " " + strDrain);
    }

    static void lambda$deploy$0(Process process, StringBuilder sb) throws IOException {
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            while (true) {
                String line = bufferedReader.readLine();
                if (line != null) {
                    sb.append(line);
                    sb.append('\n');
                } else {
                    bufferedReader.close();
                    return;
                }
            }
        } catch (IOException unused) {
        }
    }

    private static String drain(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            int i = 0;
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                }
                int i2 = i + 1;
                if (i >= 200) {
                    break;
                }
                sb.append(line);
                sb.append('\n');
                i = i2;
            }
            bufferedReader.close();
        } catch (IOException unused) {
        }
        return sb.toString();
    }

    public boolean start(Context context) {
        if (this.running) {
            return true;
        }
        if (!this.startingGuard.compareAndSet(false, true)) {
            this.lastError = Lang.t("守护进程正在启动中，已阻止重复启动", "Daemon is already starting; duplicate start blocked");
            return false;
        }
        try {
            return startInner(context);
        } finally {
            this.startingGuard.set(false);
        }
    }

    private String otherDaemon() {
        try {
            final Process processNewProcess = ShizukuEx.newProcess(new String[]{"sh", "-c", "ps -A -o PID,ARGS 2>/dev/null || ps -A"});
            final StringBuilder sb = new StringBuilder();
            Thread thread = new Thread(new Runnable() { // from class: com.fx.relay.Relay.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(processNewProcess.getInputStream(), StandardCharsets.UTF_8));
                        while (true) {
                            String line = bufferedReader.readLine();
                            if (line != null) {
                                StringBuilder sb2 = sb;
                                sb2.append(line);
                                sb2.append('\n');
                            } else {
                                bufferedReader.close();
                                return;
                            }
                        }
                    } catch (IOException unused) {
                    }
                }
            }, "fxrelay-ps");
            thread.setDaemon(true);
            thread.start();
            thread.join(5000L);
            if (thread.isAlive()) {
                processNewProcess.destroy();
                return null;
            }
            Pattern patternCompile = Pattern.compile("fxrelay(z|2|3)?(?![0-9A-Za-z])");
            for (String str : sb.toString().split("\n")) {
                if (!str.contains("--probe") && !str.contains("sh -c") && !str.contains(".fxrelay") && !str.contains("head -c") && !str.contains("ps -A")) {
                    Matcher matcher = patternCompile.matcher(str);
                    if (matcher.find()) {
                        return matcher.group();
                    }
                }
            }
            return null;
        } catch (Throwable th) {
            Log.w(TAG, "otherDaemon check failed: " + th);
            return null;
        }
    }

    private boolean startInner(Context context) {
        this.lastError = "";
        if (!ShizukuEx.ready()) {
            this.lastError = Lang.t("Shizuku 未连接或未授权", "Shizuku not connected or not granted");
            return false;
        }
        String strOtherDaemon = otherDaemon();
        if (strOtherDaemon != null) {
            this.lastError = Lang.t("检测到另一个连点器实例正在运行（" + strOtherDaemon + "），已阻止重复启动，请先停掉另一个版本", "Another clicker instance is already running (" + strOtherDaemon + "); duplicate start blocked, stop the other version first");
            fireLog(this.lastError);
            return false;
        }
        try {
            deploy(context);
            try {
                final Process processNewProcess = ShizukuEx.newProcess(new String[]{"sh", "-c", "exec /data/local/tmp/fxrelay3 --verbose"});
                this.proc = processNewProcess;
                final CountDownLatch countDownLatch = new CountDownLatch(1);
                Thread thread = new Thread(new Runnable() { // from class: com.fx.relay.Relay.3
                    @Override // java.lang.Runnable
                    public final void run() {
                        try {
                            Relay.this.lambda$start$1(processNewProcess, countDownLatch);
                        } catch (IOException unused) {
                        }
                    }
                }, "fxrelay-out");
                thread.setDaemon(true);
                thread.start();
                Thread thread2 = new Thread(new Runnable() { // from class: com.fx.relay.Relay.4
                    @Override // java.lang.Runnable
                    public final void run() {
                        try {
                            Relay.this.lambda$start$2(processNewProcess);
                        } catch (IOException unused) {
                        }
                    }
                }, "fxrelay-err");
                thread2.setDaemon(true);
                thread2.start();
                try {
                    this.writer = new BufferedWriter(new OutputStreamWriter(processNewProcess.getOutputStream(), StandardCharsets.UTF_8));
                    try {
                        if (!countDownLatch.await(12L, TimeUnit.SECONDS)) {
                            this.lastError = this.lastError.isEmpty() ? Lang.t("daemon 12 秒未就绪", "daemon not ready after 12s") : this.lastError;
                            stop();
                            return false;
                        }
                        if (this.running) {
                            return true;
                        }
                        if (this.lastError.isEmpty()) {
                            this.lastError = Lang.t("daemon 启动后立即退出", "daemon exited right after starting");
                        }
                        stop();
                        return false;
                    } catch (InterruptedException unused) {
                        Thread.currentThread().interrupt();
                        stop();
                        return false;
                    }
                } catch (Throwable unused2) {
                    this.lastError = Lang.t("无法打开控制通道", "Can't open the control channel");
                    stop();
                    return false;
                }
            } catch (Exception e) {
                this.lastError = Lang.t("启动失败: ", "Start failed: ") + e.getMessage();
                return false;
            }
        } catch (Exception e2) {
            this.lastError = Lang.t("投放 daemon 失败: ", "Failed to deploy daemon: ") + e2.getMessage();
            return false;
        }
    }

    public void lambda$start$1(Process process, CountDownLatch countDownLatch) throws IOException {
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                }
                if (line.startsWith("OK READY")) {
                    this.info = parseInfo(line);
                    this.running = true;
                    countDownLatch.countDown();
                } else if (line.startsWith("EV ")) {
                    fireEvent(line);
                } else if (line.startsWith("ERR ")) {
                    this.lastError = line;
                    fireLog(line);
                } else {
                    fireLog(line);
                }
            }
            bufferedReader.close();
        } catch (IOException e) {
            Log.d(TAG, "stdout closed: " + e.getMessage());
        }
        this.running = false;
        this.info = null;
        countDownLatch.countDown();
        fireLog(Lang.t("daemon 已退出", "daemon exited"));
    }

    public void lambda$start$2(Process process) throws IOException {
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8));
            while (true) {
                String line = bufferedReader.readLine();
                if (line != null) {
                    fireLog("! " + line);
                } else {
                    bufferedReader.close();
                    return;
                }
            }
        } catch (IOException unused) {
        }
    }

    private static Info parseInfo(String str) {
        int iIndexOf;
        Info info = new Info();
        Matcher matcher = READY.matcher(str);
        if (!matcher.find()) {
            return info;
        }
        info.name = matcher.group(1).trim();
        info.xmin = Integer.parseInt(matcher.group(2));
        info.xmax = Integer.parseInt(matcher.group(3));
        info.ymin = Integer.parseInt(matcher.group(4));
        info.ymax = Integer.parseInt(matcher.group(5));
        info.slots = Integer.parseInt(matcher.group(6));
        info.synth = Integer.parseInt(matcher.group(7));
        info.grab = "1".equals(matcher.group(8));
        int iIndexOf2 = str.indexOf("dev=");
        if (iIndexOf2 >= 0 && (iIndexOf = str.indexOf(" name=", iIndexOf2)) > iIndexOf2) {
            info.dev = str.substring(iIndexOf2 + 4, iIndexOf);
        }
        return info;
    }

    public synchronized void send(String str) {
        BufferedWriter bufferedWriter = this.writer;
        if (bufferedWriter == null) {
            return;
        }
        try {
            bufferedWriter.write(str);
            bufferedWriter.write(10);
            bufferedWriter.flush();
        } catch (IOException e) {
            fireLog(Lang.t("控制通道写入失败: ", "Control channel write failed: ") + e.getMessage());
        }
    }

    public synchronized void stop() {
        try {
            send("QUIT");
        } catch (Throwable unused) {
        }
        try {
            Thread.sleep(150L);
        } catch (InterruptedException unused2) {
        }
        Process process = this.proc;
        this.proc = null;
        this.writer = null;
        if (process != null) {
            try {
                Thread.sleep(250L);
            } catch (InterruptedException unused3) {
            }
            try {
                process.destroy();
            } catch (Throwable unused4) {
            }
        }
        this.running = false;
        this.info = null;
    }

    public void stopAsync() {
        new Thread(new Runnable() { // from class: com.fx.relay.Relay.5
            @Override // java.lang.Runnable
            public final void run() {
                Relay.this.stop();
            }
        }, "fxrelay-stop").start();
    }
}
