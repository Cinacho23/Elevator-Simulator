import java.util.Date;

public class Floor implements Runnable{
    private String[] inputs;
    public Floor(String[] in)
    {
        this.inputs = in;
    }

    // This function converts a string input into a new Request class
    private Request StrToReq(String in)
    {
        // turn the string into separate values
        String[] data = in.split(" ");

        try
        {
            Date time = new Date(Integer.parseInt(data[0]));
            int id = Integer.parseInt(data[1]);
            boolean isFloor = Integer.parseInt(data[2]) == 1; // input as 1 for floor, 0 or anything else for elevator SUBJECT TO CHANGE
            int button = Integer.parseInt(data[3]); // if we have a floor, 0 = down, 1 = up

            // create and return a request using the parsed values
            return new Request(time, id, isFloor, button);
        }
        catch(Exception e)
        {
            System.out.println("Input Error, check input file");
            System.exit(1);
        }

        // Should not reach this point, including for compiler
        System.out.println("Strange input found");
        return null;
    }
    public void run()
    {
        System.out.println(inputs.length);
        for (int i = 0; i < inputs.length; i++)
        {
            Request req = StrToReq(inputs[i]); // should put in request buffer

            // Convert string inputs before anything else
            // temp print statement to check that the requests are created properly
            System.out.printf("Input received with Time: %s, id: %d, isFloor: %s, button: %d\n",
                    req.getTime(), req.getId(), req.isFloor(), req.getButton());


            // TODO: either store or immediately put into request buffer
        }
    }
}
