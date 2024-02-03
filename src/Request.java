import java.util.Date;

public class Request {
    private Date time;
    private int id;
    private boolean isFloor; // input as 1 for floor, 0 or anything else for elevator SUBJECT TO CHANGE
    private int button; // if we have a floor, 0 = down, 1 = up

    public Request(Date time, int id, boolean isFloor, int button){
        this.time = time;
        this.id = id;
        this.isFloor = isFloor;
        this.button = button;

    }
    public Date getTime() {
        return time;
    }
    public int getId() { return id; }

    public boolean isFloor() { return isFloor; }

    public int getButton() { return button; }
}
