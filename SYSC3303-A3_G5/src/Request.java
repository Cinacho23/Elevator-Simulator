import java.io.Serializable;

public class Request implements Serializable {
    private int time;
    private int sourceFloor;
    private Direction direction;
    private int destinationFloor;
    public enum Direction{
        UP,
        DOWN
    }
    public Request(int time, int sourceFloor, Direction direction, int destinationFloor){
        this.time = time;
        this.sourceFloor = sourceFloor;
        this.direction = direction;
        this.destinationFloor = destinationFloor;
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

    @Override
    public String toString() {
        return String.format("Time: %d, Source Floor: %d, Direction: %s, Destination Floor: %d", time, sourceFloor, direction, destinationFloor);
    }
}
