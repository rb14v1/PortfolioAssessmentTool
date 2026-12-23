package com.version1.pat.notifications;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ADFNotificationDto {
    private NotificationType notificationType;
    private String message;
}
