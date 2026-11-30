package com.example.clouddb;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Vibrator;

public class Transform {

    // Перевод строки в число
    public static int parseIntOrDefault(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // Проверка на пустоту
    public static boolean StringNoNull(String string) {
        return string != null && !string.trim().isEmpty();
    }

    // Вибрация
    public static void Vibrate(Context context) {
        long mills = 1000L;
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(mills);
        }
    }

    // Сохранение логина и пароля в настройки
    public static void SaveUser(SharedPreferences sp, String login, String password) {
        SharedPreferences.Editor editor = sp.edit();
        editor.putString(UserStaticInfo.LOGIN, login);
        editor.putString(UserStaticInfo.PASSWORD, password);
        editor.apply();
    }
}