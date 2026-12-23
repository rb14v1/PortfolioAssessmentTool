package com.version1.pat.notifications;

import java.util.Map;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;

import com.google.common.eventbus.EventBus;
import com.version1.pat.util.AuthUtilsTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

public class NotificationsServiceTest {

    private NotificationsService notificationsService;

    @Mock
    private EventBus eventBus;

    @Mock
    private Map<String, Object> listeners;

    @BeforeEach
    public void setup() {
        notificationsService = new NotificationsService();
        notificationsService.eventBus = eventBus;
        notificationsService.listeners = listeners;
    }

    @Test
    private void test_registerWithNoExistingListener() {
        Object listener = new Object();

        doNothing().when(eventBus).register(listener);
        when(listeners.get("1")).thenReturn(null);
        notificationsService.register("1", listener);
        doNothing().when(listeners).put("1", listener);
    }

    @Test
    private void test_registerWithExistingListener() {
        Object previousListener = new Object();
        Object listener = new Object();

        when(listeners.get("1")).thenReturn(previousListener);
        doNothing().when(listeners).remove("1");
        doNothing().when(eventBus).register(listener);
        doNothing().when(listeners).put("1", listener);
        notificationsService.register("1", listener);
    }

    @Test
    private void test_notifyDownloadBegun() {
        AuthUtilsTest.setupMock();
        doNothing().when(eventBus).post(eq(DownloadNotification.class));
        notificationsService.notifyDownloadBegun(1l);
    }

    @Test
    private void test_downloadUpdate() {
        AuthUtilsTest.setupMock();
        doNothing().when(eventBus).post(eq(DownloadNotification.class));
        notificationsService.downloadUpdate(1l, DownloadStep.STEP_1_WORKBOOK_LOADED);
    }

    @Test
    private void test_downloadComplete() {
        AuthUtilsTest.setupMock();
        doNothing().when(eventBus).post(eq(DownloadNotification.class));
        notificationsService.downloadComplete(1l);
    }

    @Test
    private void test_downloadFailed() {
        AuthUtilsTest.setupMock();
        doNothing().when(eventBus).post(eq(DownloadNotification.class));
        notificationsService.downloadFailed(1l, "Error");
    }

    @Test
    private void test_uploadNotification() {
        AuthUtilsTest.setupMock();
        doNothing().when(eventBus).post(eq(UploadNotification.class));
        notificationsService.uploadNotification(1l, 1l, "user", new ADFNotificationDto());
    }

}
