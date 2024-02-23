import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;

class Scheduler implements Runnable {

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

    public Scheduler(RequestsBuffer floorRead, RequestsBuffer floorWrite, RequestsBuffer elevatorRead, RequestsBuffer elevatorWrite, NotificationBuffer notifyRead, NotificationBuffer notifyWrite){
        this.floorRead = floorRead;
        this.floorWrite = floorWrite;
        this.elevatorRead = elevatorRead;
        this.elevatorWrite = elevatorWrite;
        this.notifyRead = notifyRead;
        this.notifyWrite = notifyWrite;
        currentState = SchedulerState.IDLE;
    }

    public void run(){
        while(true){
            Request floorInputRequest = floorWrite.get(); // receives request from floorOut Buffer
            setCurrentState(SchedulerState.PROCESSING_REQUEST);
            System.out.println("Scheduler Status: " + currentState.toString());

            if (floorInputRequest.getTime().equals(new Date(0))){ // just some indication from the floor that the end of the text file has been reached, not exactly sure what that's gonna look like yet
                System.out.println("end detected");
                break;
            }

            elevatorRead.put(floorInputRequest); // sends floor request to elevatorIn buffer for processing
            setCurrentState(SchedulerState.IDLE);
            System.out.println("Scheduler Status: " + currentState.toString());

            //retrieves elevator status
            Notification notification = notifyWrite.get();
            setCurrentState(SchedulerState.PROCESSING_REQUEST);
            System.out.println("Scheduler Status: " + currentState.toString());

            // executes necessary actions to command elevator until destination is met
            Notification command;
            if(Objects.equals(notification.getState(), "IDLE")) {
                boolean reachedDestination = false;
                int destinationFloor;
                if (!floorInputRequest.isFloor()) {
                    destinationFloor = floorInputRequest.getButton();
                }
                else {
                    destinationFloor = floorInputRequest.getId();
                }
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
                    setCurrentState(SchedulerState.IDLE);
                    System.out.println("Scheduler Status: " + currentState.toString());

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

    private void setCurrentState(SchedulerState state){
        this.currentState = state;
    }
}
