import java.io.Serializable;
import java.time.LocalTime;

/**
 * Represents a notification in the elevator system, encapsulating these details: the time
 * of the notification, the elevator ID, its state, direction, and current floor.
 */
public class Notification implements Serializable {
    private LocalTime time;
    private int elevatorId;
    private String state;
    private String direction;
    int currFloor;

    /**
     * Constructs a new Notification with specified details.
     * @param time The time of the notification.
     * @param elevatorId The ID of the elevator.
     * @param state The state of the elevator.
     * @param direction The direction of the elevator's movement.
     * @param currFloor The current floor of the elevator.
     */
    public Notification(LocalTime time, int elevatorId, String state, String direction, int currFloor){
        this.time = time;
        this.elevatorId = elevatorId;
        this.state = state;
        this.direction = direction;
        this.currFloor = currFloor;
    }

    // Getters for the notification attributes.
    public LocalTime getTime(){
        return time;
    }
    public int getElevatorId(){
        return elevatorId;
    }
    public String getState(){
        return state;
    }
    public String getDirection(){
        return direction;
    }
    public int getCurrFloor(){
        return currFloor;
    }
    /**
     * Returns a string representation of the notification.
     * @return A formatted string with the notification's details.
     */
    @Override
    public String toString()
    {
        return String.format("Time: %s, elevatorId: %d, state: %s, direction: %s, currFloor: %d", time.toString(), elevatorId, state, direction, currFloor);
    }
    public static Notification fromString(String str) {
        // Split the string into parts based on the commas
        String[] parts = str.split(", ");

        // Extract values from the parts
        LocalTime time = LocalTime.parse(parts[0].split(": ")[1]);
        int elevatorId = Integer.parseInt(parts[1].split(": ")[1]);
        String state = parts[2].split(": ")[1];
        String direction = parts[3].split(": ")[1];
        int currFloor = Integer.parseInt(parts[4].split(": ")[1]);

        // Create and return a new Notification object
        return new Notification(time, elevatorId, state, direction, currFloor);
    }
}
