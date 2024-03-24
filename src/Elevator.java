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
    public enum ElevatorState{
        IDLE,
        DOORS_OPEN,
        MOVE_UP,
        MOVE_DOWN
    }
    private ElevatorState currentState;
    private static final long ELEVATOR_AVG_LOAD_CLOSE_TIME = 10900; // Base time in milliseconds (10.9 seconds)
    private static final long LOAD_VARIANCE = 353; // +/- 0.353
    private static final long TRAVEL_ONE_FLOOR_AVG_TIME = 8627; // Base time in milliseconds (8.627 seconds)
    private static final long TRAVEL_VARIANCE = 344; // +/- 0.344
    private long loadCloseTime; // the avg load/close time +/- the variance
    private long travelTime;
    private final SharedDataInterface<Notification> readBuffer, writeBuffer;
    private int currentFloor;
    private boolean running;
    private int elevatorId;
    private String direction;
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
    public Elevator(SharedDataInterface<Notification> read, SharedDataInterface<Notification> write, int elevatorId) {
        this.readBuffer = read;
        this.writeBuffer = write;
        // buffers might be removed in the future

        this.elevatorId = elevatorId;
        this.currentFloor = 1; // Assuming 1 is main floor
        this.currentState = ElevatorState.IDLE;
        this.running = true;
        this.direction = null;

        // socket creation
       /* try
        {
            // create a socket directly connected to the scheduler's receive port
            socket = new DatagramSocket();
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.exit(1);
        }*/
    }

    // send a null packet to the scheduler
    // used to indicate all elevators have been connected
  /*  public void sendNullPacket()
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
    }*/

    /**
     * The main run loop for the elevator thread. Continuously processes incoming requests while the elevator is running.
     */
    @Override
    public void run() {
        // On launch, attempt to establish a connection with the scheduler
      /*  try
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
        }*/



        while (running) {
            //processRequests();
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
    /**
     * Processes request from the scheduler, moving the elevator as necessary and updating the scheduler with
     * the elevator's status.
     */
  /*  private synchronized void processRequests() {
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
    }*/
    /**
     * Sends an acknowledgment back to the scheduler indicating that the request has been processed.
     *
     * @param processedRequest The request that has been processed.
     */
/*    private void sendAcknowledgment(Request processedRequest) {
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

    }*/
    /**
     * Updates the current state of the elevator based on a notification from the scheduler.
     *
     * @param notification The notification containing the new state.
     */
    /*  private void updateCurrentState(Notification notification){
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
    }*/

}
