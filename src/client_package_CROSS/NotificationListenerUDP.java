package client_package_CROSS;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;

public class NotificationListenerUDP extends Thread {	//thread che resta in ascolto su socket UDP, stessa porta della connessione TCP con il server
    private int port;
    private boolean running;
    private DatagramSocket socket;

    public NotificationListenerUDP(int port) {
        this.port = port;
        this.running = true;
        this.socket = null;
    }

    public void stopListener() {
        running = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        this.interrupt();
    }

    @Override
    public void run() {
        System.out.println("Starting UDP listening on port " + port);
        try {
            socket = new DatagramSocket(port);
            byte[] buffer = new byte[1024];
            while (running) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    String message = new String(packet.getData(), 0, packet.getLength());
                    if (message.contains("timeout")) {	//distinzione tra timeaut e trades evaquati
                    	  System.out.println("\nConection closed by server: timeout");
                    	  System.exit(-1);
                    }
                    System.out.println("\nNew message from server: " + message);
                } catch (Exception e) {
                    if (running) {
                    	 e.printStackTrace();
                    }
                }
            }
        } catch (SocketException e) {
        	 e.printStackTrace();
        } finally {
            if (socket != null) socket.close();
        }

    }
}

