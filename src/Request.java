import java.io.Serializable;

public class Request implements Serializable {
    private int time;
    private int sourceFloor;
    private Direction direction;
    private int destinationFloor;
    private int fault;
    public enum Direction{
        UP,
        DOWN
    }
    public Request(int time, int sourceFloor, Direction direction, int destinationFloor, int fault){
        this.time = time;
        this.sourceFloor = sourceFloor;
        this.direction = direction;
        this.destinationFloor = destinationFloor;
        this.fault = fault;
    }

    public int getTime() {
        return time;
    }

    public int getSourceFloor() {
        return sourceFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getDestinationFloor() {
        return destinationFloor;
    }

    public void clearFault()
    {
        fault = 0;
    }
    public int getFault(){
        return fault;
    }
    @Override
    public String toString() {
        return String.format("Time: %d, Source Floor: %d, Direction: %s, Destination Floor: %d", time, sourceFloor, direction, destinationFloor);
    }
}
