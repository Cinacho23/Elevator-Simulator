import java.util.Date;

public class Notification {
    private Date time;
    private int elevatorId;
    private String state;
    private String direction;
    int currFloor;

    public Notification(Date time, int elevatorId, String state, String direction, int currFloor){
        this.time = time;
        this.elevatorId = elevatorId;
        this.state = state;
        this.direction = direction;
        this.currFloor = currFloor;
    }

    public Date getTime(){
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
    public String toString()
    {
        return String.format("Date: %s, elevatorId: %s, state: %s, direction: %s, currFloor: %s", time, elevatorId, state, direction, currFloor);
    }
}
