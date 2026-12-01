package com.nicolasribas.wsi.notification;

public interface NotificationService {

    void send(String to, String subject, String body);
}
