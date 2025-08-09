package com.impacta.dopilot.exception;

public class NotificationNotFoundException extends DopilotException {

    public NotificationNotFoundException() {
        super(ErrorCode.NOTIFICATION_NOT_FOUND);
    }

    public NotificationNotFoundException(String message) {
        super(ErrorCode.NOTIFICATION_NOT_FOUND, message);
    }

    public NotificationNotFoundException(Long notificationId) {
        super(ErrorCode.NOTIFICATION_NOT_FOUND,
              String.format("Notificação não encontrada com id: '%s'", notificationId));
    }
}
