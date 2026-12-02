/*
 * Copyright (C) 2026 The Android Open Source Project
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

package com.android.settings.regionalpreferences;

import android.content.Context;
import android.icu.util.Calendar;
import android.icu.util.ULocale;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

/** Lets the user select the French Republican calendar for the system locales. */
public class CalendarPreferenceController extends BasePreferenceController implements
        Preference.OnPreferenceChangeListener {
    private static final String REPUBLICAN = "frrev";
    private static final ULocale REPUBLICAN_LOCALE = ULocale.forLanguageTag("und-u-ca-frrev");

    public CalendarPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    @Override
    public int getAvailabilityStatus() {
        return REPUBLICAN.equals(Calendar.getInstance(REPUBLICAN_LOCALE).getType())
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public void updateState(Preference preference) {
        ListPreference list = (ListPreference) preference;
        String current = RegionalPreferencesDataUtils.getDefaultUnicodeExtensionData(
                mContext, ExtensionTypes.CALENDAR);
        String useDefault = RegionalPreferencesDataUtils.DEFAULT_VALUE;
        String defaultLabel = mContext.getString(R.string.default_string_of_regional_preference);
        ULocale displayLocale = ULocale.forLocale(
                mContext.getResources().getConfiguration().getLocales().get(0));
        list.setEntries(new CharSequence[] {defaultLabel,
                REPUBLICAN_LOCALE.getDisplayKeywordValue("calendar", displayLocale)});
        list.setEntryValues(new CharSequence[] {useDefault, REPUBLICAN});
        list.setValue(current);
        list.setSummary(useDefault.equals(current) ? defaultLabel
                : ULocale.getDisplayKeywordValue("und@calendar=" + current, "calendar",
                        displayLocale));
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (!REPUBLICAN.equals(newValue)
                && !RegionalPreferencesDataUtils.DEFAULT_VALUE.equals(newValue)) {
            return false;
        }
        RegionalPreferencesDataUtils.savePreference(mContext, ExtensionTypes.CALENDAR,
                REPUBLICAN.equals(newValue) ? REPUBLICAN : null);
        updateState(preference);
        return true;
    }
}
