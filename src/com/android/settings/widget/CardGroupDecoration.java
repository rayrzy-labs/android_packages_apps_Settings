/*
 * Copyright (C) 2027 The Android Open Source Project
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

package com.android.settings.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.view.View;

import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceGroupAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.android.settings.R;

import java.util.function.ToIntFunction;

/** Draws rounded cards behind groups of preference rows. */
public class CardGroupDecoration extends RecyclerView.ItemDecoration {
    /** Group id for rows that are drawn without a card, such as headers. */
    public static final int NO_CARD = -1;

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mPath = new Path();
    private final float mRadius;
    private final int mMargin;
    private final ToIntFunction<Preference> mGrouper;

    public CardGroupDecoration(Context context, ToIntFunction<Preference> grouper) {
        mGrouper = grouper;
        mPaint.setColor(context.getColor(R.color.homepage_card_background));
        mRadius = context.getResources().getDimension(R.dimen.homepage_card_corner_radius);
        mMargin = context.getResources()
                .getDimensionPixelSize(R.dimen.homepage_card_margin);
    }

    /** Removes the empty icon column so text lines up with the card edge. */
    public static void removeIconSpace(PreferenceGroup group) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            final Preference preference = group.getPreference(i);
            preference.setIconSpaceReserved(false);
            if (preference instanceof PreferenceGroup) {
                removeIconSpace((PreferenceGroup) preference);
            }
        }
    }

    private int groupAt(RecyclerView list, int position) {
        final PreferenceGroupAdapter adapter = (PreferenceGroupAdapter) list.getAdapter();
        if (position < 0 || position >= adapter.getItemCount()) {
            return NO_CARD;
        }
        return mGrouper.applyAsInt(adapter.getItem(position));
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView list,
            RecyclerView.State state) {
        final int pos = list.getChildAdapterPosition(view);
        if (pos == RecyclerView.NO_POSITION || groupAt(list, pos) == NO_CARD) return;
        outRect.left = mMargin;
        outRect.right = mMargin;
        if (groupAt(list, pos) != groupAt(list, pos - 1)) outRect.top = mMargin;
        if (pos == list.getAdapter().getItemCount() - 1) outRect.bottom = mMargin;
    }

    @Override
    public void onDraw(Canvas canvas, RecyclerView list, RecyclerView.State state) {
        for (int i = 0; i < list.getChildCount(); i++) {
            final View child = list.getChildAt(i);
            final int pos = list.getChildAdapterPosition(child);
            if (pos == RecyclerView.NO_POSITION) continue;
            final int group = groupAt(list, pos);
            if (group == NO_CARD) continue;
            final float top = group != groupAt(list, pos - 1) ? mRadius : 0;
            final float bottom = group != groupAt(list, pos + 1) ? mRadius : 0;
            mPath.reset();
            mPath.addRoundRect(child.getLeft(), child.getTop(), child.getRight(),
                    child.getBottom(), new float[] {top, top, top, top,
                    bottom, bottom, bottom, bottom}, Path.Direction.CW);
            canvas.drawPath(mPath, mPaint);
        }
    }
}
