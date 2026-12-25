/*
 * Copyright (C) 2024-2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.server.display.color;

import android.content.Context;
import android.hardware.display.ColorDisplayManager;
import android.opengl.Matrix;
import android.provider.Settings;

import java.util.Arrays;

/**
 * Controls Display Reality Engine color enhancement modes (X-Reality, Triluminous, Vivid).
 */
final class DisplayEngineController extends TintController {

    static final String KEY_DISPLAY_ENGINE_MODE = "display_engine_mode";
    static final int MODE_OFF = 0;
    static final int MODE_X_REALITY = 1;
    static final int MODE_TRILUMINOUS = 2;
    static final int MODE_VIVID = 3;

    private static final int LEVEL_COLOR_MATRIX_DISPLAY_ENGINE =
            DisplayTransformManager.LEVEL_COLOR_MATRIX_SATURATION + 10;

    private final float[] mMatrix = new float[16];
    private int mMode = MODE_OFF;

    @Override
    public void setUp(Context context, boolean needsLinear) {
        updateMode(context);
    }

    @Override
    public float[] getMatrix() {
        return Arrays.copyOf(mMatrix, mMatrix.length);
    }

    @Override
    public void setMatrix(int mode) {
        mMode = mode;
        Matrix.setIdentityM(mMatrix, 0);
        if (mode == MODE_OFF) {
            setActivated(false);
            return;
        }
        setActivated(true);
        final float saturation;
        switch (mode) {
            case MODE_X_REALITY:
                saturation = 1.12f;
                break;
            case MODE_TRILUMINOUS:
                saturation = 1.22f;
                break;
            case MODE_VIVID:
                saturation = 1.32f;
                break;
            default:
                saturation = 1.0f;
                setActivated(false);
                break;
        }
        if (saturation != 1.0f) {
            float[] luminance = new float[] {0.213f, 0.715f, 0.072f};
            float invSat = 1.0f - saturation;
            float r = luminance[0] * invSat;
            float g = luminance[1] * invSat;
            float b = luminance[2] * invSat;
            mMatrix[0] = r + saturation; mMatrix[1] = r;              mMatrix[2] = r;
            mMatrix[4] = g;              mMatrix[5] = g + saturation; mMatrix[6] = g;
            mMatrix[8] = b;              mMatrix[9] = b;              mMatrix[10] = b + saturation;
        }
    }

    int updateMode(Context context) {
        int mode = Settings.Secure.getIntForUser(
                context.getContentResolver(),
                KEY_DISPLAY_ENGINE_MODE,
                MODE_OFF,
                context.getUserId());
        setMatrix(mode);
        return mode;
    }

    @Override
    public int getLevel() {
        return LEVEL_COLOR_MATRIX_DISPLAY_ENGINE;
    }

    @Override
    public boolean isAvailable(Context context) {
        return ColorDisplayManager.isColorTransformAccelerated(context);
    }
}
