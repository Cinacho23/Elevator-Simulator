import java.io.File;
import java.rmi.Naming;
import java.time.LocalTime;
import java.util.Scanner;
import java.util.ArrayList;
public class FloorStart{

    public static final int NUM_FLOORS = 22;

    public static void main(String[] args)
    {
        ArrayList<String> inputs = new ArrayList<>();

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
            e.printStackTrace();
        }

        // Create the floors
        Floor[] floors = new Floor[NUM_FLOORS];
        for(int i = 0; i < NUM_FLOORS; i++){
            ArrayList<String> floorInputs = new ArrayList<>(); // temporary hold of floor[i] inputs
            for(String input : inputs){
                String floor = input.substring(11,12);
                if(Integer.parseInt(floor) == i){
                    floorInputs.add(input);
                    System.out.println("Input added to Floor " + i);
                }
            }
            try{
                SharedDataInterface<Request> floorRead = (SharedDataInterface<Request>) Naming.lookup("rmi://localhost/Floor" + (i + 1) + "ReadRequest");
                SharedDataInterface<Request> floorWrite = (SharedDataInterface<Request>) Naming.lookup("rmi://localhost/Floor" + (i + 1) + "WriteRequest");
                floors[i] = new Floor(floorRead, floorWrite, i, LocalTime.parse("00:00:00.0"), floorInputs); // passes through the temp floor[i] inputs
            } catch(Exception e){
                e.printStackTrace();
            }


            Thread floorThread = new Thread(floors[i], "Floor " + i);

            floorThread.start();
            System.out.println("Floor " + i + " running");

        }
         System.out.println("All floors created");

        LocalTime clock = LocalTime.parse("00:00:00.0");
        //start the clock
//        while(true){
//            for(String input : inputs){
//                LocalTime requestTime = LocalTime.parse(input.substring(0,10));
//                if(clock.equals(requestTime)){ // check if the time equals the request time
//                    String floor = input.substring(11,12);
//                    for(int i = 0; i < NUM_FLOORS; i++){
//                        if(Integer.parseInt(floor) == floors[i].getFloorNum()){ // checks the requests pickup floor with each floor
//                            floors[i].addInput(input);
//                            System.out.println("Floor: " + floors[i].getFloorNum() + " received input: " + input);
//                        }
//                    }
//                }
//            }
//
//            //pass the time by 1 second
//            clock = clock.plusSeconds(1);
//            try{
//                Thread.sleep(1000);
//            } catch (Exception e){}
//        }
    }

}



        // old version
/*        int n = NUM_FLOORS;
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



        }*/
