package src;

import java.time.LocalTime;

/**
 * Represents a notification in the elevator system, encapsulating these details: the time
 * of the notification, the elevator ID, its state, direction, and current floor.
 */
public class Notification {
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
    public String toString()
    {

        return String.format("Time: %s, elevatorId: %d, state: %s, direction: %s, currFloor: %d", time.toString(), elevatorId, state, direction, currFloor);
    }
}
