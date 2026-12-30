package com.fx.relay;
import java.io.IOException;
public final class ShizukuEx {
    public static boolean ready() { return true; }
    public static Process newProcess(String[] cmd) throws IOException {
        return new ProcessBuilder(cmd).start();
    }
}
