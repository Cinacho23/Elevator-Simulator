import java.rmi.RemoteException;

public class Elevator implements Runnable{
    private final int number;
    private int currentFloor;
    private ElevatorState currentState = ElevatorState.IDLE;
    private ElevatorMovement currentDirection = ElevatorMovement.STOP;
    private ElevatorStatus currentStatus;
    private final SharedDataInterface<ElevatorStatus> toScheduler;
    private final SharedDataInterface<Command> fromScheduler;
    private boolean printedIdle = false;
    public enum ElevatorState{
        IDLE(1000),
        DOORS_OPEN(10900),
        MOVING(8627);

        private final int sleepTime;
         ElevatorState(int sleepTime){
             this.sleepTime = sleepTime;
         }
         public int getSleepTime(){
             return sleepTime;
         }
    }
    public enum ElevatorMovement{
        UP,
        DOWN,
        STOP
    }
    public Elevator(int number, SharedDataInterface<ElevatorStatus> toScheduler, SharedDataInterface<Command> fromScheduler){
        this.number = number;
        currentFloor = 1;
        this.toScheduler = toScheduler;
        this.fromScheduler = fromScheduler;
        currentStatus = new ElevatorStatus(number, currentFloor, currentState, currentDirection);
    }

    public Command getCommand() throws RemoteException {
        return fromScheduler.remove();
    }

    public void respondToCommand(Command command){
        if (command != null) {
            System.out.println("Elevator " + number + " got Command: " + command);
            setCurrentState(command.getState());
            currentDirection = command.getMovement();
            if (currentState.equals(ElevatorState.DOORS_OPEN)) {
                System.out.println("Elevator " + number + " state: DOORS_OPEN at floor " + currentFloor);
            } else if (currentState.equals(ElevatorState.IDLE)) {
                if (!printedIdle) {
                    System.out.println("Elevator " + number + " state: IDLE");
                    printedIdle = true;
                }
            } else {
                System.out.printf("Elevator %d, state %s, direction %s, current floor %d\n", number, currentState, currentDirection, currentFloor);
            }
        }
        else{
            setCurrentState(ElevatorState.IDLE);
        }
    }

    public void applyMovement(){
        if(!currentDirection.equals(ElevatorMovement.STOP)){
            //printedIdle = false;
            if(currentDirection.equals(ElevatorMovement.UP)){
                currentFloor++;
            }
            else{
                currentFloor--;
            }
        }
    }

    public void sendStatus() throws RemoteException{
        try{
            synchronized (toScheduler) {
                toScheduler.remove(currentStatus);
                currentStatus = new ElevatorStatus(number, currentFloor, currentState, currentDirection);
                toScheduler.put(currentStatus);
            }
        } catch (RemoteException e){
            Error.handleError(e);
        }
    }

    public void setCurrentState(ElevatorState state){
        currentState = state;
        if (!printedIdle){
            System.out.println("Elevator " + number + " state: " + state);
            printedIdle = true;
        }
    }

    @Override
    public void run(){
        while (true){
            try{
                Command command = getCommand();
                respondToCommand(command);
                applyMovement();
                sendStatus();
                Thread.sleep(currentState.getSleepTime());
            } catch (RemoteException | InterruptedException e){
                Error.handleError(e);
            }
        }
    }
}
