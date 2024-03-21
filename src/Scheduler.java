import java.io.IOException;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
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
        CHECKING_ELEVATOR_REQUESTS
    }

    private final SharedDataInterface<Request> floorsRead; // read inputs from the floors
    private final ArrayList<SharedDataInterface<Request>> floorsWrite; // notify floors when an elevator arrives, one RMI per floor
    private final SharedDataInterface<Notification> elevatorsRead; // read notifications from elevators
    private final ArrayList<SharedDataInterface<Notification>> elevatorsWrite; // notify elevators what to do, one RMI per elevator


    private SchedulerState currentState;

    // not currently using sockets
    /*
    // Store sockets of floors/elevators in hashmap with key being the thread number
    private HashMap<Integer, Integer> floorSockets;
    private HashMap<Integer, Integer> elevatorSockets;
    public final static int RECEIVE_PORT = 1050;
    private DatagramSocket receiveSocket;
    private InetAddress floorAddress;
     */

    /**
     * Constructor initializes the scheduler with communication buffers.
     *
     * @param floorsRead            Buffer for reading floor requests.
     * @param floorsWrite           Buffer for writing floor requests.
     * @param elevatorsRead         Buffer for reading elevator notifications.
     * @param elevatorsWrite        Buffer for writing elevator notifications.
     */
    public Scheduler(SharedDataInterface<Request> floorsRead, ArrayList<SharedDataInterface<Request>> floorsWrite, SharedDataInterface<Notification> elevatorsRead, ArrayList<SharedDataInterface<Notification>> elevatorsWrite) {
        this.floorsRead = floorsRead;
        this.floorsWrite = floorsWrite;
        this.elevatorsRead = elevatorsRead;
        this.elevatorsWrite = elevatorsWrite;

        this.currentState = SchedulerState.IDLE;

        /*
        floorSockets = new HashMap<Integer, Integer>();
        elevatorSockets = new HashMap<Integer, Integer>();

        try {
            receiveSocket = new DatagramSocket(RECEIVE_PORT, InetAddress.getLocalHost());
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }

         */
    }

    /**
     * The main execution method for the scheduler, continuously processing requests and notifications.
     */
    public void run() {


        // detect a request from floor
        if (!floorsRead.isEmpty())
        {
            // there's a notification to read
            // handle request
        }


        // detect a notification from elevator
        if (!elevatorsRead.isEmpty())
        {
            Notification message = readNotification();
        }
    }

    private Notification readNotification()
    {
        Notification messageIn = null;
        for (int i = 0; i < 3; i++)
        {
            try
            {
                messageIn = elevatorsRead.get();
                break;
            }
            catch (Exception e)
            {
                System.out.println("Issue retrieving notification");
            }
        }
        return messageIn;
    }

        // not used
        /*
        // initial connection, may need to refactor to fit into the state machine
        // alternatively, this as a state in the state machine diagram that will loop until moving on to idle
        int nullCounter = 0;
        System.out.println("Begin connecting sockets");
        while (true) {
            DatagramPacket query = new DatagramPacket(new byte[100], 100);
            try {
                receiveSocket.receive(query);
            } catch (IOException e) {
                e.printStackTrace();
                // System.exit(1);
            }

            // use string indexOf to check if the data (should be thread name) is a floor or elevator
            // place into hashmap of floors/elevators with the number in the thread as the key
            try {
                // packet input data needs to be fixed. Simply setting length is not working
                byte[] data = new byte[query.getLength()];
                System.arraycopy(query.getData(), 0, data, 0, query.getLength());
                query.setData(data, 0, query.getLength());

                String qString = new String(query.getData());
                System.out.println("Attempting to connect with " + qString + " at port: " + query.getPort());

                if (qString.indexOf("Floor") >= 0) {
                    floorSockets.put(Integer.valueOf(qString.substring(6, qString.length())), query.getPort());
                    floorAddress = query.getAddress();
                } else if (qString.indexOf("Elevator") >= 0) {
                    elevatorSockets.put(Integer.valueOf(qString.substring(9)), query.getPort());
                }

                if (query.getLength() == 0) nullCounter++;
                else {
                    DatagramPacket confirmationPacket = new DatagramPacket(new byte[1], 1, query.getAddress(), query.getPort());
                    System.out.println("Sending confirmation to " + qString);
                    DatagramSocket sendSocket = new DatagramSocket();
                    sendSocket.send(confirmationPacket);
                }
            } catch (Exception e) {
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
        try {
            for (HashMap.Entry<Integer, Integer> fs : floorSockets.entrySet()) {
                DatagramPacket allConfirmationPacket = new DatagramPacket(new byte[1], 1, floorAddress, fs.getValue());
                DatagramSocket sendSocket = new DatagramSocket();
                sendSocket.send(allConfirmationPacket);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
        }

         */

        // obsolete, we will send requests once we receive them
        /*
        // assigns floor requests to elevators
        ArrayList<Request> floorsInputRequests = getAllMessagesInBuffer(floorsWrite);
        assignMessagesToElevators(floorsInputRequests);

        int elevatorNum = 1;

        while (true) {
            SharedDataInterface<Notification> elevator = elevatorsNotifyWrite.get(elevatorNum - 1);
            Request floorInputRequest = floorsInputRequests.get(elevatorNum - 1);

            Notification notification = null;
            try{
                notification = elevator.get();
            } catch(Exception e){}
            setCurrentState(SchedulerState.PROCESSING_REQUEST);
            System.out.println("Scheduler Status: " + currentState.toString());

            Notification command;
            if (Objects.equals(notification.getState(), "IDLE")) {
                boolean reachedDestination = false;
                int destinationFloor = floorInputRequest.getCarButton();
                while (!reachedDestination) {
                    if (notification.getCurrFloor() > destinationFloor) {
                        command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "MOVING", "DOWN", notification.getCurrFloor());
                    } else if (notification.getCurrFloor() < destinationFloor) {
                        command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "MOVING", "UP", notification.getCurrFloor());
                    } else {
                        command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "DOORS_OPEN", null, notification.getCurrFloor());
                        reachedDestination = true;
                    }
                    putMessageInBuffer(elevatorsNotifyRead, command);
                    setCurrentState(SchedulerState.CHECKING_ELEVATOR_REQUESTS);
                    System.out.println("Scheduler Status: " + currentState.toString());

                    notification = getMessageInBuffer(elevatorsNotifyWrite);
                    setCurrentState(SchedulerState.PROCESSING_REQUEST);
                    System.out.println("Scheduler Status: " + currentState.toString());
                }
            }

            Request elevatorOutputRequest = getMessageInBuffer(elevatorsRequestWrite);
            putMessageInBuffer(floorsRead, elevatorOutputRequest);
            setCurrentState(SchedulerState.IDLE);
            System.out.println("Scheduler Status: " + currentState.toString());
            elevatorNum++;
            if (elevatorNum == 4){
                elevatorNum = 0;
            }
        }

         */


        /*
        while (true) {
            setCurrentState(SchedulerState.CHECKING_ELEVATOR_REQUESTS);
            System.out.println("Scheduler Status: " + currentState.toString());

            setCurrentState(SchedulerState.SELECTING_ELEVATOR);
            System.out.println("Scheduler Status: " + currentState.toString());

            setCurrentState(SchedulerState.PROCESSING_REQUEST);
            putMessageInBuffer(elevatorsRequestRead, floorInputRequest);
            System.out.println("Scheduler Status: " + currentState.toString());

            setCurrentState(SchedulerState.IDLE);

            for(Request floorInputRequest: floorsInputRequests) {
                Notification notification = getMessageInBuffer(elevatorsNotifyWrite);
                setCurrentState(SchedulerState.PROCESSING_REQUEST);
                System.out.println("Scheduler Status: " + currentState.toString());

                Notification command;
                if (Objects.equals(notification.getState(), "IDLE")) {
                    boolean reachedDestination = false;
                    int destinationFloor = floorInputRequest.getCarButton();
                    while (!reachedDestination) {
                        if (notification.getCurrFloor() > destinationFloor) {
                            command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "MOVING", "DOWN", notification.getCurrFloor());
                        } else if (notification.getCurrFloor() < destinationFloor) {
                            command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "MOVING", "UP", notification.getCurrFloor());
                        } else {
                            command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "DOORS_OPEN", null, notification.getCurrFloor());
                            reachedDestination = true;
                        }
                        putMessageInBuffer(elevatorsNotifyRead, command);
                        setCurrentState(SchedulerState.CHECKING_ELEVATOR_REQUESTS);
                        System.out.println("Scheduler Status: " + currentState.toString());

                        notification = getMessageInBuffer(elevatorsNotifyWrite);
                        setCurrentState(SchedulerState.PROCESSING_REQUEST);
                        System.out.println("Scheduler Status: " + currentState.toString());
                    }
                }

                Request elevatorOutputRequest = getMessageInBuffer(elevatorsRequestWrite);
                putMessageInBuffer(floorsRead, elevatorOutputRequest);
                setCurrentState(SchedulerState.IDLE);
                System.out.println("Scheduler Status: " + currentState.toString());
            }
         */





            /*
            try{
                receiveSocket.receive(queryPacket);
            } catch(IOException e){
                e.printStackTrace();
            }
            String data = new String(queryPacket.getData(), 0, queryPacket.getLength());
            */

//            // OLD CODE, KEEP FOR REFERENCE
//            setCurrentState(SchedulerState.CHECKING_ELEVATOR_REQUESTS);
//            // Check for any incoming elevator requests or notifications before processing new floor requests
//            System.out.println("Scheduler Status: " + currentState.toString());
//            // Assuming no new elevator requests are found, proceed with floor request processing
////            Request floorInputRequest = floorsWrite.get(); // receives request from floorOut Buffer
//          //  Request floorInputRequest = getMessageInBuffer(floorsWrite);
//            setCurrentState(SchedulerState.SELECTING_ELEVATOR);
//
//            System.out.println("Scheduler Status: " + currentState.toString());
//            setCurrentState(SchedulerState.PROCESSING_REQUEST);
////            elevatorsRequestRead.put(floorInputRequest);
//            putMessageInBuffer(elevatorsRequestRead, floorInputRequest);
//            System.out.println("Scheduler Status: " + currentState.toString());
//
//            setCurrentState(SchedulerState.IDLE);
//
//            //retrieves elevator status
////            Notification notification = elevatorsNotifyWrite.get();
//            Notification notification = getMessageInBuffer(elevatorsNotifyWrite);
//            setCurrentState(SchedulerState.PROCESSING_REQUEST);
//            System.out.println("Scheduler Status: " + currentState.toString());
//
//            Notification command;
//            if(Objects.equals(notification.getState(), "IDLE")) {
//                boolean reachedDestination = false;
//                int destinationFloor = floorInputRequest.getCarButton();
//                while(!reachedDestination) {
//                    if (notification.getCurrFloor() > destinationFloor) {
//                        command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "MOVING", "DOWN", notification.getCurrFloor());
//                    } else if (notification.getCurrFloor() < destinationFloor) {
//                        command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "MOVING", "UP", notification.getCurrFloor());
//                    } else { // if currFloor == destinationFloor
//                        command = new Notification(floorInputRequest.getTime(), notification.getElevatorId(), "DOORS_OPEN", null, notification.getCurrFloor());
//                        reachedDestination = true;
//                    }
////                    elevatorsNotifyRead.put(command);
//                    putMessageInBuffer(elevatorsNotifyRead, command);
//                    setCurrentState(SchedulerState.CHECKING_ELEVATOR_REQUESTS);
//                    System.out.println("Scheduler Status: " + currentState.toString());
//                    // Check for updates or new requests from the elevator before sending next command
////                    notification = elevatorsNotifyWrite.get();
//                    notification = getMessageInBuffer(elevatorsNotifyWrite);
//                    setCurrentState(SchedulerState.PROCESSING_REQUEST);
//                    System.out.println("Scheduler Status: " + currentState.toString());
//                }
//            }
////            Request elevatorOutputRequest = elevatorsRequestWrite.get(); // scheduler receives acknowledgement request from eleOut buffer
//            Request elevatorOutputRequest = getMessageInBuffer(elevatorsRequestWrite);
////            floorsRead.put(elevatorOutputRequest); // scheduler sends the request from eleOut buffer to floorIn buffer
//            putMessageInBuffer(floorsRead, elevatorOutputRequest);
//            setCurrentState(SchedulerState.IDLE);
//            System.out.println("Scheduler Status: " + currentState.toString());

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

    private void assignMessagesToElevators(ArrayList<Request> requests){
        int i = 1;
        int j = 0;
        for (SharedDataInterface<Request> elevator: elevatorsRequestRead){
            try{
                Request request = requests.get(j);
                System.out.println(request);
                elevator.put(request);
                System.out.println("Scheduler assigned elevator " + i + " to request: " + request);
            } catch(RemoteException e){e.printStackTrace();}
            i++;
            j++;
        }
    }


    /**
     * This is used to get either a Request or Notification object from a buffer
     */
    private <T> T getMessageInBuffer(ArrayList<SharedDataInterface<T>> buffer){
        try{
            for(SharedDataInterface<T> dataInterface : buffer){
                T message = dataInterface.get();
                if(message != null){
                    return message;
                }
            }
        } catch(RemoteException e){
            e.printStackTrace();
        }
        return null;
    }

    /**
     * This is used to put either a Request or Notification object into a buffer
     */
    private <T> void putMessageInBuffer(ArrayList<SharedDataInterface<T>> buffer, T message){
        try{
            for(SharedDataInterface<T> dataInterface : buffer){
                dataInterface.put(message);
            }
        } catch(RemoteException e){
            e.printStackTrace();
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
        ArrayList<SharedDataInterface<Request>> floorsRead = new ArrayList<>();
        ArrayList<SharedDataInterface<Request>> floorsWrite = new ArrayList<>();
        ArrayList<SharedDataInterface<Request>> elevatorsRequestRead = new ArrayList<>();
        ArrayList<SharedDataInterface<Request>> elevatorsRequestWrite = new ArrayList<>();
        ArrayList<SharedDataInterface<Notification>> elevatorsNotifyRead = new ArrayList<>();
        ArrayList<SharedDataInterface<Notification>> elevatorsNotifyWrite = new ArrayList<>();

        try{
            LocateRegistry.createRegistry(1099);
        } catch(Exception e){e.printStackTrace();}

        for(int i = 0; i < ElevatorStart.NUM_ELEVATORS; i++){
            try{
                MessageBuffer<Request> elevatorReadRequest = new MessageBuffer<>();
                Naming.rebind("Elevator" + (i + 1) + "ReadRequest", elevatorReadRequest);
                elevatorsRequestRead.add(elevatorReadRequest);

                MessageBuffer<Request> elevatorWriteRequest = new MessageBuffer<>();
                Naming.rebind("Elevator" + (i + 1) + "WriteRequest", elevatorWriteRequest);
                elevatorsRequestWrite.add(elevatorWriteRequest);

                MessageBuffer<Notification> elevatorReadNotify = new MessageBuffer<>();
                Naming.rebind("Elevator" + (i + 1) + "ReadNotify", elevatorReadNotify);
                elevatorsNotifyRead.add(elevatorReadNotify);

                MessageBuffer<Notification> elevatorWriteNotify = new MessageBuffer<>();
                Naming.rebind("Elevator" + (i + 1) + "WriteNotify", elevatorWriteNotify);
                elevatorsNotifyWrite.add(elevatorWriteNotify);
            } catch (Exception e){
                e.printStackTrace();
            }
        }

        for(int i = 0; i < FloorStart.NUM_FLOORS; i++){
            try{
                MessageBuffer<Request> floorReadRequest = new MessageBuffer<>();
                Naming.rebind("Floor" + (i + 1) + "ReadRequest", floorReadRequest);
                floorsRead.add(floorReadRequest);

                MessageBuffer<Request> floorWriteRequest = new MessageBuffer<>();
                Naming.rebind("Floor" + (i + 1) + "WriteRequest", floorWriteRequest);
                floorsWrite.add(floorWriteRequest);
            } catch(Exception e){e.printStackTrace();}
        }

        Scheduler mySched = new Scheduler(floorsRead, floorsWrite, elevatorsRequestRead, elevatorsRequestWrite, elevatorsNotifyRead, elevatorsNotifyWrite);

        Thread schedulerThread = new Thread(mySched, "Scheduler");
        schedulerThread.start();
    }
}
