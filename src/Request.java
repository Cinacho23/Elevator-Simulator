import java.util.Date;

public class Request {
    private Date time; // the time the
    private int currentFloor; // the floor the user is on
    private boolean up; // true if the user wants to go up, false if down
    private int requestedFloor; // the floor the user wants to go to, 0 if hasn't reached elevator car yet
    private int id;
    public Request(Date time, int id, int currentFloor, boolean up, int requestedFloor){
        this.time = time;
        this.currentFloor = currentFloor;
        this.up = up;
        this.requestedFloor = requestedFloor;
        this.id = id;
    }
    public Date getTime() {
        return time;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public boolean isUp() {
        return up;
    }

    public int getRequestedFloor() {
        return requestedFloor;
    }
    public int getId() { return id; }
}
