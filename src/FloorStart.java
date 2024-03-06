import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;
public class FloorStart{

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
        int n = 5; // TODO: get from args
        Floor[] floors = new Floor[n];
        for (int i = 0; i < n; i++)
        {
            floors[i] = new Floor(i);
            Thread floorThread = new Thread(floors[i], "Floor " + i);
            floorThread.start();
            System.out.println("Floor " + i + " created");

            try{
                Thread.sleep(1000); // pause for a second to allow the thread to connect
            }catch (Exception e){}
        }

        System.out.println("Sending null packet");
        floors[0].sendNullPacket(); // signal end of floor creation

        // each floor receives their respective input
        for(Floor f: floors) {
            for (String i : inputs) {
                String floor = i.substring(11, 12);
                if(Integer.parseInt(floor) == f.getFloorNum()){
                    f.addInput(i);
                    System.out.println("Floor: " + f.getFloorNum() + " received input: " + i);
                }
            }
        }

    }

}