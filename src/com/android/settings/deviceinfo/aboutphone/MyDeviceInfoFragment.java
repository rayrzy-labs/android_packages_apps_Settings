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

package com.android.settings.deviceinfo.aboutphone;

import androidx.preference.Preference;
import com.android.settings.deviceinfo.firmwareversion.FirmwareVersionDetailPreferenceController;
import com.android.settings.deviceinfo.firmwareversion.TotalStoragePreferenceController;
import com.android.settings.deviceinfo.firmwareversion.TotalRamPreferenceController;
import com.android.settingslib.DeviceInfoUtils;
import android.widget.TextView;
import android.os.SystemProperties;
import android.os.Build;
import com.android.settings.widget.CardGroupDecoration;
import android.app.settings.SettingsEnums;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.SearchIndexableResource;
import android.view.View;

import com.android.settings.R;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.deviceinfo.BluetoothAddressPreferenceController;
import com.android.settings.deviceinfo.BuildNumberPreferenceController;
import com.android.settings.deviceinfo.DeviceNamePreferenceController;
import com.android.settings.deviceinfo.FccEquipmentIdPreferenceController;
import com.android.settings.deviceinfo.IpAddressPreferenceController;
import com.android.settings.deviceinfo.UptimePreferenceController;
import com.android.settings.deviceinfo.WifiMacAddressPreferenceController;
import com.android.settings.deviceinfo.simstatus.SimStatusPreferenceController;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.core.AbstractPreferenceController;
import com.android.settingslib.core.lifecycle.Lifecycle;
import com.android.settingslib.search.SearchIndexable;
import com.android.settingslib.widget.LayoutPreference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SearchIndexable
public class MyDeviceInfoFragment extends DashboardFragment
        implements DeviceNamePreferenceController.DeviceNamePreferenceHost {

    private static final String LOG_TAG = "MyDeviceInfoFragment";

    private BuildNumberPreferenceController mBuildNumberPreferenceController;

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setDivider(null);
        CardGroupDecoration.removeIconSpace(getPreferenceScreen());
        getListView().addItemDecoration(new CardGroupDecoration(getContext(), preference -> {
            final String key = preference.getKey();
            if (key.startsWith("about_")) return CardGroupDecoration.NO_CARD;
            final int order = preference.getOrder();
            if (order < 4) return 0;  // name, platform, build number
            if (order < 14) return 1; // uptime, under the build details
            return 2;                 // emergency, SIM, hardware, addresses
        }));
    }

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DEVICEINFO;
    }

    @Override
    public int getHelpResource() {
        return R.string.help_uri_about;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        use(DeviceNamePreferenceController.class).setHost(this /* parent */);
        mBuildNumberPreferenceController = use(BuildNumberPreferenceController.class);
        mBuildNumberPreferenceController.setHost(this /* parent */);
    }

    @Override
    public void onStart() {
        super.onStart();
        bindAboutCards();
    }

    @Override
    protected String getLogTag() {
        return LOG_TAG;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.my_device_info;
    }

    @Override
    protected List<AbstractPreferenceController> createPreferenceControllers(Context context) {
        return buildPreferenceControllers(context, this /* fragment */, getSettingsLifecycle());
    }

    private static List<AbstractPreferenceController> buildPreferenceControllers(
            Context context, MyDeviceInfoFragment fragment, Lifecycle lifecycle) {
        final List<AbstractPreferenceController> controllers = new ArrayList<>();
        controllers.add(new SimStatusPreferenceController(context, fragment));
        controllers.add(new IpAddressPreferenceController(context, lifecycle));
        controllers.add(new WifiMacAddressPreferenceController(context, lifecycle));
        controllers.add(new BluetoothAddressPreferenceController(context, lifecycle));
        controllers.add(new FccEquipmentIdPreferenceController(context));
        controllers.add(new UptimePreferenceController(context, lifecycle));
        return controllers;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (mBuildNumberPreferenceController.onActivityResult(requestCode, resultCode, data)) {
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void bindAboutCards() {
        final Context context = getContext();
        final LayoutPreference header = getPreferenceScreen().findPreference("about_header");
        final LayoutPreference details = getPreferenceScreen().findPreference("about_details");
        setText(header, R.id.about_rom_version,
                "crDroid " + SystemProperties.get("ro.modversion"));
        setText(header, R.id.about_android, Build.VERSION.RELEASE);

        // Tapping the version three times quickly opens the Android easter egg.
        final FirmwareVersionDetailPreferenceController easterEgg =
                new FirmwareVersionDetailPreferenceController(context, "about_android");
        final Preference trigger = new Preference(context);
        trigger.setKey(easterEgg.getPreferenceKey());
        ((View) header.findViewById(R.id.about_android).getParent())
                .setOnClickListener(v -> easterEgg.handlePreferenceTreeClick(trigger));
        setText(details, R.id.about_patch, DeviceInfoUtils.getSecurityPatch());

        setText(details, R.id.about_build_date, SystemProperties.get("ro.build.date"));
        setText(details, R.id.about_kernel, DeviceInfoUtils.getFormattedKernelVersion(context));
        setText(details, R.id.about_baseband, SystemProperties.get("gsm.version.baseband",
                context.getString(R.string.device_info_default)));
        setText(header, R.id.about_ram,
                new TotalRamPreferenceController(context, "ram").getSummary());
        setText(header, R.id.about_storage,
                new TotalStoragePreferenceController(context, "storage").getSummary());
    }

    private static void setText(LayoutPreference preference, int id, CharSequence text) {
        ((TextView) preference.findViewById(id)).setText(text);
    }

    @Override
    public void showDeviceNameWarningDialog(String deviceName) {
        DeviceNameWarningDialog.show(this);
    }

    public void onSetDeviceNameConfirm(boolean confirm) {
        final DeviceNamePreferenceController controller = use(DeviceNamePreferenceController.class);
        controller.updateDeviceName(confirm);
    }

    /**
     * For Search.
     */
    public static final SearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider() {

                @Override
                public List<SearchIndexableResource> getXmlResourcesToIndex(
                        Context context, boolean enabled) {
                    final SearchIndexableResource sir = new SearchIndexableResource(context);
                    sir.xmlResId = R.xml.my_device_info;
                    return Arrays.asList(sir);
                }

                @Override
                public List<AbstractPreferenceController> createPreferenceControllers(
                        Context context) {
                    return buildPreferenceControllers(context, null /* fragment */,
                            null /* lifecycle */);
                }
            };
}
