import java.rmi.RemoteException;

public class FakeSharedDataInterfaceBoolean implements SharedDataInterface<Boolean> {
    private Boolean message = null;

    @Override
    public Boolean remove() {
        Boolean temp = message;
        message = null;
        return temp;
    }

    @Override
    public void put(Boolean message) {
        this.message = message;
    }

    @Override
    public Boolean get(int index) throws RemoteException {
        return null;
    }

    @Override
    public void remove(Boolean message) throws RemoteException {

    }

    @Override
    public int size() throws RemoteException {
        return 0;
    }


}
