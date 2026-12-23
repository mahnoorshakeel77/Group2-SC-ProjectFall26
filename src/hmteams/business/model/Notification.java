package hmteams.business.model;

import java.time.LocalDateTime;

// One row of the notification table.
public class Notification {
    private final String userID, message;
    private final LocalDateTime createdAt;
    public Notification(String userID, String message) {
        this.userID = userID; this.message = message; this.createdAt = LocalDateTime.now();
    }
    public String getUserID() { return userID; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
