import java.io.IOException;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.net.*;
import java.util.Objects;

/**
 * The Scheduler class is responsible for managing the distribution of requests between the floor and elevators,
 * and handling notifications from the elevators.
 */
public class Scheduler implements Runnable {

    /**
     * Enum representing the states of the Scheduler.
     */
    private enum SchedulerState {
        IDLE,
        PROCESSING_REQUEST,
        SELECTING_ELEVATOR,
        PROCESSING_NOTIFICATION
    }

    private final SharedDataInterface<Request> floorsRead; // read inputs from the floors
    private final ArrayList<SharedDataInterface<Request>> floorsWrite; // notify floors when an elevator arrives, one RMI per floor
    private final SharedDataInterface<Notification> elevatorsRead; // read notifications from elevators
    private final ArrayList<SharedDataInterface<Notification>> elevatorsWrite; // notify elevators what to do, one RMI per elevator
    private SchedulerState currentState;
    private static int elevatorMessages = 0;
    public final static int RECEIVE_PORT = 1050;
    private int notificationIdCounter;
    private HashMap<Integer, Integer> elevatorDestinations;


    /**
     * Constructor initializes the scheduler with communication buffers.
     *
     * @param floorsRead            Buffer for reading floor requests.
     * @param floorsWrite           Buffer for writing floor requests.
     * @param elevatorsRead         Buffer for reading elevator notifications.
     * @param elevatorsWrite        Arraylist of MessageBuffers for writing elevator notifications.
     */
    public Scheduler(SharedDataInterface<Request> floorsRead, ArrayList<SharedDataInterface<Request>> floorsWrite, SharedDataInterface<Notification> elevatorsRead, ArrayList<SharedDataInterface<Notification>> elevatorsWrite) {

        this.floorsRead = floorsRead;
        this.floorsWrite = floorsWrite;
        this.elevatorsRead = elevatorsRead;
        this.elevatorsWrite = elevatorsWrite;
        this.currentState = SchedulerState.IDLE;
        elevatorDestinations = new HashMap<>(); // car button destinations
        this.notificationIdCounter = 0;
    }

    private <T> ArrayList<T> getAllMessagesInBuffer(ArrayList<SharedDataInterface<T>> buffer) {
        ArrayList<T> returnedBuffer = new ArrayList<>();
        for(SharedDataInterface<T> dataInterface: buffer){
            try{
                T message;
                if(dataInterface.size() != 0) {
                    message = dataInterface.get();
                    returnedBuffer.add(message);
                }
            } catch (RemoteException e){e.printStackTrace();}
        }
        return returnedBuffer;
    }

    private void assignMessagesToElevator(ArrayList<Request> request) {
        // sends a request to every elevator for a status update
        for (SharedDataInterface<Notification> nb : elevatorsWrite) {
            try {
                nb.put(new Notification(LocalTime.now(), notificationIdCounter, 0, null, 0)); // 0 represents null in this case
                notificationIdCounter++;
            } catch (Exception e) {
            }
        }

        Notification n = null;
        // run through notifications sent back to check notification and select appropriate elevators:
        for(SharedDataInterface<Notification> nb : elevatorsRead){
            try{
                n = nb.get();
                elevatorDestinations.put(n.getElevatorId(), request.get(n.getElevatorId()).getCarButton());
                if(n.getState().equals(Elevator.ElevatorState.MOVE_UP) && request.get(n.getElevatorId()).getDirection() && n.getFloor() < request.get(n.getElevatorId()).getFloor()){ // if elevator is moving up, the request requires an elevator moving up, and the current floor is less than the requested floor
                    nb.put(new Notification(LocalTime.now(), notificationIdCounter, n.getElevatorId(), Elevator.ElevatorState.MOVE_UP, request.get(n.getElevatorId()).getFloor())); // select the elevator
                    break;
                }else if(n.getState().equals(Elevator.ElevatorState.MOVE_DOWN) && !request.get(n.getElevatorId()).getDirection() && n.getFloor() > request.get(n.getElevatorId()).getFloor()){ // same as before but going down
                    nb.put(new Notification(LocalTime.now(), notificationIdCounter, n.getElevatorId(), Elevator.ElevatorState.MOVE_DOWN, request.get(n.getElevatorId()).getFloor()));
                    break;
                }
                // else, iterate through for loop once more
            } catch (Exception e){}
        }


        // if none, check for elevator that is idle
        for(SharedDataInterface<Notification> nb : elevatorsRead) {
            try{
                if (n.getState().equals(Elevator.ElevatorState.IDLE)) { // elevator is idle
                    nb.put(new Notification(LocalTime.now(), notificationIdCounter, n.getElevatorId(), n.getFloor() < request.get(n.getElevatorId()).getFloor() ? Elevator.ElevatorState.MOVE_UP : Elevator.ElevatorState.MOVE_DOWN, request.get(n.getElevatorId()).getFloor()));
                    break;
                }
            } catch (Exception e){}
        }

        // This is where we will have the elevator and scheduler communicating with each other.
    }
  
    /**
     * The main execution method for the scheduler, continuously processing requests and notifications.
     */
    public void run() {
        while (true)
        {
            // detect a request from floor
            if(!floorsWrite.isEmpty()){
                ArrayList<Request> floorsInputRequests = getAllMessagesInBuffer(floorsWrite);
                assignMessagesToElevator(floorsInputRequests);
            }


            // detect a notification from elevator
            try {
                if (!elevatorsRead.isEmpty()) {
                    System.out.println(LocalTime.now() + " Retrieving notification from elevators...");
                    Notification message = readNotification();

                    if (message == null) {
                        System.out.println("WARNING: Unsuccessful notification retrieval");
                        continue;
                    }

                    if (isDuplicate(message)) {
                        System.out.println("Duplicate notification ignored");
                        continue;
                    }

                    // this was a new valid message, increment the number of messages exchanged
                    elevatorMessages++;
                    setCurrentState(SchedulerState.PROCESSING_NOTIFICATION);
                    // update elevator states
                  // hashmap.set(id, state);
                    System.out.printf("Processing notification from elevator %d\n", message.getElevatorId());

                    handleNotification(message);
                }
            } catch (Exception e){}
        }
    }

    public void printNotification(Notification n)
    {
        System.out.printf("Notification %d, Elevator %d, Floor %d, state %s\n", n.getNotificationId(), n.getElevatorId(), n.getFloor(), n.getState());
    }

    // takes in a Notification as a parameter and processes it
    // the outcomes are dependent on the specific elevator, its state, and next destinations
    private void handleNotification(Notification message)
    {
        printNotification(message);
        switch (message.getState())
        {
            case MOVE_UP:
            case MOVE_DOWN:
                // check that the elevator needs to stop.
                if(isDestination(message.getElevatorId(), message.getFloor()))
                {
                    // Confirmed this is a destination for the elevator, send a notification to stop
                    // Elevator's response will be handled in the next iteration
                    System.out.println("Destination floor reached");
                    sendNotification(message.getElevatorId(), Elevator.ELEVATOR_STATE.STOP);
                }
                else
                {
                    // tell the elevator to continue moving
                    sendNotification(message.getElevatorId(), message.getState());
                }
                break;

            case DOORS_CLOSED:
                // This state also serves as confirmation that the elevator has stopped
                // TODO: remove current floor from the elevator's list of destinations

                // check that the elevator has more destinations
                if (hasDestinations(message.getElevatorId()))
                {
                    // either retrieve from storage or calculate direction
                  // TODO: determine new direction
                    Elevator.ELEVATOR_STATE direction = Elevator.ELEVATOR_STATE.MOVE_DOWN; // MOVE_UP to be replaced
                    sendNotification(message.getElevatorId(), direction);
                }
                else
                {
                    // No more destinations. Elevator can remain idle on its floor
                    sendNotification(message.getElevatorId(), Elevator.ELEVATOR_STATE.IDLE);
                }
                break;
            default:
                System.out.printf("%s: WARNING: Unexpected state %s from Elevator %d\n", LocalTime.now(), message.getState(), message.getElevatorId());
        }
    }

    // TODO: determine if the elevator is meant to stop on the specified floor
    private boolean isDestination(int elevatorId, int floor)
    {
      return array[elevator-1].contains(floor)
                                                    // temporarily use this until we are storing the floors
        return floor == 4;
    }

    // TODO: determine if the elevator has remaining destinations after it has stopped
    private boolean hasDestinations(int elevatorId)
    {
        return false;
    }


    // retrieves the next notification from elevatorRead RMI
    // returns null if the RMI get function fails
    // not expected to be run when the buffer is empty
    private Notification readNotification()
    {
        Notification message = null;
        for (int i = 0; i < 3; i++)
        {
            try
            {
                if (!elevatorsRead.isEmpty())
                {
                    message = elevatorsRead.get();
                    break;
                }
            }
            catch (Exception e) {}
            System.out.println("Issue retrieving notification"); // prints if buffer was empty or exception occurred
        }
        return message;
    }

    // Creates a new notification and sends it to the elevator
    // may update in the future with a floor to light up lamps
    // returns true on success, false if failed to send
    private boolean sendNotification(int elevatorId, Elevator.ELEVATOR_STATE state)
    {
        // increment the number of messages sent to elevators so far
        elevatorMessages++;

        // attempt to send 3 times
        for (int i = 0; i < 3; i++)
        {
            try
            {
                Notification message = new Notification(LocalTime.now(), elevatorMessages, elevatorId, state, 0); // not currently reading floor value in elevator
                System.out.println("Sending notification:");
                printNotification(message);
                elevatorsWrite.get((elevatorId-1)).put(message); // adjust elevator id for array index
                // if successfully sent, end the loop
                return true;
            }
            catch (Exception e)
            {
                System.out.println("Error when sending notification, retrying...");
            }
        }
        System.out.println("WARNING: failed to send notification");
        elevatorMessages--; // reverse the message increment as the message was not sent
        return false;
    }

    // checks that this elevator notification has not been read yet
    private boolean isDuplicate(Notification message)
    {
        return message.getNotificationId() < elevatorMessages;
    }

    /**
     * Sets the current state of the scheduler.
     * @param state The new state to be set.
     */
    private void setCurrentState(SchedulerState state){
        this.currentState = state;
    }

    /**
     * Sets the current state of the scheduler.
     * @param state The new state to be set.
     */
    private void setCurrentState(SchedulerState state){
        this.currentState = state;
    }

    public static void main(String[] args)
    {
        try
        {
            ArrayList<SharedDataInterface<Request>> floorsRead = new ArrayList<>();
            SharedDataInterface<Request> floorsWrite;
            ArrayList<SharedDataInterface<Notification>> toElevators = new ArrayList<>();
            SharedDataInterface<Notification> fromElevators;
            LocateRegistry.createRegistry(1099);

            // make 1 buffer for scheduler to read from
            // make n buffers for n elevators to read from
            fromElevators = new MessageBuffer<>();
            Naming.rebind("ElevatorToScheduler", fromElevators);

            for(int i = 0; i < ElevatorStart.NUM_ELEVATORS; i++){
                MessageBuffer<Notification> elevatorReadNotify = new MessageBuffer<>();
                Naming.rebind("SchedulerToElevator"+(i+1), elevatorReadNotify);
                toElevators.add(elevatorReadNotify);
            }

            // make 1 buffer for scheduler to read from
            // make m buffers for m floors to read from
            floorsWrite = new MessageBuffer<>();
            Naming.rebind("FloorToScheduler", floorsWrite);

//            for(int i = 0; i < FloorStart.NUM_FLOORS; i++){
//                MessageBuffer<Request> floorReadRequest = new MessageBuffer<>();
//                Naming.rebind("SchedulerToFloor"+(i+1), floorReadRequest);
//                floorsRead.add(floorReadRequest);
//            }

            // scheduler is reading from floorsWrite, writing to floorsRead
            Scheduler mySched = new Scheduler(floorsWrite, floorsRead, fromElevators, toElevators);

            Thread schedulerThread = new Thread(mySched, "Scheduler");
            schedulerThread.start();
        } catch (Exception e)
        {
            e.printStackTrace();
        }

    }
}
