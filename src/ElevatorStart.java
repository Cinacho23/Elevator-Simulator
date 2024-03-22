import java.rmi.Naming;

public class ElevatorStart {
    public static final int NUM_ELEVATORS = 1;


    public static void main(String[] args)
    {

        // Dynamically create Elevators. Send null packet once finished
        int n = NUM_ELEVATORS;
        Elevator[] elevators = new Elevator[n];
        for (int i = 0; i < n; i++)
        {
            try {
                SharedDataInterface<Notification> notifyIn = (SharedDataInterface<Notification>) Naming.lookup("rmi://localhost/SchedulerToElevator"+(i+1));
                SharedDataInterface<Notification> notifyOut = (SharedDataInterface<Notification>) Naming.lookup("rmi://localhost/ElevatorToScheduler");
                elevators[i] = new Elevator(i+1, notifyIn, notifyOut);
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

//        elevators[0].sendNullPacket(); // signal end of floor creation
    }

}
