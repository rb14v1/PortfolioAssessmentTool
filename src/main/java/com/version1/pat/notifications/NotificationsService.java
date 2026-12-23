package com.version1.pat.notifications;

import com.google.common.eventbus.EventBus;
import com.version1.pat.util.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class NotificationsService {

    protected EventBus eventBus;
    protected Map<String, Object> listeners;

    public NotificationsService() {
        this.eventBus = new EventBus();
        this.listeners = new HashMap<>();
    }

    public void register(String listenerId, Object listener) {
        log.debug("Event bus registration started for listener " + listener);

        //remove any old listeners first
        if (listeners.containsKey(listenerId)) {
            this.eventBus.unregister(listeners.get(listenerId));
            this.listeners.remove(listenerId);
        }

        this.eventBus.register(listener);
        this.listeners.put(listenerId, listener);
        log.debug("Event bus successfully registered to the listener " + listener);
    }

    public void notifyDownloadBegun(Long customerId) {
        log.debug("File download operation begun notification for customer " + customerId);
        this.eventBus.post(DownloadNotification.builder()
                .userId(AuthUtils.getLoggedInUserEmail())
                .customerId(customerId)
                .notificationType(NotificationType.DOWNLOAD_BEGUN)
                .build());
    }

    public void downloadUpdate(Long customerId, DownloadStep step) {
        log.debug("File download operation update notification for customer " + customerId);
        this.eventBus.post(DownloadNotification.builder()
                .userId(AuthUtils.getLoggedInUserEmail())
                .customerId(customerId)
                .notificationType(NotificationType.DOWNLOAD_UPDATE)
                .message(step.getMessage())
                .step(step.getStep())
                .totalSteps(DownloadStep.values().length)
                .build());
    }

    public void downloadComplete(Long customerId) {
        log.debug("File download operation complete notification for customer " + customerId);
        this.eventBus.post(DownloadNotification.builder()
                .userId(AuthUtils.getLoggedInUserEmail())
                .customerId(customerId)
                .notificationType(NotificationType.DOWNLOAD_COMPLETE)
                .build());
    }

    public void downloadFailed(Long customerId, String errorMessage) {
        log.debug("File download operation failed notification for customer " + customerId);
        this.eventBus.post(DownloadNotification.builder()
                .userId(AuthUtils.getLoggedInUserEmail())
                .customerId(customerId)
                .notificationType(NotificationType.DOWNLOAD_FAILURE)
                .message(errorMessage)
                .build());
    }

    public void uploadNotification(Long customerId, Long documentId, String userId, ADFNotificationDto adfNotificationDto) {
        log.debug("File upload notification for customer " + customerId);
        this.eventBus.post(UploadNotification.builder()
                .userId(userId)
                .customerId(customerId)
                .documentId(documentId)
                .notificationType(adfNotificationDto.getNotificationType())
                .message(adfNotificationDto.getMessage())
                .build());
    }

    public void documentUpdateNotification(Long customerId, Long documentId, String userId, String status, String message) {
        log.info("Document update notification for customer " + customerId);
        this.eventBus.post(DocumentUpdateNotification.builder()
                .userId(userId)
                .customerId(customerId)
                .documentId(documentId)
                .status(status)
                .message(message)
                .notificationType(NotificationType.DOCUMENT_UPDATE)
                .build());
    }

}
