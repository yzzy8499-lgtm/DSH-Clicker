package com.fx.relay;

/* Recovered from the v1.7 APK and cleaned for rebuilding. */
public final class Affine {
    private Affine() {
    }

    public static float applyX(float[] fArr, float f, float f2) {
        return (fArr[0] * f) + (fArr[1] * f2) + fArr[2];
    }

    public static float applyY(float[] fArr, float f, float f2) {
        return (fArr[3] * f) + (fArr[4] * f2) + fArr[5];
    }

    public static float[] defaultFor(Relay.Info info, int i, int i2, int i3) {
        float f;
        float f2;
        float f3;
        int i4;
        if (info != null && i > 0 && i2 > 0) {
            float f4 = info.xmax - info.xmin;
            float f5 = info.ymax - info.ymin;
            if (i3 == 1 || i3 == 3) {
                if (i3 == 1) {
                    f = (-f4) / i2;
                    f2 = info.xmax;
                    f3 = f5 / i;
                    i4 = info.ymin;
                } else {
                    f = f4 / i2;
                    f2 = info.xmin;
                    f3 = (-f5) / i;
                    i4 = info.ymax;
                }
                return new float[]{0.0f, f, f2, f3, 0.0f, i4};
            }
            float f6 = i;
            float f7 = f4 / f6;
            float f8 = info.xmin;
            float f9 = i2;
            float f10 = f5 / f9;
            float f11 = info.ymin;
            if (i3 == 2) {
                f7 = (-f4) / f6;
                f8 = info.xmax;
                f10 = (-f5) / f9;
                f11 = info.ymax;
            }
            return new float[]{f7, 0.0f, f8, 0.0f, f10, f11};
        }
        return new float[]{1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f};
    }
}
