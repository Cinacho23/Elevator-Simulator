import java.io.IOException;
import java.net.*;
import java.net.InetAddress;
import java.rmi.RemoteException;
import java.time.LocalTime;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Represents an elevator in a simulated elevator system. This class is responsible for managing the elevator's state,
 * processing requests from the scheduler, moving between floors, and notifying the scheduler of its status.
 */
public class Elevator implements Runnable {
    /**
     * Enum representing the states of the elevator.
     */
    public enum ELEVATOR_STATE{
        IDLE,
        MOVE_UP,
        MOVE_DOWN,
        STOP,
        LOADING,
        DOORS_CLOSED
    }
    private ELEVATOR_STATE currentState;
    private static final long ELEVATOR_AVG_LOAD_CLOSE_TIME = 10900; // Base time in milliseconds (10.9 seconds)
    private static final long LOAD_VARIANCE = 353; // +/- 0.353
    private static final long TRAVEL_ONE_FLOOR_AVG_TIME = 8627; // Base time in milliseconds (8.627 seconds)
    private static final long TRAVEL_VARIANCE = 344; // +/- 0.344
    private static int elevatorMessages = 0;
    private final SharedDataInterface<Notification> notifyIn, notifyOut; // communication between Scheduler and Elevator. In reads from Scheduler, out sends to Scheduler
    private int currentFloor;
    private final int elevatorId;
//    DatagramSocket socket; // will send/receive to scheduler


    /**
     * Constructs an Elevator object with specified buffers for communication and identifies elevatorID.
     *
//     * @param read    The buffer to read requests from.
//     * @param write   The buffer to write acknowledgments to.
//     * @param notifyRead    The buffer to read notifications from the scheduler.
//     * @param notifyWrite   The buffer to write notifications to the scheduler.
     * @param elevatorId    The unique identifier for this elevator.
     */
    public Elevator(int elevatorId, SharedDataInterface<Notification> notifyIn, SharedDataInterface<Notification> notifyOut) {
        this.elevatorId = elevatorId;
        this.notifyIn = notifyIn;               // reads from Scheduler
        this.notifyOut = notifyOut;             // output to Scheduler

        this.currentFloor = 1;                  // Assuming 1 is main floor
        this.currentState = ELEVATOR_STATE.IDLE; // Initialize state as idle
    }

    @Override
    public void run() {

        while (true)
        {
            // Receive notification from Scheduler
            if (!notifyIn.isEmpty())
            {
                System.out.println(elevatorId + ": Notification found, retrieving...");
                Notification messageIn = getNotification();

                // confirm that messageIn was set
                if (messageIn == null)
                {
                    System.out.printf("ERROR: Elevator %d Failed to retrieve notification\n", elevatorId);
                    continue;
                }

                System.out.println("Notification received, processing...");

                setState(messageIn.getState());
            }

            // update the elevator according to whatever the current state is
            processState();
        }
    }

    // run the elevator according to its current state
    private void processState()
    {
        switch(currentState)
        {
            case STOP:
                // received a stop notification from the scheduler
                // load elevator
                setState(ELEVATOR_STATE.LOADING);
                loadElevator(); // state is DOORS_CLOSED if this ran successfully

                // notify the scheduler that the elevator has finished loading and closed its doors.
                sendNotification();

                break;
            case MOVE_UP:
            case MOVE_DOWN:
                move(); // move according to the current direction
                sendNotification(); // notify the scheduler after reaching a new floor
                break;
            case IDLE:
                break;
            default:
                System.out.printf("Warning: processing state %s should not happen", currentState);
        }
    }

    // Make the thread sleep to simulate the loading time
    // Sleep time is average load/close time affected by variance
    private void loadElevator()
    {
        long loadCloseVariance = ThreadLocalRandom.current().nextLong(-LOAD_VARIANCE, LOAD_VARIANCE + 1);
        long loadCloseTime = ELEVATOR_AVG_LOAD_CLOSE_TIME + loadCloseVariance;
            try {
            System.out.println(LocalTime.now() + ": Loading elevators");
            Thread.sleep(loadCloseTime);
            setState(ELEVATOR_STATE.DOORS_CLOSED);
            System.out.println("Finished loading, doors have closed");
        } catch (Exception e) {
            System.out.println("WARNING: Elevator loading was interrupted.");
        }
    }

    // Create a Notification and store it into the notifyOut RMI
    private void sendNotification()
    {
        elevatorMessages++;
        // attempt to send 3 times
        for (int i = 0; i < 3; i++)
        {
            try
            {
                Notification message = new Notification(LocalTime.now(), elevatorMessages, elevatorId, currentState, currentFloor);
                notifyOut.put(message);

                // if successfully sent, end the loop
                return;
            }
            catch (Exception e)
            {
                System.out.println("Error when sending notification, retrying...");
            }
        }
        System.out.println("WARNING: failed to send notification");
    }

    // attempt to retrieve a notification from the notifyIn RMI
    private Notification getNotification()
    {
        Notification messageIn = null;
        for (int i = 0; i < 3; i++)
        {
            try
            {
                messageIn = notifyIn.get();
                break;
            }
            catch (Exception e)
            {
                System.out.println("Issue retrieving notification");
            }
        }
        return messageIn;
    }

    private void setState(ELEVATOR_STATE state)
    {
        currentState = state;
    }

    private void move()
    {
        // determine direction from state
        int movement = 0;
        switch (currentState)
        {
            case MOVE_UP:
                movement = 1;
                break;
            case MOVE_DOWN:
                movement = -1;
                break;
            default:
                System.out.println("ERROR: INVALID STATE FOR FUNCTION move()");
        }

        // get moving time and sleep to simulate moving
        long travelVariance = ThreadLocalRandom.current().nextLong(-TRAVEL_VARIANCE, TRAVEL_VARIANCE+1);
        long travelTime = TRAVEL_ONE_FLOOR_AVG_TIME +travelVariance;

        // try 3 times
        for (int i = 0; i < 3; i++)
        {
            try{
                System.out.printf("%s Elevator %d: Moving to next floor...\n", LocalTime.now(), elevatorId);
                Thread.sleep(travelTime);
                currentFloor += movement;
                break; // exit loop after floor update
            }
            catch(Exception e){
                System.out.println("ERROR: Elevator travel was interrupted.");
                // potentially set state to indicate fault
            }
        }

    }








    // Not in use
    /*
    // send a null packet to the scheduler
    // used to indicate all elevators have been connected
    public void sendNullPacket()
    {
        try
        {
            DatagramPacket emptyPacket = new DatagramPacket(new byte[0],0, InetAddress.getLocalHost(), Scheduler.RECEIVE_PORT);
            socket.send(emptyPacket);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.out.println("Error sending null packet");
        }
    }

     */

    /**
     * The main run loop for the elevator thread. Continuously processes incoming requests while the elevator is running.
     */

        // not currently in use
        /*
        // On launch, attempt to establish a connection with the scheduler
        try
        {
            String name = Thread.currentThread().getName();// + (char)0; // need to add null char to message
            byte[] nameBytes = name.getBytes();

            System.out.println("Thread name: " + new String(nameBytes) + " connecting to scheduler");
            DatagramPacket connectPacket = new DatagramPacket(nameBytes, nameBytes.length, InetAddress.getLocalHost(), Scheduler.RECEIVE_PORT);

            socket.send(connectPacket);

            // block until response is received
            DatagramPacket confirmationPacket = new DatagramPacket(new byte[100], 100);
            socket.receive(confirmationPacket);

            System.out.println(name + ": Confirmation packet received, connection established\n");
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.out.println("Initial connection failed to establish in thread " + Thread.currentThread().getName());
            System.exit(1);
        }





        while (running) {
            processRequests();
        }

         */


    /**
     * Processes request from the scheduler, moving the elevator as necessary and updating the scheduler with
     * the elevator's status.
     */
    /*
    private synchronized void processRequests() {
        Request request = null;
        try {
            request = readBuffer.get();
            System.out.println("Button is pressed");

            // Notify the scheduler of the current state.
            Notification notification = new Notification(request.getTime(), elevatorId, currentState.toString(), null, currentFloor); // notifies Scheduler of elevator state
            notifyWrite.put(notification);
            System.out.println("Elevator sending notification to scheduler for floor update. Elevator: " + elevatorId + " Notification: " + notification);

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
//            System.exit(1);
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


     */
    /**
     * Sends an acknowledgment back to the scheduler indicating that the request has been processed.
     *
     * @param processedRequest The request that has been processed.
     */
    /*
    private void sendAcknowledgment(Request processedRequest) {
        LocalTime receivedTime = processedRequest.getTime();
        long loadCloseTimeInSeconds = loadCloseTime / 1000;
        LocalTime incrementedTime = receivedTime.plusSeconds(loadCloseTimeInSeconds);
        Request acknowledgment = new Request(incrementedTime, processedRequest.getFloor(), processedRequest.isFloorButton(), processedRequest.getCarButton());
        try {
            writeBuffer.put(acknowledgment); // places new acknowledgement request into eleOut buffer
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Elevator " + elevatorId + ": Processed request sent back to scheduler, acknowledgment complete.");

    }

     */
    /**
     * Updates the current state of the elevator based on a notification from the scheduler.
     *
     * @param notification The notification containing the new state.
     */
    /*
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

     */

}
