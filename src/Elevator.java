import java.util.Date;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class Elevator implements Runnable {
    private enum ElevatorState{
        IDLE,
        DOORS_OPEN,
        MOVING
    }
    private ElevatorState currentState;
    private static final long ELEVATOR_AVG_LOAD_CLOSE_TIME = 10900; // Base time in milliseconds (10.9 seconds)
    private static final long LOAD_VARIANCE = 353; // +/- 0.353
    private static final long TRAVEL_ONE_FLOOR_AVG_TIME = 8627; // Base time in milliseconds (8.627 seconds)
    private static final long TRAVEL_VARIANCE = 344; // +/- 0.344
    private long loadCloseTime; // the avg load/close time +/- the variance
    private long travelTime;
    private final RequestsBuffer readBuffer;
    private final RequestsBuffer writeBuffer;
    private final NotificationBuffer notifyRead;
    private final NotificationBuffer notifyWrite;
    private int currentFloor;
    private boolean running;
    private int elevatorId;
    private String direction;

    public Elevator(RequestsBuffer read, RequestsBuffer write, NotificationBuffer notifyRead, NotificationBuffer notifyWrite, int elevatorId) {
        this.readBuffer = read;
        this.writeBuffer = write;
        this.notifyRead = notifyRead;
        this.notifyWrite = notifyWrite;
        this.elevatorId = elevatorId;
        this.currentFloor = 1; // Assuming 1 is main floor
        this.currentState = ElevatorState.IDLE;
        this.running = true;
        this.direction = null;
    }
    @Override
    public void run() {
        while (running) {
            processRequests();
        }
    }
    private synchronized void processRequests() {
        Request request = null;
        try {
            request = readBuffer.get(); // receives scheduler request from elevatorIn
            System.out.println("Button is pressed");

            Notification notification = new Notification(request.getTime(), elevatorId, currentState.toString(), null, currentFloor); // notifies Scheduler of elevator state
            notifyWrite.put(notification);
            System.out.println("Elevator " + elevatorId + " Update: " + notification);

            notification = notifyRead.get();
            updateCurrentState(notification);

            Notification update;
            // while loop will have the elevator continuously receive commands from the scheduler and send back elevator updates
            while(currentState == ElevatorState.MOVING){
                direction = notification.getDirection();
                if(Objects.equals(direction, "UP")) {
                    currentFloor++;
                }
                else{
                    currentFloor--;
                }
                update = new Notification(notification.getTime(), this.elevatorId, "MOVING", direction, currentFloor);
                long travelVariance = ThreadLocalRandom.current().nextLong(-TRAVEL_VARIANCE, TRAVEL_VARIANCE+1);
                travelTime = TRAVEL_ONE_FLOOR_AVG_TIME +travelVariance;
                try{
                    System.out.println("Moving to next floor...");
                    Thread.sleep(travelTime);
                }
                catch(Exception e){
                    System.out.println("Elevator travel was interrupted.");
                    e.printStackTrace();
                }
                notifyWrite.put(update);
                System.out.println("Elevator " + elevatorId + " Update: " + notification);

                notification = notifyRead.get();
                updateCurrentState(notification);
            }
            // while loop ends if elevator reaches the desired floor
            update = new Notification(notification.getTime(), this.elevatorId, currentState.toString(), direction, currentFloor);
            notifyWrite.put(update); // updates Scheduler with DOOR_OPEN status
            System.out.println("Elevator " + elevatorId + " Update: " + notification);
        }
        catch(Exception e) {
            System.out.println("Error receiving request.");
            System.exit(1);
        }

        long loadCloseVariance = ThreadLocalRandom.current().nextLong(-LOAD_VARIANCE, LOAD_VARIANCE + 1);
        loadCloseTime = ELEVATOR_AVG_LOAD_CLOSE_TIME + loadCloseVariance;
        try {
            System.out.println("Waiting for doors to load and close");
            Thread.sleep(loadCloseTime);
            currentState = ElevatorState.IDLE;
        } catch (Exception e) {
            System.out.println("Elevator loading was interrupted.");
            e.printStackTrace();
        }

        // send back full acknowledgement that concludes elevator's handling of current request
        if (request != null) {
            sendAcknowledgment(request);
        }
        notifyAll();
    }
    private void sendAcknowledgment(Request processedRequest) {
        long receivedTime = processedRequest.getTime().getTime();
        long incrementedTime = receivedTime + loadCloseTime;
        Date newTime = new Date(incrementedTime);
        Request acknowledgment = new Request(newTime, processedRequest.getFloor(), processedRequest.isFloorButton(), processedRequest.getCarButton());
        writeBuffer.put(acknowledgment); // places new acknowledgement request into eleOut buffer
        System.out.println("Processed request sent back");

    }

    private void updateCurrentState(Notification notification){
        switch(notification.getState()){
            case "MOVING":
                this.currentState = ElevatorState.MOVING;
                break;
            case "DOORS_OPEN":
                this.currentState = ElevatorState.DOORS_OPEN;
                break;
            case "IDLE":
                this.currentState = ElevatorState.IDLE;
        }
    }

}
