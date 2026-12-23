package com.version1.pat.notifications;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@ToString
public abstract class Notification {
    private String userId;
    private Long customerId;
    private NotificationType notificationType;
    private String message;
}
