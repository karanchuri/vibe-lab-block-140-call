package com.jipl.callblocker;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import org.json.JSONArray;
import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StorageHelper {
    private static final String PREFS_NAME = "CallBlockerPrefs";
    private static final String KEY_REGEX_LIST = "regex_list";
    private static final String KEY_BLOCKED_LOGS = "blocked_logs";
    private static final String KEY_THEME_MODE = "theme_mode";
    public static final String DEFAULT_140_REGEX = "^(\\+91|91|0)?140\\d*$";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static int getThemeMode(Context context) {
        return getPrefs(context).getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public static void setThemeMode(Context context, int mode) {
        getPrefs(context).edit().putInt(KEY_THEME_MODE, mode).apply();
    }

    public static List<String> getRegexList(Context context) {
        SharedPreferences prefs = getPrefs(context);
        List<String> list = new ArrayList<>();
        if (!prefs.contains(KEY_REGEX_LIST)) {
            list.add(DEFAULT_140_REGEX);
            saveRegexList(context, list);
            return list;
        }
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY_REGEX_LIST, "[]"));
            for (int i = 0; i < array.length(); i++) {
                list.add(array.getString(i));
            }
        } catch (JSONException ignored) {}
        return list;
    }

    public static void saveRegexList(Context context, List<String> list) {
        JSONArray array = new JSONArray(list);
        getPrefs(context).edit().putString(KEY_REGEX_LIST, array.toString()).apply();
    }

    public static void addRegex(Context context, String regex) {
        List<String> list = getRegexList(context);
        if (!list.contains(regex)) {
            list.add(0, regex);
            saveRegexList(context, list);
        }
    }

    public static void removeRegex(Context context, int index) {
        List<String> list = getRegexList(context);
        if (index >= 0 && index < list.size()) {
            list.remove(index);
            saveRegexList(context, list);
        }
    }

    public static boolean hasDefault140Regex(Context context) {
        return getRegexList(context).contains(DEFAULT_140_REGEX);
    }

    public static void restoreDefault140Regex(Context context) {
        addRegex(context, DEFAULT_140_REGEX);
    }

    public static List<String> getBlockedLogs(Context context) {
        List<String> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(getPrefs(context).getString(KEY_BLOCKED_LOGS, "[]"));
            for (int i = 0; i < array.length(); i++) {
                list.add(array.getString(i));
            }
        } catch (JSONException ignored) {}
        return list;
    }

    public static void addBlockedLog(Context context, String number) {
        List<String> logs = getBlockedLogs(context);
        String time = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(new Date());
        logs.add(0, number + "|" + time);
        JSONArray array = new JSONArray(logs);
        getPrefs(context).edit().putString(KEY_BLOCKED_LOGS, array.toString()).apply();
    }

    public static void clearBlockedLogs(Context context) {
        getPrefs(context).edit().putString(KEY_BLOCKED_LOGS, "[]").apply();
    }
}