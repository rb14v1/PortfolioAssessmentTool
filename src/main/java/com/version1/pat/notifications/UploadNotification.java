package com.version1.pat.notifications;

import lombok.Data;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@ToString(callSuper = true)
public class UploadNotification extends Notification {
    private Long documentId;
}
