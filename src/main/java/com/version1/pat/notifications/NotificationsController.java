package com.version1.pat.notifications;

import com.google.common.eventbus.Subscribe;
import com.version1.pat.customer.user.authorization.ExcludeFromAuthorisationCheck;
import com.version1.pat.util.AuthUtils;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.validation.constraints.NotNull;
import java.util.Optional;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_user')")
@Slf4j
public class NotificationsController {

    private final long ONE_HOUR = 1000 * 60 * 60l;
    @Autowired
    private NotificationsService notificationsService;

    @Autowired
    private DocumentService documentService;

    @GetMapping
    @ExcludeFromAuthorisationCheck
    public SseEmitter notifications() {
        log.info("Setting up new notification emitter");
        SseEmitter emitter = new SseEmitter(ONE_HOUR);
        notificationsService.register(AuthUtils.getLoggedInUserEmail(), new Object() {
            @Subscribe
            public void onMessageReceived(Notification notification) {
                log.debug("Message received: " + notification +". Current Logged in user = " + AuthUtils.getLoggedInUserEmail());
                try {
                    if(notification.getUserId().equals(AuthUtils.getLoggedInUserEmail())) {
                        log.debug("Sending notification " + notification);
                        emitter.send(SseEmitter.event().data(notification).name(notification.getNotificationType().name()));
                    } else if (Optional.ofNullable(AuthUtils.getLoggedInUserEmail()).isEmpty()) {
                        log.debug("Sending notification for linked applications" + notification);
                        emitter.send(SseEmitter.event().data(notification).name(notification.getNotificationType().name()));
                    }
                } catch(Exception e) {
                    emitter.completeWithError(e);
                }
            }
        });

        return emitter;
    }

    @PostMapping("/customer/{customerId}/document/{documentId}")
    public ResponseEntity<Object> adfNotification(@PathVariable @NotNull Long documentId,
                                                  @RequestBody ADFNotificationDto adfNotificationDto) {
        try {
            log.info("Entered adfNotification for document " + documentId);
            Optional<Document> doc = documentService.findById(documentId);
            if (doc.isPresent()) {
                this.notificationsService.uploadNotification(doc.get().getCustomer().getId(), doc.get().getId(), doc.get().getAuditInfo().getCreatedBy(), adfNotificationDto);
                return new ResponseEntity<Object>("Created", HttpStatus.CREATED);
            } else {
                return new ResponseEntity<Object>("Unable to find document with id " + documentId, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("Exception occurred in adfNotification for document " + documentId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
