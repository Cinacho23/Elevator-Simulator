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
            int button = Integer.parseInt(data[2]);

            // create and return a request using the parsed values
            // TODO: figure out request format, currently using placeholder
            return new Request(time, id, 1, true, 1);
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
            // Convert string inputs before anything else
            // temp print statement to check that the requests are created properly
            System.out.println("id: " + StrToReq(inputs[i]).getId());

            // TODO: either store or immediately put into request buffer
        }
    }
}
