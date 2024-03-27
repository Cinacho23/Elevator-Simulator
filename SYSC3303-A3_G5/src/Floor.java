import java.rmi.RemoteException;
import java.time.LocalTime;
import java.util.ArrayList;

public class Floor implements Runnable{
    private final int number;
    private final ArrayList<Request> requests; // assumed to be in sorted order of lowest time to greatest
    private final SharedDataInterface<Request> toScheduler;
    private final SharedDataInterface<Boolean> fromScheduler;

    public Floor(int number, ArrayList<Request> requests, SharedDataInterface<Request> toScheduler, SharedDataInterface<Boolean> fromScheduler){
        this.number = number;
        this.requests = requests;
        this.toScheduler = toScheduler;
        this.fromScheduler = fromScheduler;
    }
    @Override
    public void run(){
        while(true){
            if(!requests.isEmpty()){
                if((requests.get(0).getTime() <= LocalTime.now().toSecondOfDay() - FloorStart.FLOOR_START_TIME.toSecondOfDay())){
                    putInToScheduler(requests.remove(0));
                }
            }
            boolean msgFromScheduler = getFromScheduler();
            if (msgFromScheduler){
                System.out.printf("Floor %d - someone arrived!\n", number);
            }
            try{
                Thread.sleep(1000);
            }catch (InterruptedException e){
                Error.handleError(e);
            }
        }
    }

    private void putInToScheduler(Request request) {
        try{
            toScheduler.put(request);
        } catch (RemoteException e){
            Error.handleError(e);
        }
    }
    private boolean getFromScheduler(){
        try{
            Boolean msgFromScheduler = fromScheduler.remove();
            if(msgFromScheduler ==null){
                return false;
            }
            return msgFromScheduler;
        } catch(RemoteException e){
            Error.handleError(e);
        }
        return false;
    }
}
