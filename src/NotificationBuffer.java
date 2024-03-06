package src;

import java.util.ArrayList;

/**
 * A buffer for storing and synchronizing access to notifications in the elevator system.
 */
public class NotificationBuffer {
    private final ArrayList<Notification> notifications;

    /**
     * Constructs a new NotificationBuffer instance, initializing the list of notifications.
     */
    public NotificationBuffer(){
        notifications = new ArrayList<>();
    }
    /**
     * Retrieves and removes the first notification in the buffer. If the buffer is empty,
     * the thread is put into waiting state until a notification is available.
     * @return The first notification in the buffer.
     */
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
    /**
     * Adds a new notification to the buffer and notifies any waiting threads that a new
     * notification is available.
     * @param notification The notification to add to the buffer.
     */
    public synchronized void put(Notification notification) {
        notifications.add(notification);
        notifyAll();
    }
}
