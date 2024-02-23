import java.util.Date;

public class Request {
    private Date time;
    private int floor;
    private boolean floorButton; // false to go down, true to go up
    private int carButton; // destination floor

    public Request(Date time, int floor, boolean floorButton, int carButton){
        this.time = time;
        this.floor = floor;
        this.floorButton = floorButton;
        this.carButton = carButton;
    }
    public Date getTime() {
        return time;
    }
    public int getFloor() { return floor; }

    public boolean isFloorButton() { return floorButton; }

    public int getCarButton() { return carButton; }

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
}
