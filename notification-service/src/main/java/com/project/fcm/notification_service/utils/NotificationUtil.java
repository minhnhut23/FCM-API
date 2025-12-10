package com.project.fcm.notification_service.utils;

public class NotificationUtil {
    public static boolean isValidRedirectUrl(String url) {
        return url != null && url.startsWith("http://localhost:666/");
    }
}
