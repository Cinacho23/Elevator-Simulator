import java.util.Date;

class Scheduler implements Runnable {
    private final RequestsBuffer floorRead;
    private final RequestsBuffer floorWrite;
    private final RequestsBuffer elevatorRead;
    private final RequestsBuffer elevatorWrite;

    public Scheduler(RequestsBuffer floorWrite, RequestsBuffer floorRead, RequestsBuffer elevatorRead, RequestsBuffer elevatorWrite){
        this.floorRead = floorRead;
        this.floorWrite = floorWrite;
        this.elevatorRead = elevatorRead;
        this.elevatorWrite = elevatorWrite;
    }

    public void run(){
        while(true){
            Request floorInputRequest = floorRead.get();
            if (floorInputRequest.getTime().equals(new Date(0))){ // just some indication from the floor that the end of the text file has been reached, not exactly sure what that's gonna look like yet
                System.out.println("end detected");
                break;
            }
            elevatorRead.put(floorInputRequest);
            Request elevatorOutputRequest = elevatorWrite.get();
            floorWrite.put(elevatorOutputRequest);
        }
    }
}
