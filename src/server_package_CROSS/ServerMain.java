package server_package_CROSS;


import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.net.*;
import java.io.*;


public class ServerMain {
	public final static int PORT = 1024;
	public final static String userFilePath = "src/server_package_CROSS/users.txt";
	public final static String orderBookFilePath = "src/server_package_CROSS/OrderBook.txt";
	public final static String processedOrdersPath = "src/server_package_CROSS/processedOrders.json";
	public static ServerSocket server;
	
	public static void main(String[] args) {
		InetAddress IP = null;
		
		UserRegistry userRegistry = new UserRegistry();
		OrderBook orderBook = new OrderBook(userRegistry);
        userRegistry.loadUserData(userFilePath);
        orderBook.loadLimitOrdersFromFile(orderBookFilePath);
        
        int coreCount = Runtime.getRuntime().availableProcessors();
        
		@SuppressWarnings("resource")
		ExecutorService service = new ThreadPoolExecutor(coreCount/2, coreCount*2, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(coreCount));
        
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {	//salvataggio delle info che devono essere persistenti alla chiusura del mainThread
        	orderBook.saveProcessedOrdersToFile(processedOrdersPath);
            userRegistry.saveUserData(userFilePath);
            orderBook.saveLimitOrdersToFile(orderBookFilePath);
            try {
            	service.shutdownNow();
                if (server != null && !server.isClosed()) {
                    server.close();
                }
            } catch (IOException ex) {
                System.err.println("Error while closing the server: " + ex.getMessage());
            }
        }));
		
		
		try {
			IP = InetAddress.getLocalHost();
		} catch (UnknownHostException ex) {
			System.out.println("Could not find this computer's address"); 
			System.exit(-1);
		}
		
		try {
			server = new ServerSocket(PORT,Integer.MAX_VALUE,IP);	//mainThread resta in ascolto sulla porta 1024
			System.out.println("server on!"); 
			while (true) {
				try{
					Socket connection = server.accept();
					RequestRunnable r = new RequestRunnable(connection,userRegistry,orderBook);
					service.execute(r);
				} catch (IOException ex) {}
			}
			
	    } catch (IOException ex) {
	    	System.err.println("Error while opening the server: " + ex.getMessage());
	    	System.exit(-1);
	    } 
		
		
		try {
	        if (server != null && !server.isClosed()) {
	            server.close();
	            System.out.println("Server closed.");
	        }
	    } catch (IOException ex) {
	        ex.printStackTrace();
	    }
	    userRegistry.saveUserData(userFilePath);
	    service.shutdownNow();
   }
}
