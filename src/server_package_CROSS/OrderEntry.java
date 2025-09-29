package server_package_CROSS;

import shared_utils_CROSS.ProcessedOrderEntry;

public class OrderEntry extends ProcessedOrderEntry{	//rappresenta un ordine non ancora processato
	String username;
	
	public OrderEntry(String username, int orderId, String operation, String type, long size, long price, long timestamp) {
		super( orderId, operation, type, size, price, timestamp);
        this.username = username;
    }
	
	public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

}
