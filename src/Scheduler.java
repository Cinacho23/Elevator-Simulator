import java.io.IOException;
import java.util.Objects;
import java.util.HashMap;
import java.net.*;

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

    // Store sockets of floors/elevators in hashmap with key being the thread number
    private HashMap<Integer, Integer> floorSockets;
    private HashMap<Integer, Integer> elevatorSockets;
    public final static int RECEIVE_PORT = 1050;
    private DatagramSocket receiveSocket;
    private InetAddress floorAddress;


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
        floorSockets = new HashMap<Integer, Integer>();
        elevatorSockets = new HashMap<Integer, Integer>();

        try
        {
            receiveSocket = new DatagramSocket(RECEIVE_PORT, InetAddress.getLocalHost());
        }
        catch (Exception e)
        {
            e.printStackTrace();
            System.exit(1);
        }
    }
    /**
     * The main execution method for the scheduler, continuously processing requests and notifications.
     */
    public void run(){
        // initial connection, may need to refactor to fit into the state machine
        // alternatively, this as a state in the state machine diagram that will loop until moving on to idle
        int nullCounter = 0;
        System.out.println("Begin connecting sockets");
        while(true)
        {
            DatagramPacket query = new DatagramPacket(new byte[100], 100);
            try
            {
                receiveSocket.receive(query);
            }
            catch (IOException e)
            {
                e.printStackTrace();
                System.exit(1);
            }

            // use string indexOf to check if the data (should be thread name) is a floor or elevator
            // place into hashmap of floors/elevators with the number in the thread as the key
            try
            {
                // packet input data needs to be fixed. Simply setting length is not working
                byte[] data = new byte[query.getLength()];
                System.arraycopy(query.getData(), 0, data, 0, query.getLength());
                query.setData(data, 0, query.getLength());

                String qString = new String(query.getData());
                System.out.println("Attempting to connect with " + qString + " at port: " + query.getPort());

                if (qString.indexOf("Floor") >= 0)
                {
                    floorSockets.put(Integer.valueOf(qString.substring(6, qString.length())), query.getPort());
                    floorAddress = query.getAddress();
                }
                else if (qString.indexOf("Elevator") >= 0)
                {
                    elevatorSockets.put(Integer.valueOf(qString.substring(9)), query.getPort());
                }

                if (query.getLength() == 0) nullCounter++;
                else {
                    DatagramPacket confirmationPacket = new DatagramPacket(new byte[1],1, query.getAddress(),query.getPort());
                    System.out.println("Sending confirmation to " + qString);
                    DatagramSocket sendSocket = new DatagramSocket();
                    sendSocket.send(confirmationPacket);
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();
                System.out.println("Error tracking socket");
            }

            // Elevator and Floor will send byte with null data to indicate they have finished connecting

            if (query.getLength() == 0) System.out.println("null query received");
            if (nullCounter >= 2) break;
        }

        System.out.println("Connections established.");
        System.out.println("Floors connected: " + floorSockets.size());
        System.out.println("Elevators connected: " + elevatorSockets.size());

        System.out.println("Sending an AllClear to each floor");
        try{
            for(HashMap.Entry<Integer, Integer> fs : floorSockets.entrySet()){
                DatagramPacket allConfirmationPacket = new DatagramPacket(new byte[1],1, floorAddress, fs.getValue());
                DatagramSocket sendSocket = new DatagramSocket();
                sendSocket.send(allConfirmationPacket);
            }
        } catch(Exception e){ e.printStackTrace(); }


        while(true){
            setCurrentState(SchedulerState.CHECKING_ELEVATOR_REQUESTS);
            System.out.println("Scheduler Status: " + currentState.toString());
            DatagramPacket queryPacket = new DatagramPacket(new byte[100], 100);

            try{
                receiveSocket.receive(queryPacket);
            } catch(IOException e){
                e.printStackTrace();
            }
            String data = new String(queryPacket.getData(), 0, queryPacket.getLength());


            // OLD CODE, KEEP FOR REFERENCE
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

    public static void main(String[] args)
    {
        Scheduler mySched = new Scheduler(new RequestsBuffer(), new RequestsBuffer(),new RequestsBuffer(),new RequestsBuffer(), new NotificationBuffer(), new NotificationBuffer());
        Thread schedulerThread = new Thread(mySched, "Scheduler");
        schedulerThread.start();
    }
}
