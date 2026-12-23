package com.version1.pat.notifications;

import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@ToString(callSuper = true)
public class DocumentUpdateNotification extends Notification {
    private Long documentId;
    private String message;
    private String status;
}
