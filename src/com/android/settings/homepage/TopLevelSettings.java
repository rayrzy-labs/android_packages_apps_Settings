/*
 * Copyright (C) 2018 The Android Open Source Project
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

package com.android.settings.homepage;

import static com.android.settings.search.actionbar.SearchMenuController.NEED_SEARCH_ICON_IN_ACTION_BAR;
import static com.android.settingslib.search.SearchIndexable.MOBILE;

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Bundle;
import android.provider.SearchIndexableResource;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.preference.Preference;
import androidx.preference.PreferenceGroupAdapter;
import androidx.preference.PreferenceFragmentCompat;

import androidx.recyclerview.widget.RecyclerView;

import com.android.settings.R;
import com.android.settings.core.SubSettingLauncher;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settings.support.SupportPreferenceController;
import com.android.settingslib.core.instrumentation.Instrumentable;
import com.android.settingslib.search.SearchIndexable;

import java.util.Arrays;
import java.util.List;

@SearchIndexable(forTarget = MOBILE)
public class TopLevelSettings extends DashboardFragment implements
        PreferenceFragmentCompat.OnPreferenceStartFragmentCallback {

    private static final String TAG = "TopLevelSettings";

    public TopLevelSettings() {
        final Bundle args = new Bundle();
        // Disable the search icon because this page uses a full search view in actionbar.
        args.putBoolean(NEED_SEARCH_ICON_IN_ACTION_BAR, false);
        setArguments(args);
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.top_level_settings;
    }

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DASHBOARD_SUMMARY;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        use(SupportPreferenceController.class).setActivity(getActivity());
    }

    @Override
    public RecyclerView onCreateRecyclerView(LayoutInflater inflater, ViewGroup parent,
            Bundle savedInstanceState) {
        final RecyclerView list = super.onCreateRecyclerView(inflater, parent, savedInstanceState);
        list.addItemDecoration(new CardGroupDecoration(list.getContext()));
        return list;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setDivider(null);
    }

    /** Draws rounded cards behind groups of rows, based on preference order. */
    private static class CardGroupDecoration extends RecyclerView.ItemDecoration {
        private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path mPath = new Path();
        private final float mRadius;
        private final int mMargin;

        CardGroupDecoration(Context context) {
            mPaint.setColor(context.getColor(R.color.homepage_card_background));
            mRadius = context.getResources()
                    .getDimension(R.dimen.homepage_card_corner_radius);
            mMargin = context.getResources()
                    .getDimensionPixelSize(R.dimen.homepage_card_margin);
        }

        private static int groupAt(RecyclerView list, int position) {
            final PreferenceGroupAdapter adapter = (PreferenceGroupAdapter) list.getAdapter();
            if (position < 0 || position >= adapter.getItemCount()) {
                return -1;
            }
            final int order = adapter.getItem(position).getOrder();
            if (order <= -100) return 0; // connectivity and apps
            if (order <= -60) return 1;  // device
            if (order <= -20) return 2;  // privacy and accounts
            return 3;                    // everything else, including injected tiles
        }

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView list,
                RecyclerView.State state) {
            final int pos = list.getChildAdapterPosition(view);
            if (pos == RecyclerView.NO_POSITION) return;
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

    @Override
    public int getHelpResource() {
        // Disable the help icon because this page uses a full search view in actionbar.
        return 0;
    }

    @Override
    public Fragment getCallbackFragment() {
        return this;
    }

    @Override
    public boolean onPreferenceStartFragment(PreferenceFragmentCompat caller, Preference pref) {
        new SubSettingLauncher(getActivity())
                .setDestination(pref.getFragment())
                .setArguments(pref.getExtras())
                .setSourceMetricsCategory(caller instanceof Instrumentable
                        ? ((Instrumentable) caller).getMetricsCategory()
                        : Instrumentable.METRICS_CATEGORY_UNKNOWN)
                .setTitleRes(-1)
                .launch();
        return true;
    }

    @Override
    protected boolean shouldForceRoundedIcon() {
        return getContext().getResources()
                .getBoolean(R.bool.config_force_rounded_icon_TopLevelSettings);
    }

    public static final SearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider() {
                @Override
                public List<SearchIndexableResource> getXmlResourcesToIndex(
                        Context context, boolean enabled) {
                    final SearchIndexableResource sir = new SearchIndexableResource(context);
                    sir.xmlResId = R.xml.top_level_settings;
                    return Arrays.asList(sir);
                }

                @Override
                protected boolean isPageSearchEnabled(Context context) {
                    // Never searchable, all entries in this page are already indexed elsewhere.
                    return false;
                }
            };
}
