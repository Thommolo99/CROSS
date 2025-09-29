package shared_utils_CROSS;

public class ProcessedOrderEntry {

    protected int orderId;
    protected String type;
    protected String orderType;
    protected long size;
    protected long price;
    protected long timestamp; // formato epoch time (millisecondi)
   

    public ProcessedOrderEntry(int orderId, String operation, String type, long size, long price, long timestamp) {
        this.orderId = orderId;
        this.type = type;
        this.orderType = operation;
        this.size = size;
        this.price = price;
        this.timestamp = timestamp;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int id) {
        this.orderId = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    
    @Override
    public String toString() {
        return "Order ID: " + orderId + ", Username: " + ", Type: " + type + ", OrderType: " + orderType + ", Size: " + size + ", Price: " + price + ", Timestamp: " + timestamp;
    }

}
