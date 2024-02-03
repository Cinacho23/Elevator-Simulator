
import java.util.Arrays;
import java.util.Date;

public class Floor implements Runnable{
    private String[] inputs;
    private RequestBuffer readBuffer;
    private RequestBuffer writeBuffer;
  
    public Floor(RequestBuffer readBuffer, RequestBuffer writeBuffer)
    {
        this.readBuffer = readBuffer;
        this.writeBuffer = writeBuffer;
    }

    //Set inputs
    public void setInputs(String[] inputs){
        this.inputs = inputs;
    }

    // This function converts a string input into a new Request object
    private Request StrToReq(String in)
    {
        // turn the string into separate values
        String[] data = in.split(" ");

        try
        {
            Date time = new Date(Integer.parseInt(data[0]));
            int id = Integer.parseInt(data[1]);
            int button = Integer.parseInt(data[2]);
            int requestedFloor = Integer.parseInt(data[3]);

            // create and return a request using the parsed values
            // TODO: figure out request format, currently using placeholder
            return new Request(time, id, button, requestedFloor);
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
                writeBuffer.put(request);
            }
        } else {
            System.out.println("No inputs received");
        }
        //Continuously check for input that is sent from Scheduler
        while(true) {
            //Retrieve request from Scheduler
            Request response = readBuffer.get();
            //Only testing for communication between threads
            //Show that the program can pass the data back and forth
            if(response != null){
                System.out.println("Scheduler Request: " + response);
            }

            try {
                //delay between iterations
                Thread.sleep(1000);
            } catch (InterruptedException e) {}
        }
    }
}
