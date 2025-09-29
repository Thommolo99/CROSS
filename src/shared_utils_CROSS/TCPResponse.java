package shared_utils_CROSS;

import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.Expose;

public class TCPResponse {
    @Expose
    private Map<String, Object> values;

    public TCPResponse() {
        this.values = new HashMap<>();
    }

    public void SendMessage(PrintWriter writer) {
        if (writer == null) {
            System.out.print("Error in SendMessage using Writer: Writer is null\n");
            return;
        }

        try {
            Gson gson = new GsonBuilder()
                .excludeFieldsWithoutExposeAnnotation()
                .create();

            String json = gson.toJson(this);
            writer.println(json);
            System.out.println("Message sent: " + json);
        } catch (Exception e) {
            System.out.print("Error in SendMessage using Writer: ");
            e.printStackTrace();
        }

        this.values.put("code", null);
        this.values.put("message", null);
        this.values.put("orderId", null);
    }

    public Integer getOrderId() {
        return (Integer) this.values.get("orderId");
    }

    public void setOrderId(Integer id) {
        this.values.put("orderId", id);
    }

    public int getCode() {
        Object codeValue = this.values.get("code");
        if (codeValue instanceof Number) { 
            return ((Number) codeValue).intValue(); 
        }
        return -1; 
    }

    public void setCode(int code) {
        this.values.put("code", code);
    }

    public String getMessage() {
        return (String) this.values.get("message");
    }

    public void setMessage(String message) {
        this.values.put("message", message);
    }
    
    public void configPriceHistoryMessage(long openingPrice,long closingPrice,long maxPrice,long minPrice) {
        this.values.put("openingPrice", openingPrice);
        this.values.put("closingPrice", closingPrice);
        this.values.put("maxPrice", maxPrice);
        this.values.put("minPrice",minPrice);
    }
}