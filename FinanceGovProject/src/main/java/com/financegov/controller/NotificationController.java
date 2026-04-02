package com.financegov.controller;

import com.financegov.dto.NotificationRequestDto;
import com.financegov.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Trigger notification + email
     *
     * @param requestDto Notification payload
     * @param email      Receiver email
     */
    @PostMapping
    public ResponseEntity<String> sendNotification(
            @RequestBody NotificationRequestDto requestDto,
            @RequestParam String email) {

        notificationService.sendNotification(requestDto, email);

        return ResponseEntity.ok("Notification sent successfully");
    }
}
