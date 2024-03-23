import java.net.DatagramSocket;
import java.net.InetAddress;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;

public class Scheduler implements Runnable{
    private enum SchedulerState{
        IDLE,
        PROCESSING_REQUEST,
        SELECTING_ELEVATOR,
        CHECKING_ELEVATOR_REQUESTS
    }
    private final ArrayList<SharedDataInterface<Request>> floorsRead;
    private final ArrayList<SharedDataInterface<Request>> floorsWrite;
    private final ArrayList<SharedDataInterface<Notification>> elevatorsRead;
    private final ArrayList<SharedDataInterface<Notification>> elevatorsWrite;
    private int notificationIdCounter;

    public final static int RECEIVE_PORT = 1050;
    private HashMap<Integer, Integer> elevatorDestinations;
    private DatagramSocket receiveSocket;
    private SchedulerState currentState;

    public Scheduler(ArrayList<SharedDataInterface<Request>> floorsRead, ArrayList<SharedDataInterface<Request>> floorsWrite, ArrayList<SharedDataInterface<Notification>> elevatorsRead, ArrayList<SharedDataInterface<Notification>> elevatorsWrite){
        this.floorsRead = floorsRead;
        this.floorsWrite = floorsWrite;
        this.elevatorsRead = elevatorsRead;
        this.elevatorsWrite = elevatorsWrite;
        this.currentState = SchedulerState.IDLE;
        elevatorDestinations = new HashMap<>();
        this.notificationIdCounter = 0;

        try{
            receiveSocket = new DatagramSocket(RECEIVE_PORT, InetAddress.getLocalHost());
        } catch (Exception e){
            e.printStackTrace();
        }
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

    public void run() {
        while(true){
            if(!floorsWrite.isEmpty()){
                ArrayList<Request> floorsInputRequests = getAllMessagesInBuffer(floorsWrite);
                assignMessagesToElevator(floorsInputRequests);
            }
        }

    }

    public static void main(String[] args) {
        ArrayList<SharedDataInterface<Request>> floorsRead = new ArrayList<>();
        ArrayList<SharedDataInterface<Request>> floorsWrite = new ArrayList<>();

        ArrayList<SharedDataInterface<Notification>> elevatorsRead = new ArrayList<>();
        ArrayList<SharedDataInterface<Notification>> elevatorsWrite = new ArrayList<>();

        try{
            LocateRegistry.createRegistry(1099);
        } catch(Exception e){}

        for(int i = 0; i < ElevatorStart.NUM_ELEVATORS; i++){
            try{
                MessageBuffer<Notification> elevatorReadNotification = new MessageBuffer<>();
                Naming.rebind("Elevator" + (i + 1) + "ReadRequest", elevatorReadNotification);
                elevatorsRead.add(elevatorReadNotification);

                MessageBuffer<Notification> elevatorWriteRequest = new MessageBuffer<>();
                Naming.rebind("Elevator" + (i + 1) + "WriteRequest", elevatorWriteRequest);
                elevatorsWrite.add(elevatorWriteRequest);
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

        Scheduler scheduler = new Scheduler(floorsRead, floorsWrite, elevatorsRead, elevatorsWrite);

        System.out.println("Scheduler initialized");
        Thread schedulerThread = new Thread(scheduler, "Scheduler");
        schedulerThread.start();
    }
}


