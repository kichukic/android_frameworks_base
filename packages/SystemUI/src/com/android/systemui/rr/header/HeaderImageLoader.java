/*
 * Copyright (C) 2026 The Resurrected Remix Project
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


package com.android.systemui.rr.header;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.ImageDecoder;
import android.graphics.drawable.Drawable;
import android.util.DisplayMetrics;
import android.util.Size;

import java.io.IOException;

/** Decodes header images no larger than the header can show them. */
final class HeaderImageLoader {
    /** Tallest header Remixer offers. */
    private static final int MAX_HEIGHT_DP = 200;

    private HeaderImageLoader() {}

    static Drawable load(Context context, Resources res, int id) {
        try {
            return ImageDecoder.decodeDrawable(ImageDecoder.createSource(res, id),
                    (decoder, info, source) -> configure(context, decoder, info));
        } catch (IOException | Resources.NotFoundException e) {
            // Not an image file: a vector, a color or a layer list
            return res.getDrawable(id, null);
        }
    }

    static void configure(Context context, ImageDecoder decoder, ImageDecoder.ImageInfo info) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        Size target = targetSize(info.getSize(),
                Math.min(metrics.widthPixels, metrics.heightPixels),
                Math.round(MAX_HEIGHT_DP * metrics.density));
        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
        decoder.setTargetSize(target.getWidth(), target.getHeight());
    }

    /** The smallest size that still covers width x height; images are never enlarged. */
    static Size targetSize(Size image, int width, int height) {
        float scale = Math.max(width / (float) image.getWidth(),
                height / (float) image.getHeight());
        if (scale >= 1f) {
            return image;
        }
        return new Size((int) Math.ceil(image.getWidth() * scale),
                (int) Math.ceil(image.getHeight() * scale));
    }
}
