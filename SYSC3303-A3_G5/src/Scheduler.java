import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;

public class Scheduler implements Runnable {
    private final SharedDataInterface<Request> fromFloors;
    private final ArrayList<SharedDataInterface<Boolean>> toFloors;
    private final SharedDataInterface<ElevatorStatus> fromElevators;
    private final ArrayList<SharedDataInterface<Command>> toElevators;
    private SchedulerState currentState = SchedulerState.IDLE;
    private final ArrayList<Request> activeRequests;
    private final ArrayList<ArrayList<RequestPickedUpPair>> elevatorRequests; // index is for elevator number, then next ArrayList stores the requests in sequential order
    private int unServicedRequest = -1;
    private ArrayList<ElevatorStatus> elevatorStatuses;
    public enum SchedulerState {
        IDLE,
        PROCESSING_REQUEST,
        SELECTING_ELEVATOR,
        CHECKING_ELEVATOR_REQUESTS
    }
    public Scheduler(SharedDataInterface<Request> fromFloors, ArrayList<SharedDataInterface<Boolean>> toFloors, SharedDataInterface<ElevatorStatus> fromElevators, ArrayList<SharedDataInterface<Command>> toElevators){
        this.fromFloors = fromFloors;
        this.toFloors = toFloors;
        this.fromElevators = fromElevators;
        this.toElevators = toElevators;
        this.activeRequests = new ArrayList<>();
        elevatorRequests = new ArrayList<>();
        elevatorStatuses = new ArrayList<>();
        for(int i = 0; i < ElevatorStart.NUM_ELEVATORS; i++){
            elevatorRequests.add(new ArrayList<>());
            elevatorStatuses.add(null);
        }
    }

    private void getRequest() throws RemoteException{
        Request getRequest = fromFloors.remove();
        if (getRequest != null) {
            System.out.println("Got Request: " + getRequest);
            unServicedRequest = activeRequests.size();
            activeRequests.add(getRequest);
        }
        else{
            unServicedRequest = -1;
        }
    }

    private void selectElevator() throws RemoteException{
        for(int i = 0; i < ElevatorStart.NUM_ELEVATORS; i++){
            ElevatorStatus status = fromElevators.get(i);
            if (status != null && !elevatorStatuses.contains(status)){
                elevatorStatuses.set((status.getNumber() - 1), status);
                System.out.println("Got status for Elevator " + status.getNumber() + ": " + status);
            }
        }
        if(unServicedRequest != -1) {
            Request request = activeRequests.get(unServicedRequest);
            Iterator<ElevatorStatus> iterator = elevatorStatuses.iterator();
            int leastDistance = FloorStart.NUM_FLOORS;
            ElevatorStatus closestElevatorStatus = null;
            while (iterator.hasNext()) {
                ElevatorStatus status = iterator.next();
                int distance = Math.abs(status.getCurrentFloor() - request.getSourceFloor());
                if (distance < leastDistance){
                    closestElevatorStatus = status;
                    leastDistance = distance;
                }
            }
            assignToElevator(closestElevatorStatus, request);
            unServicedRequest = -1;
        }
    }

    private void assignToElevator(ElevatorStatus elevatorStatus, Request request) throws RemoteException{
        elevatorRequests.get(elevatorStatus.getNumber()-1).add(new RequestPickedUpPair(request, false));
        System.out.println("Assigned Request: " + request + " to Elevator " + elevatorStatus.getNumber());
    }

    private void notifyFloorArrived(int floorNumber) throws RemoteException{
        toFloors.get(floorNumber-1).put(true);
    }

    private void commandLogic(ElevatorStatus elevatorStatus, RequestPickedUpPair requestPair) throws RemoteException{
        Request request = requestPair.getRequest();
        Elevator.ElevatorState state;
        Elevator.ElevatorMovement movement;
        int requestFloor;
        if (requestPair.isPickedUp()){
            requestFloor = request.getDestinationFloor();
        }
        else{
            requestFloor = request.getSourceFloor();
        }
        if(elevatorStatus.getCurrentFloor() > requestFloor){
            state = Elevator.ElevatorState.MOVING;
            movement = Elevator.ElevatorMovement.DOWN;
        }
        else if(elevatorStatus.getCurrentFloor() < requestFloor){
            state = Elevator.ElevatorState.MOVING;
            movement = Elevator.ElevatorMovement.UP;
        }
        else{
            state = Elevator.ElevatorState.DOORS_OPEN;
            movement = Elevator.ElevatorMovement.STOP;
            notifyFloorArrived(requestFloor);
            if(requestPair.isPickedUp()){
                elevatorRequests.get(elevatorStatus.getNumber()-1).remove(0);
                activeRequests.remove(request);
            }
            else{
                requestPair.setPickedUp(true);
            }
        }
        Command command = new Command(state, movement);
        toElevators.get(elevatorStatus.getNumber()-1).put(command);
        System.out.println("Sent Command: " + command + " to Elevator " + elevatorStatus.getNumber());
    }

    public void commandElevators() throws RemoteException{
        int elevatorNumber = 1;
        for(SharedDataInterface<Command> commands:toElevators){
            if(commands.size() == 0 && !elevatorRequests.get(elevatorNumber-1).isEmpty()){
                commandSpecificElevator(elevatorNumber);
            }
            elevatorNumber++;
        }
    }

    private void commandSpecificElevator(int elevatorNumber) throws RemoteException{
        RequestPickedUpPair requestPickedUp = elevatorRequests.get(elevatorNumber-1).get(0);
        //System.out.println(requestPickedUp.getRequest());
        commandLogic(elevatorStatuses.get(elevatorNumber-1), requestPickedUp);
    }

    public void setCurrentState(SchedulerState state){
        currentState = state;
        System.out.println("Scheduler state: " + state);
    }

    @Override
    public void run() {
        while(true){
            try {
                getRequest();
                selectElevator();
                commandElevators();
                Thread.sleep(100);
            } catch (RemoteException | InterruptedException e){
                Error.handleError(e);
            }
        }
    }

    public static void main(String[] args) {
        try{
            LocateRegistry.createRegistry(1099);

            MessageBuffer<Request> floorsIn = new MessageBuffer<>();
            Naming.rebind(FloorStart.FLOOR_RMI_TO_SCHEDULER, floorsIn);

            MessageBuffer<ElevatorStatus> elevatorsIn = new MessageBuffer<>();
            Naming.rebind(ElevatorStart.ELEVATOR_RMI_TO_SCHEDULER, elevatorsIn);

            ArrayList<SharedDataInterface<Boolean>> floorsOut = new ArrayList<>();
            for(int i = 0; i < FloorStart.NUM_FLOORS; i++){
                MessageBuffer<Boolean> floorOut = new MessageBuffer<>();
                Naming.rebind(String.format("rmi://localhost/Floor%dFromScheduler", i + 1), floorOut);
                floorsOut.add(floorOut);
            }

            ArrayList<SharedDataInterface<Command>> elevatorsOut = new ArrayList<>();
            for(int i = 0; i < ElevatorStart.NUM_ELEVATORS; i++){
                MessageBuffer<Command> elevatorOut = new MessageBuffer<>();
                Naming.rebind(String.format("rmi://localhost/Elevator%dFromScheduler", i + 1), elevatorOut);
                elevatorsOut.add(elevatorOut);
            }

            Scheduler s = new Scheduler(floorsIn, floorsOut, elevatorsIn, elevatorsOut);
            Thread schedulerThread = new Thread(s, "Scheduler");
            schedulerThread.start();
        } catch (RemoteException | MalformedURLException e) {
            Error.handleError(e);
        }
    }
}
