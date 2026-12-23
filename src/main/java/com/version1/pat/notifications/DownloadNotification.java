package com.version1.pat.notifications;

import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@ToString(callSuper = true)
public class DownloadNotification extends Notification {
    private Integer step;
    private Integer totalSteps;
}
