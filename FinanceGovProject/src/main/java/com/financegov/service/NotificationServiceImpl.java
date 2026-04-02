package com.financegov.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.financegov.dto.NotificationRequestDto;
import com.financegov.enums.NotificationStatus;
import com.financegov.model.Notification;
import com.financegov.repository.NotificationRepository;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

	private final NotificationRepository notificationRepository;
	private final EmailService emailService;

	public NotificationServiceImpl(NotificationRepository notificationRepository, EmailService emailService) {
		this.notificationRepository = notificationRepository;
		this.emailService = emailService;
	}


	@Override
	public void sendNotification(NotificationRequestDto requestDto, String email) {

		// Create notification entity
		Notification notification = new Notification();
		notification.setUserId(requestDto.getUserId());
		notification.setEntityId(requestDto.getEntityId());
		notification.setMessage(requestDto.getMessage());
		notification.setCategory(requestDto.getCategory());
		notification.setStatus(NotificationStatus.NEW);

		// Save notification
		notificationRepository.save(notification);

		// Send email
		emailService.sendEmail(email, "FinanceGov Notification", requestDto.getMessage());

		// Update status
		notification.setStatus(NotificationStatus.SENT);
		notificationRepository.save(notification);
	}
}