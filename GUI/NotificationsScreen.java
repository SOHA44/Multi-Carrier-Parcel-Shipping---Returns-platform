
package GUI;

import Notifications.Notification;
import Notifications.NotificationDAO;
import Users.Session;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.List;

public class NotificationsScreen {

    private final String NAVY = "#172554";
    private final String BLUE = "#2563EB";
    private final String BACKGROUND = "#F4F7FC";

    private final ObservableList<NotificationItem> notifications =
            FXCollections.observableArrayList();

    private final NotificationDAO notificationDAO = new NotificationDAO();

    private final VBox notificationList = new VBox(12);
    private final Label unreadCount = new Label();

    private String currentFilter = "All";
    private int currentUserId = -1;

    public void show(Stage stage) {

        // Get current logged-in user
        if (Session.get() != null) {
            currentUserId = Session.get().getId();
            loadNotificationsFromDatabase();
        } else {
            notifications.clear();
        }

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BACKGROUND + ";");

        root.setLeft(createSidebar(stage));

        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 35, 40));

        // Header
        Label title = new Label("Notifications Center");
        title.setFont(Font.font("Arial", 27));
        title.setStyle(
                "-fx-font-weight: bold; -fx-text-fill: " + NAVY + ";"
        );

        Label subtitle = new Label(
                "Stay informed about your shipment activities and updates."
        );
        subtitle.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");

        VBox header = new VBox(7, title, subtitle);

        // Summary card
        HBox summary = createSummaryCard();

        // Filters
        HBox filters = createFilters();

        // Notification section header
        HBox listHeader = new HBox(10);
        listHeader.setAlignment(Pos.CENTER_LEFT);

        Label recentTitle = new Label("Recent Notifications");
        recentTitle.setFont(Font.font("Arial", 18));
        recentTitle.setStyle(
                "-fx-font-weight: bold; -fx-text-fill: " + NAVY + ";"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button markAll = new Button("Mark all as read");
        markAll.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + BLUE + ";" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );

        markAll.setOnAction(e -> markAllNotificationsAsRead());

        listHeader.getChildren().addAll(recentTitle, spacer, markAll);

        content.getChildren().addAll(
                header,
                summary,
                filters,
                listHeader,
                notificationList
        );

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle(
                "-fx-background: " + BACKGROUND +
                        "; -fx-background-color: transparent;"
        );

        root.setCenter(scroll);

        stage.setTitle("Notifications | Multi-Carrier Platform");
        stage.setScene(new Scene(root, 1100, 720));
        stage.show();

        refreshNotifications();
    }

    // Load notifications from SQLite
    private void loadNotificationsFromDatabase() {

        notifications.clear();

        try {

            List<Notification> databaseNotifications =
                    notificationDAO.getNotificationsForUser(currentUserId);

            for (Notification notification : databaseNotifications) {

                notifications.add(
                        new NotificationItem(
                                notification.getId(),
                                getNotificationIcon(notification.getType()),
                                notification.getTitle(),
                                notification.getMessage(),
                                notification.getCreatedAt(),
                                notification.isRead()
                        )
                );
            }

        } catch (RuntimeException e) {
            e.printStackTrace();
            showError("Could not load notifications from the database.");
        }
    }

    // Get an icon according to notification type
    private String getNotificationIcon(String type) {

        if (type == null) {
            return "🔔";
        }

        switch (type.toUpperCase()) {

            case "SHIPMENT_CREATED":
                return "📦";

            case "SHIPMENT_PICKED_UP":
                return "🚚";

            case "SHIPMENT_IN_TRANSIT":
                return "📍";

            case "OUT_FOR_DELIVERY":
                return "🚛";

            case "SHIPMENT_DELIVERED":
                return "🏠";

            default:
                return "🔔";
        }
    }

    // Mark all notifications as read in the database
    private void markAllNotificationsAsRead() {

        if (currentUserId == -1) {
            return;
        }

        try {

            notificationDAO.markAllAsRead(currentUserId);

            notifications.forEach(n -> n.setRead(true));

            refreshNotifications();

        } catch (RuntimeException e) {
            e.printStackTrace();
            showError("Could not update notifications.");
        }
    }

    private VBox createSidebar(Stage stage) {

        VBox sidebar = new VBox(25);
        sidebar.setPadding(new Insets(30, 20, 25, 20));
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color: " + NAVY + ";");

        Label logo = new Label("SHIPTRACK");
        logo.setFont(Font.font("Arial", 23));
        logo.setStyle(
                "-fx-text-fill: white; -fx-font-weight: bold;"
        );

        Label menuTitle = new Label("MAIN MENU");
        menuTitle.setStyle(
                "-fx-text-fill: #94A3B8; -fx-font-size: 11px;"
        );

        Button tracking = createMenuButton("Tracking");
        Button notifications = createMenuButton("Notifications");

        notifications.setStyle(
                "-fx-background-color: #2563EB;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-font-weight: bold;"
        );

        tracking.setOnAction(e -> new TrackingScreen().show(stage));
        notifications.setOnAction(e -> new NotificationsScreen().show(stage));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = createMenuButton("Logout");

        logout.setOnAction(e -> {
            Session.clear();

            try {
                new Login().start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        sidebar.getChildren().addAll(
                logo,
                menuTitle,
                tracking,
                notifications,
                spacer,
                logout
        );

        return sidebar;
    }

    private Button createMenuButton(String text) {

        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(12, 15, 12, 15));

        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #CBD5E1;" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }

    private HBox createSummaryCard() {

        HBox card = new HBox(20);
        card.setPadding(new Insets(22));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 14;"
        );

        VBox info = new VBox(7);

        Label label = new Label("Unread Notifications");
        label.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        unreadCount.setFont(Font.font("Arial", 27));
        unreadCount.setStyle(
                "-fx-font-weight: bold; -fx-text-fill: " + NAVY + ";"
        );

        info.getChildren().addAll(label, unreadCount);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label icon = new Label("🔔");
        icon.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-background-color: #DBEAFE;" +
                        "-fx-background-radius: 14;" +
                        "-fx-padding: 15;"
        );

        card.getChildren().addAll(info, spacer, icon);

        return card;
    }

    private HBox createFilters() {

        HBox filters = new HBox(10);
        filters.setAlignment(Pos.CENTER_LEFT);

        for (String filter : new String[]{"All", "Unread", "Read"}) {

            Button button = new Button(filter);

            button.setOnAction(e -> {
                currentFilter = filter;
                refreshNotifications();
            });

            styleFilterButton(button, filter.equals(currentFilter));

            filters.getChildren().add(button);
        }

        return filters;
    }

    private void styleFilterButton(Button button, boolean selected) {

        button.setPadding(new Insets(9, 20, 9, 20));

        button.setStyle(
                "-fx-background-color: " +
                        (selected ? BLUE : "white") + ";" +
                        "-fx-text-fill: " +
                        (selected ? "white" : "#64748B") + ";" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );
    }

    private void refreshNotifications() {

        notificationList.getChildren().clear();

        long unread = notifications.stream()
                .filter(n -> !n.isRead())
                .count();

        unreadCount.setText(String.valueOf(unread));

        for (NotificationItem item : notifications) {

            if (currentFilter.equals("Unread") && item.isRead()) {
                continue;
            }

            if (currentFilter.equals("Read") && !item.isRead()) {
                continue;
            }

            notificationList.getChildren().add(
                    createNotificationCard(item)
            );
        }

        if (notificationList.getChildren().isEmpty()) {

            Label empty = new Label("No notifications found.");
            empty.setStyle(
                    "-fx-text-fill: #94A3B8;" +
                            "-fx-font-size: 14px;"
            );

            notificationList.getChildren().add(empty);
        }
    }

    private HBox createNotificationCard(NotificationItem item) {

        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(20));

        card.setStyle(
                "-fx-background-color: " +
                        (item.isRead() ? "white" : "#EFF6FF") + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " +
                        (item.isRead() ? "#E2E8F0" : "#BFDBFE") + ";" +
                        "-fx-border-radius: 12;"
        );

        Label icon = new Label(item.icon);
        icon.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-background-color: #DBEAFE;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 12;"
        );

        VBox info = new VBox(7);

        Label title = new Label(item.title);
        title.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + NAVY + ";"
        );

        Label message = new Label(item.message);
        message.setWrapText(true);
        message.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: #64748B;"
        );

        Label date = new Label(item.date);
        date.setStyle(
                "-fx-font-size: 11px; -fx-text-fill: #94A3B8;"
        );

        info.getChildren().addAll(title, message, date);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox actions = new VBox(8);
        actions.setAlignment(Pos.CENTER);

        if (!item.isRead()) {

            Label unread = new Label("NEW");
            unread.setStyle(
                    "-fx-background-color: #DBEAFE;" +
                            "-fx-text-fill: #1D4ED8;" +
                            "-fx-padding: 5 9;" +
                            "-fx-background-radius: 10;" +
                            "-fx-font-size: 10px;" +
                            "-fx-font-weight: bold;"
            );

            actions.getChildren().add(unread);
        }

        Button markRead = new Button(
                item.isRead() ? "Read" : "Mark as read"
        );

        markRead.setDisable(item.isRead());

        markRead.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + BLUE + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-cursor: hand;"
        );

        markRead.setOnAction(e -> markNotificationAsRead(item));

        actions.getChildren().add(markRead);

        card.getChildren().addAll(icon, info, spacer, actions);

        return card;
    }

    // Mark one notification as read in the database
    private void markNotificationAsRead(NotificationItem item) {

        if (currentUserId == -1) {
            return;
        }

        try {

            notificationDAO.markAsRead(item.id, currentUserId);

            item.setRead(true);

            refreshNotifications();

        } catch (RuntimeException e) {
            e.printStackTrace();
            showError("Could not update this notification.");
        }
    }

    // Display an error message
    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Database Error");
        alert.setHeaderText("Notifications Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Notification item used by the GUI
    private static class NotificationItem {

        private final int id;
        private final String icon;
        private final String title;
        private final String message;
        private final String date;
        private boolean read;

        public NotificationItem(
                int id,
                String icon,
                String title,
                String message,
                String date,
                boolean read) {

            this.id = id;
            this.icon = icon;
            this.title = title;
            this.message = message;
            this.date = date;
            this.read = read;
        }

        public boolean isRead() {
            return read;
        }

        public void setRead(boolean read) {
            this.read = read;
        }
    }
}
