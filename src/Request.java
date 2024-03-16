import java.io.Serializable;
import java.time.LocalTime;

/**
 * Represents a request made in the elevator system, encapsulating details about the time of the request,
 * the floor number, the direction, and the destination floor requested inside the elevator.
 */
public class Request implements Serializable {
    private LocalTime time;
    private int floor;
    private boolean floorButton; // false to go down, true to go up
    private int carButton; // destination floor

    /**
     * Constructs a new Request with specified time, floor, direction, and destination floor.
     * @param time The time the request was made.
     * @param floor The floor number from which the request was made.
     * @param floorButton The direction of the request (false for down, true for up).
     * @param carButton The destination floor requested inside the elevator car.
     */
    public Request(LocalTime time, int floor, boolean floorButton, int carButton){
        this.time = time;
        this.floor = floor;
        this.floorButton = floorButton;
        this.carButton = carButton;
    }
    // Getters for accessing the properties of the request.
    public LocalTime getTime() {
        return time;
    }
    public int getFloor() { return floor; }
    public boolean isFloorButton() { return floorButton; }
    public int getCarButton() { return carButton; }

    /**
     * Provides a string representation of the request, detailing its time, origin floor, direction, and destination floor.
     * @return A formatted string representing the request details.
     */
    @Override
    public String toString()
    {
        String direction;
        if(floorButton){
            direction = "Up";
        }
        else{
            direction = "Down";
        }
        return String.format("Date: %s, Floor: %s, Floor Button: %s, Car Button: %s", time, floor, direction, carButton);
    }
    public static Request fromString(String str) {
        // Split the string into parts based on the commas
        String[] parts = str.split(", ");

        // Extract values from the parts
        LocalTime time = LocalTime.parse(parts[0].split(": ")[1]);
        int floor = Integer.parseInt(parts[1].split(": ")[1]);
        boolean floorButton = parts[2].split(": ")[1].equals("Up");
        int carButton = Integer.parseInt(parts[3].split(": ")[1]);

        // Create and return a new Request object
        return new Request(time, floor, floorButton, carButton);
    }
}
