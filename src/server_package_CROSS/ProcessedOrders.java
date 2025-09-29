package server_package_CROSS;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import shared_utils_CROSS.ProcessedOrderEntry;
import shared_utils_CROSS.TCPResponse;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ProcessedOrders {
	
    private ArrayList<ProcessedOrderEntry> trades;  

    public ProcessedOrders() {
        this.trades = new ArrayList<>();
    }

    public ArrayList<ProcessedOrderEntry> getTrades() {
        return trades;
    }

    public void setTrades(ArrayList<ProcessedOrderEntry> trades) {
        this.trades = trades;
    }

    public int loadFromJsonFile(String filePath) {
    	int ID = 0;
        Gson gson = new Gson();
        try (FileReader reader = new FileReader(filePath)) {
            ProcessedOrders processedOrders = gson.fromJson(reader, ProcessedOrders.class);

            if (processedOrders != null && processedOrders.getTrades() != null) {
                for (ProcessedOrderEntry entry : processedOrders.getTrades()) {
                	if (entry != null) {
                		trades.add(entry);
                		if (entry.getOrderId()>ID) ID = entry.getOrderId();
                	}
                }
            } else {
                System.out.println("Cannot load info from json file.");
            }
        } catch (IOException e) {
        	System.exit(-1);
        }
        return ID;
    }

    public void printTrades() {
        for (ProcessedOrderEntry entry : trades) {
            System.out.println("Order ID: " + entry.getOrderId() +
                               ", Type: " + entry.getType() +
                               ", OrderType: " + entry.getOrderType() +
                               ", Size: " + entry.getSize() +
                               ", Price: " + entry.getPrice() +
                               ", Timestamp: " + entry.getTimestamp());
        }
    }

    public void saveToJsonFile(String filePath) {
    	Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(filePath)) {
            gson.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addProcessedOrderEntry (ProcessedOrderEntry newOrder) {
        this.trades.add(newOrder);
    }
    
    public TCPResponse getPriceHistory(long requestTimestamp) {
        TCPResponse res = new TCPResponse();

        List<ProcessedOrderEntry> ordersInMonth = new ArrayList<>();

        for (ProcessedOrderEntry order : trades) {
        	if ( (order.getTimestamp() >= requestTimestamp) && (order.getTimestamp() <= requestTimestamp + 2592000)){
        		ordersInMonth.add(order);
        	}
            
        }
        
        long openingPrice = ordersInMonth.get(0).getPrice();
        long closingPrice = ordersInMonth.get(ordersInMonth.size() - 1).getPrice();
        long maxPrice = 0;
        long minPrice = Long.MAX_VALUE;

        for (ProcessedOrderEntry entry : ordersInMonth) {
            long price = entry.getPrice();
            if (price > maxPrice) {
                maxPrice = price;
            }
            if (price < minPrice) {
                minPrice = price;
            }
        }
        if (minPrice == Long.MAX_VALUE) {
            minPrice = 0; 
        }
        
        res.configPriceHistoryMessage(openingPrice,closingPrice,maxPrice,minPrice);
        return res;
    }
}



