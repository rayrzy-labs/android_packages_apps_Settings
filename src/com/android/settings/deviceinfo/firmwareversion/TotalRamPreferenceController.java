/*
 * Copyright (C) 2019 The Android Open Source Project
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

package com.android.settings.deviceinfo.firmwareversion;

import android.app.ActivityManager;
import android.content.Context;
import android.text.format.Formatter;

import com.android.settings.core.BasePreferenceController;

public class TotalRamPreferenceController extends BasePreferenceController {

    private static final int[] RETAIL_SIZES_GB = {1, 2, 3, 4, 6, 8, 12, 16, 18, 24, 32};

    public TotalRamPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public CharSequence getSummary() {
        final ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        mContext.getSystemService(ActivityManager.class).getMemoryInfo(info);
        // The kernel reports less than the installed RAM, so pick the next retail size.
        final long gib = 1L << 30;
        for (int size : RETAIL_SIZES_GB) {
            if (info.totalMem <= size * gib) {
                return size + " GB";
            }
        }
        return Formatter.formatShortFileSize(mContext, info.totalMem);
    }
}
