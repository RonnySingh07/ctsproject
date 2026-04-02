package com.financegov.service;

import com.financegov.dto.NotificationRequestDto;

public interface NotificationService {

    /**
     * Creates notification and sends email
     *
     * @param requestDto Notification request payload
     * @param email      Receiver email (derived via UserID in caller module)
     */
    void sendNotification(NotificationRequestDto requestDto, String email);
}
