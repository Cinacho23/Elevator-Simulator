
import java.util.Arrays;
import java.util.Date;

public class Floor implements Runnable{
  
    private String[] inputs;
    private RequestBuffer requestBuffer;
  
    public Floor(String[] in, RequestBuffer requestBuffer)
    {
        this.inputs = in;
        this.requestBuffer = requestBuffer;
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

    @Override
    public void run()
    {
        //Check if inputs are not null
        if(inputs != null) {
            //Output number of inputs
            System.out.println(inputs.length);
            //Output inputs in readable format
            System.out.println("Received inputs: " + Arrays.toString(inputs));
            //Parse through inputs
            for (String input : inputs) {
                //Convert input to Request
                Request request = StrToReq(input);
                //Add request to RequestBuffer
                requestBuffer.put(request);
            }
        } else {
            System.out.println("No inputs received");
        }
    }
}
