package Notifications;

public class Notification {

    private int id;
    private int userId;
    private String trackingNumber;
    private String title;
    private String message;
    private String type;
    private String createdAt;
    private boolean read;

    public Notification(int id, int userId, String trackingNumber, String title, String message, String type, String createdAt, boolean read) {

        this.id = id;
        this.userId = userId;
        this.trackingNumber = trackingNumber;
        this.title = title;
        this.message = message;
        this.type = type;
        this.createdAt = createdAt;
        this.read = read;
    }
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return read;
    }
    public void setRead(boolean read) {
        this.read = read;
    }
}