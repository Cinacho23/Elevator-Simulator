import java.rmi.Naming;

public class ElevatorStart {
    public static final int NUM_ELEVATORS = 4;

    public static void main(String[] args) {
        Elevator[] elevators = new Elevator[NUM_ELEVATORS];
        for(int i = 0; i< NUM_ELEVATORS; i++){
            try{
                SharedDataInterface<Notification> elevatorReadRequest = (SharedDataInterface<Notification>) Naming.lookup("rmi://localhost/Elevator" + (i + 1) + "ReadRequest");
                SharedDataInterface<Notification> elevatorWriteRequest = (SharedDataInterface<Notification>) Naming.lookup("rmi://localhost/Elevator" + (i + 1) + "WriteRequest");
                elevators[i] = new Elevator(elevatorReadRequest, elevatorWriteRequest,i+1);
                Thread elevatorThread = new Thread(elevators[i], "Elevator " + (i+1));
                elevatorThread.start();
                System.out.println("Elevator "+ (i+1) + " created");
            } catch(Exception e){
                e.printStackTrace();
            }
        }
    }
}
