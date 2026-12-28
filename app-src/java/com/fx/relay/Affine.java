package com.fx.relay;

import com.fx.relay.Relay;

/* loaded from: classes.dex */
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
        float f4;
        if (info != null && i > 0 && i2 > 0) {
            float f5 = info.xmax - info.xmin;
            float f6 = info.ymax - info.ymin;
            if (i3 == 1 || i3 == 3) {
                if (i3 == 1) {
                    f = (-f5) / i2;
                    f2 = info.xmax;
                    f3 = f6 / i;
                    f4 = info.ymin;
                } else {
                    f = f5 / i2;
                    f2 = info.xmin;
                    f3 = (-f6) / i;
                    f4 = info.ymax;
                }
                return new float[]{0.0f, f, f2, f3, 0.0f, f4};
            }
            float f7 = i;
            float f8 = f5 / f7;
            float f9 = info.xmin;
            float f10 = i2;
            float f11 = f6 / f10;
            float f12 = info.ymin;
            if (i3 == 2) {
                f8 = (-f5) / f7;
                f9 = info.xmax;
                f11 = (-f6) / f10;
                f12 = info.ymax;
            }
            return new float[]{f8, 0.0f, f9, 0.0f, f11, f12};
        }
        return new float[]{1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f};
    }
}
