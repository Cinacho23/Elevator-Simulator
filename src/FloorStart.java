import java.io.File;
import java.rmi.Naming;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Scanner;

public class FloorStart {

    public static final int NUM_FLOORS = 22;

    public static void main(String[] args) {
       ArrayList<String> inputs = new ArrayList<>();

        try {
            File file = new File("src/TestInput.txt");
            Scanner sc = new Scanner(file);

            while(sc.hasNextLine()){
                inputs.add(sc.nextLine());
            }
        } catch (Exception e){
            e.printStackTrace();
        }

        // Create the floors
        Floor[] floors = new Floor[NUM_FLOORS];
        for(int i = 0; i < NUM_FLOORS; i++){
            try{
                SharedDataInterface<Request> floorRead = (SharedDataInterface<Request>) Naming.lookup("rmi://localhost/Floor" + (i + 1) + "ReadRequest");
                SharedDataInterface<Request> floorWrite = (SharedDataInterface<Request>) Naming.lookup("rmi://localhost/Floor" + (i + 1) + "WriteRequest");
                floors[i] = new Floor(floorRead, floorWrite, i);
            } catch(Exception e){
                e.printStackTrace();
            }


            Thread floorThread = new Thread(floors[i], "Floor " + i);

            floorThread.start();
            System.out.println("Floor " + i + " running");
            try{
                Thread.sleep(100);
            } catch(Exception e){}

        }

        System.out.println("All floors created");

        LocalTime clock = LocalTime.parse("00:00:00.0");
        //start the clock
        while(true){
            for(String input : inputs){
                LocalTime requestTime = LocalTime.parse(input.substring(0,10));
                if(clock.equals(requestTime)){ // check if the time equals the request time
                    String floor = input.substring(11,12);
                    for(int i = 0; i < NUM_FLOORS; i++){
                        if(Integer.parseInt(floor) == floors[i].getFloorNum()){ // checks the requests pickup floor with each floor
                            floors[i].addInput(input);
                            System.out.println("Floor: " + floors[i].getFloorNum() + " received input: " + input);
                        }
                    }
                }
            }

            //pass the time by 1 second
            clock = clock.plusSeconds(1);
            try{
                Thread.sleep(1000);
            } catch (Exception e){}
        }
    }
}
