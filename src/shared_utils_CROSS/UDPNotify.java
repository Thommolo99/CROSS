package shared_utils_CROSS;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class UDPNotify {
    private String notification;
    private List<ProcessedOrderEntry> trades;

    public UDPNotify(String notification) {
        this.notification = notification;
        this.trades = new ArrayList<>();
    }

    public String getNotification() {
        return notification;
    }

    public void setNotification() {
        this.notification = "closedTrades";
    }

    public List<ProcessedOrderEntry> getTrades() {
        return trades;
    }

    public void setTrades(List<ProcessedOrderEntry> trades) {
        this.trades = trades;
    }
    
    public void addTrade(ProcessedOrderEntry trade) {
        if (trade != null) {
            trades.add(trade);
        }
    }

    public void send(String ipAddress, int port) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        InetAddress address = InetAddress.getByName(ipAddress);

        Gson gson = new GsonBuilder().create();
        String json = gson.toJson(this);

        byte[] data = json.getBytes();
        DatagramPacket packet = new DatagramPacket(data, data.length, address, port);

        socket.send(packet);
        socket.close();
    }
}

