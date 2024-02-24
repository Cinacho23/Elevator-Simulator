import java.util.Objects;

/**
 * The Scheduler class is responsible for managing the distribution of requests between the floor and elevators,
 * and handling notifications from the elevators.
 */
public class Scheduler implements Runnable {

    /**
     * Enum representing the states of the Scheduler.
     */
    private enum SchedulerState{
        IDLE,
        PROCESSING_REQUEST,
        SELECTING_ELEVATOR,
        CHECKING_ELEVATOR_REQUESTS
    }
    private final RequestsBuffer floorRead;
    private final RequestsBuffer floorWrite;
    private final RequestsBuffer elevatorRead;
    private final RequestsBuffer elevatorWrite;
    private final NotificationBuffer notifyRead;
    private final NotificationBuffer notifyWrite;
    private SchedulerState currentState;

    /**
     * Constructor initializes the scheduler with communication buffers.
     * @param floorRead Buffer for reading floor requests.
     * @param floorWrite Buffer for writing floor requests.
     * @param elevatorRead Buffer for reading elevator requests.
     * @param elevatorWrite Buffer for writing elevator requests.
     * @param notifyRead Buffer for reading notifications.
     * @param notifyWrite Buffer for writing notifications.
     */
    public Scheduler(RequestsBuffer floorRead, RequestsBuffer floorWrite, RequestsBuffer elevatorRead, RequestsBuffer elevatorWrite, NotificationBuffer notifyRead, NotificationBuffer notifyWrite){
        this.floorRead = floorRead;
        this.floorWrite = floorWrite;
        this.elevatorRead = elevatorRead;
        this.elevatorWrite = elevatorWrite;
        this.notifyRead = notifyRead;
        this.notifyWrite = notifyWrite;
        currentState = SchedulerState.IDLE;
    }
    /**
     * The main execution method for the scheduler, continuously processing requests and notifications.
     */
    public void run(){
        while(true){
            setCurrentState(SchedulerState.CHECKING_ELEVATOR_REQUESTS);
            // Check for any incoming elevator requests or notifications before processing new floor requests
            System.out.println("Scheduler Status: " + currentState.toString());
            // Assuming no new elevator requests are found, proceed with floor request processing
            Request floorInputRequest = floorWrite.get(); // receives request from floorOut Buffer
            setCurrentState(SchedulerState.SELECTING_ELEVATOR);

            System.out.println("Scheduler Status: " + currentState.toString());
            setCurrentState(SchedulerState.PROCESSING_REQUEST);
            elevatorRead.put(floorInputRequest);
            System.out.println("Scheduler Status: " + currentState.toString());

            setCurrentState(SchedulerState.IDLE);

            //retrieves elevator status
            Notification notification = notifyWrite.get();
            setCurrentState(SchedulerState.PROCESSING_REQUEST);
            System.out.println("Scheduler Status: " + currentState.toString());


            Notification command;
            if(Objects.equals(notification.getState(), "IDLE")) {
                boolean reachedDestination = false;
                int destinationFloor = floorInputRequest.getCarButton();
                while(!reachedDestination) {
                    if (notification.getCurrFloor() > destinationFloor) {
                        command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "MOVING", "DOWN", notification.getCurrFloor());
                    } else if (notification.getCurrFloor() < destinationFloor) {
                        command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "MOVING", "UP", notification.getCurrFloor());
                    } else { // if currFloor == destinationFloor
                        command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "DOORS_OPEN", null, notification.getCurrFloor());
                        reachedDestination = true;
                    }
                    notifyRead.put(command);
                    setCurrentState(SchedulerState.CHECKING_ELEVATOR_REQUESTS);
                    System.out.println("Scheduler Status: " + currentState.toString());
                    // Check for updates or new requests from the elevator before sending next command
                    notification = notifyWrite.get();
                    setCurrentState(SchedulerState.PROCESSING_REQUEST);
                    System.out.println("Scheduler Status: " + currentState.toString());
                }
            }
            Request elevatorOutputRequest = elevatorWrite.get(); // scheduler receives acknowledgement request from eleOut buffer

            floorRead.put(elevatorOutputRequest); // scheduler sends the request from eleOut buffer to floorIn buffer
            setCurrentState(SchedulerState.IDLE);
            System.out.println("Scheduler Status: " + currentState.toString());
        }
    }
    /**
     * Sets the current state of the scheduler.
     * @param state The new state to be set.
     */
    private void setCurrentState(SchedulerState state){
        this.currentState = state;
    }
}
