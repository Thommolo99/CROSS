package server_package_CROSS;

import shared_utils_CROSS.TypeOfRequest;

public class StopOrderEntry {	//rappresenta un ordine di tipo operazione stop.
	private int ID;
    private TypeOfRequest type;
    private String username;
    private long timestamp;
    private long price;
    private long size;
    

    public StopOrderEntry(TypeOfRequest type, String username,long timestamp, long price, long size, int Id) {
        this.type = type;
        this.username = username;
        this.timestamp = timestamp;
        this.price = price;
        this.size = size;
        this.ID = Id;
    }

    public TypeOfRequest getType() {
        return type;
    }

    public void setType(TypeOfRequest type) {
        this.type = type;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }


    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }
    
    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }
    
   

}
