/*
 * Copyright (C) 2017 The Android Open Source Project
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

package com.android.settings.fuelgauge;

import android.annotation.SuppressLint;
import android.annotation.Nullable;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.BatteryManager;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.ProgressBar;

import androidx.annotation.VisibleForTesting;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.ColorUtils;

import com.android.settings.R;
import com.android.settings.Utils;
import com.android.settingslib.graph.ThemedBatteryDrawable;

public class BatteryMeterView extends CardView {

    @VisibleForTesting
    BatteryMeterDrawable mDrawable;
    @VisibleForTesting
    ColorFilter mErrorColorFilter;
    @VisibleForTesting
    ColorFilter mAccentColorFilter;
    @VisibleForTesting
    ColorFilter mForegroundColorFilter;

    private ProgressBar progressBar;
    private TextView progress_Text;
    private IntentFilter ifilter;
    private Intent batteryStatus;
    private int status;
   private String extra_status = "";

    private int mLevel;

    public BatteryMeterView(Context context) {
        this(context, null, 0);
    }

    public BatteryMeterView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BatteryMeterView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    @SuppressLint("DefaultLocale")
    private void init(Context context) {
        ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        batteryStatus = context.registerReceiver(null, ifilter);
        status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        final int padding = (int) dpToPx(24);
        progress_Text = new TextView(context);
        progress_Text.setTextSize(64);
        progress_Text.setTextColor(
                Utils.getColorAttrDefaultColor(context, android.R.attr.textColorPrimary));
        progressBar = new ProgressBar(context, null,
                android.R.attr.progressBarStyleHorizontal);
        progressBar.setProgressDrawable(context.getDrawable(R.drawable.battery_level_bar));
        progress_Text.setPadding(padding, padding / 2, padding, 0);
        // The level bar fills the whole card and the percentage is drawn on top of it.
        final FrameLayout layout = new FrameLayout(context);
        final int height = (int) dpToPx(168);
        layout.addView(progressBar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, height));
        layout.addView(progress_Text);
        addView(layout);
        setRadius(context.getResources().getDimension(R.dimen.homepage_card_corner_radius));
        setCardBackgroundColor(context.getColor(R.color.homepage_card_background));
        setCardElevation(0);
        final int frameColor = context.getColor(R.color.meter_background_color);
        mAccentColorFilter = new PorterDuffColorFilter(
                Utils.getColorAttrDefaultColor(context, android.R.attr.colorAccent),
                PorterDuff.Mode.SRC);
        mErrorColorFilter = new PorterDuffColorFilter(
                context.getColor(R.color.battery_icon_color_error), PorterDuff.Mode.SRC_IN);
        mForegroundColorFilter = new PorterDuffColorFilter(
                Utils.getColorAttrDefaultColor(context, android.R.attr.colorForeground),
                PorterDuff.Mode.SRC);
        mDrawable = new BatteryMeterDrawable(context, frameColor);
        mDrawable.setColorFilter(mAccentColorFilter);
    }

    public void setPowerSave(boolean powerSave) {
        extra_status = powerSave ? BatteryManager.EXTRA_BATTERY_LOW : "";
        reload();
    }

    public boolean getPowerSave() {
        return extra_status.equals(BatteryManager.EXTRA_BATTERY_LOW);
    }

    public void setText(CharSequence prog) {
        progress_Text.setText(prog);
    }

    public void setBatteryLevel(int progress) {
        mLevel = progress;
        reload();
    }

    public int getBatteryLevel() {
        return mLevel;
    }

    protected void reload() {
        progressBar.setProgress(mLevel);
        final int critical = getResources().getInteger(
                com.android.internal.R.integer.config_criticalBatteryWarningLevel);
        final int color = mLevel <= critical && !getCharging()
                ? getContext().getColor(R.color.battery_icon_color_error)
                : Utils.getColorAttrDefaultColor(getContext(), android.R.attr.colorAccent);
        progressBar.setProgressTintList(
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 0x80)));
    }

    public void setCharging(boolean status) {
        if (status) {
            this.status = BatteryManager.BATTERY_STATUS_CHARGING;
        } else {
            this.status = BatteryManager.BATTERY_STATUS_DISCHARGING;
        }
    }

    public boolean getCharging() {
        return status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL;
    }

    private float dpToPx(int dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    public static class BatteryMeterDrawable extends ThemedBatteryDrawable {
        private final int mIntrinsicWidth;
        private final int mIntrinsicHeight;

        public BatteryMeterDrawable(Context context, int frameColor) {
            super(context, frameColor);

            mIntrinsicWidth = context.getResources()
                    .getDimensionPixelSize(R.dimen.battery_meter_width);
            mIntrinsicHeight = context.getResources()
                    .getDimensionPixelSize(R.dimen.battery_meter_height);
        }

        public BatteryMeterDrawable(Context context, int frameColor, int width, int height) {
            super(context, frameColor);

            mIntrinsicWidth = width;
            mIntrinsicHeight = height;
        }

        @Override
        public int getIntrinsicWidth() {
            return mIntrinsicWidth;
        }

        @Override
        public int getIntrinsicHeight() {
            return mIntrinsicHeight;
        }
    }
}
