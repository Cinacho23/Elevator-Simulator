import java.io.File;
import java.util.Scanner;
import java.util.ArrayList;


public class SystemStart {
    public static void main(String[] args)
    {
        // TODO: create all the threads
        File file = new File(args[0]);
        ArrayList<String> inputs = new ArrayList<String>();

        // setup request information before running the threads
        try
        {
            Scanner sc = new Scanner(file);

            while (sc.hasNextLine())
            {
                inputs.add(sc.nextLine());
            }
        }
        catch(Exception e)
        {
            System.out.println("File not found");
            System.exit(1);
        }
        String[] arrInput = inputs.toArray(new String[0]);
        Thread floor = new Thread(new Floor (arrInput), "floor");
        floor.start();
    }
}
