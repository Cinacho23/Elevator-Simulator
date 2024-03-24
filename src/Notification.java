import java.io.Serializable;
import java.time.LocalTime;

/**
 * Represents a notification in the elevator system, encapsulating these details: the time
 * of the notification, the elevator ID, its state, direction, and current floor.
 */
public class Notification implements Serializable {
    private int notificationId;
    private LocalTime time;
    private int elevatorId;
    private Elevator.ELEVATOR_STATE state;

    int floor;

    /**
     * Constructs a new Notification with specified details.
     * @param time The time of the notification.
     * @param notificationId The messageId to identify duplicates/
     * @param elevatorId The ID of the elevator.
     * @param state The state of the elevator.
     * @param floor The floor of the elevator.
     */
    public Notification(LocalTime time, int notificationId, int elevatorId, Elevator.ELEVATOR_STATE state, int floor){
        this.time = time;
        this.notificationId = notificationId;
        this.elevatorId = elevatorId;
        this.state = state;
        this.floor = floor;
    }

    // Getters for the notification attributes.
    public int getNotificationId() {
        return notificationId;
    }
    public LocalTime getTime(){
        return time;
    }
    public int getElevatorId(){
        return elevatorId;
    }
    public Elevator.ELEVATOR_STATE getState(){
        return state;

    }
    public int getFloor(){
        return floor;
    }

    /**
     * Returns a string representation of the notification.
     * @return A formatted string with the notification's details.
     */
    @Override
    public String toString()
    {
        return String.format("Time: %s, notificationId: %d, elevatorId: %d, state: %s, floor: %d", LocalTime.now(), notificationId, elevatorId, state, floor);
    }
}
