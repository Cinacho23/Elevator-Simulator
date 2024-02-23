import java.util.ArrayList;

public class NotificationBuffer {
    private final ArrayList<Notification> notifications;

    public NotificationBuffer(){
        notifications = new ArrayList<>();
    }
    public synchronized Notification get() {
        while (notifications.isEmpty()){
            try {
                wait();
            } catch (InterruptedException e) {}
        }
        Notification returnedNotification = notifications.remove(0);
        notifyAll();
        return returnedNotification;
    }
    public synchronized void put(Notification notification) {
        notifications.add(notification);
        notifyAll();
    }
}
