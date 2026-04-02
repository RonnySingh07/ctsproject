package com.financegov.dto;

import com.financegov.enums.NotificationCategory;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NotificationRequestDto {

	/**
	 * Receiver of the notification Example: Financial Officer, Program Manager
	 */
	private Long userId;

	/**
	 * Citizen or Business who triggered the event
	 */
	private Long entityId;

	/**
	 * Message to be shown in UI and sent via email
	 */
	private String message;

	/**
	 * Business context (SUBSIDY, TAX, COMPLIANCE, etc.)
	 */
	private NotificationCategory category;

}