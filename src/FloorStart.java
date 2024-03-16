import java.io.File;
import java.rmi.Naming;
import java.util.Scanner;
import java.util.ArrayList;
public class FloorStart{

    public static final int NUM_FLOORS = 5;

    public static void main(String[] args)
    {
        ArrayList<String> inputs = new ArrayList<String>();

        // setup request information before running the Floor threads
        try
        {
            File file = new File("src/TestInput.txt"); // TODO: receive from args
            Scanner sc = new Scanner(file);

            while (sc.hasNextLine())
            {
                inputs.add(sc.nextLine());
            }
        }
        catch(Exception e)
        {
//            System.out.println("File not found");
//            System.exit(1);
        }


        // Dynamically create floors. Send null packet once finished
        int n = NUM_FLOORS;
        Floor[] floors = new Floor[n];
        for (int i = 0; i < n; i++)
        {
            try{
                SharedDataInterface<Request> floorRead = (SharedDataInterface<Request>) Naming.lookup("rmi://localhost/Floor" + (i + 1) + "ReadRequest");
                SharedDataInterface<Request> floorWrite = (SharedDataInterface<Request>) Naming.lookup("rmi://localhost/Floor" + (i + 1) + "WriteRequest");
                floors[i] = new Floor(floorRead, floorWrite,i + 1);
            } catch(Exception e){e.printStackTrace();}
            // each floor receives their respective input
            for (String input : inputs) {
                String floor = input.substring(11, 12);
                if (Integer.parseInt(floor) == floors[i].getFloorNum()) {
                    floors[i].addInput(input);
                    System.out.println("Floor: " + floors[i].getFloorNum() + " received input: " + input);
                }
            }


        }

        // floor threads need to be started AFTER input set, otherwise it won't read the input for some reason.
        for(int i = 0; i < n; i++){
            Thread floorThread = new Thread(floors[i], "Floor " + i);

            floorThread.start();
            System.out.println("Floor " + i + " created");
            try{
                Thread.sleep(1000); // pause for a second to allow the thread to connect
            } catch(Exception e){}
        }
        // last thread should have special name to indicate it is the last floor to confirm
        // then last floor will send a special packet to scheduler

        System.out.println("Sending null packet");
        floors[0].sendNullPacket(); // signal end of floor creation

    }

}