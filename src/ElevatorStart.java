import java.rmi.Naming;

public class ElevatorStart {
    public static final int NUM_ELEVATORS = 4;


    public static void main(String[] args)
    {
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

/*
// Dynamically create Elevators. Send null packet once finished
        int n = NUM_ELEVATORS;
        Elevator[] elevators = new Elevator[n];
        for (int i = 0; i < n; i++)
        {
            try {
                SharedDataInterface<Request> elevatorReadRequest = (SharedDataInterface<Request>) Naming.lookup("rmi://localhost/Elevator" + (i + 1) + "ReadRequest");
                SharedDataInterface<Request> elevatorWriteRequest = (SharedDataInterface<Request>) Naming.lookup("rmi://localhost/Elevator" + (i + 1) + "WriteRequest");
                SharedDataInterface<Notification> elevatorReadNotify = (SharedDataInterface<Notification>) Naming.lookup("rmi://localhost/Elevator" + (i + 1) + "ReadNotify");
                SharedDataInterface<Notification> elevatorWriteNotify = (SharedDataInterface<Notification>) Naming.lookup("rmi://localhost/Elevator" + (i + 1) + "WriteNotify");
                elevators[i] = new Elevator(elevatorReadRequest, elevatorWriteRequest, elevatorReadNotify, elevatorWriteNotify,i+1);
                Thread elevatorThread = new Thread(elevators[i], "Elevator " + (i+1));
                elevatorThread.start();
                System.out.println("Elevator "+ (i+1) + " created");
            } catch(Exception e){
                e.printStackTrace();
            }

            try{
                Thread.sleep(1000); // pause for a second to allow the thread to connect
            }catch (Exception e){}
        }

        elevators[0].sendNullPacket(); // signal end of floor creation
*/
