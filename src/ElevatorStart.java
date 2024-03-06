package src;

public class ElevatorStart {



    public static void main(String[] args)
    {

        // Dynamically create Elevators. Send null packet once finished
        int n = 4; // TODO: get from args
        Elevator[] elevators = new Elevator[n];
        for (int i = 0; i < n; i++)
        {
            elevators[i] = new Elevator(i+1);
            Thread elevatorThread = new Thread(elevators[i], "Elevator " + (i+1));
            elevatorThread.start();
            System.out.println("Elevator "+ (i+1) + " created");

            try{
                Thread.sleep(1000); // pause for a second to allow the thread to connect
            }catch (Exception e){}
        }

        elevators[0].sendNullPacket(); // signal end of floor creation
    }

}
