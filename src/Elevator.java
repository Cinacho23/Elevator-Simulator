import java.rmi.RemoteException;
import java.time.LocalTime;

public class Elevator implements Runnable{
    public enum ElevatorState{
        IDLE,
        DOORS_OPEN,
        MOVE_UP,
        MOVE_DOWN
    }
    private final SharedDataInterface<Notification> readBuffer, writeBuffer;

    private ElevatorState currentState;
    private int currentFloor;
    private boolean running;
    private int elevatorId;
    private String direction;

    public Elevator(SharedDataInterface<Notification> read, SharedDataInterface<Notification> write, int elevatorId){
        this.readBuffer = read;
        this.writeBuffer = write;

        this.elevatorId = elevatorId;
        this.currentFloor = 1;
        this.currentState = ElevatorState.IDLE;
    }
    @Override
    public void run() {
        try {
            if(!readBuffer.isEmpty()){
                // Receives initial notification
                Notification notification = readBuffer.get();
                // Sends current state
                writeBuffer.put(new Notification(LocalTime.now(), notification.getNotificationId(), this.elevatorId, this.currentState, this.currentFloor));
            }
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }
}
