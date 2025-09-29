package server_package_CROSS;

import java.io.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;

import shared_utils_CROSS.ProcessedOrderEntry;
import shared_utils_CROSS.TCPResponse;
import shared_utils_CROSS.TypeOfRequest;
import shared_utils_CROSS.UDPNotify;

public class OrderBook {
    private ArrayList<OrderEntry> limitOrders;
    private ArrayList<OrderEntry> stopOrders;
    private UserRegistry registry;
    private long totalBidSize;
    private long totalAskSize;
    private long minBidPrice;
    private long maxAskPrice;
    private int ID;
    private ProcessedOrders processedOrders;

    public OrderBook(UserRegistry reg) {
    	limitOrders = new ArrayList<>();	
        stopOrders = new ArrayList<>();
        processedOrders = new ProcessedOrders();
        ID = processedOrders.loadFromJsonFile(ServerMain.processedOrdersPath);
        totalBidSize = 0;
        totalAskSize = 0;
        minBidPrice = 0;
        maxAskPrice = 0;
        registry = reg;
    }

    public synchronized void addLimitOrder(int id, String username, long timestamp, long price, long size, long total, TypeOfRequest type) {	//metodo per creare e aggiungere alla lista un limit order
        if (type == TypeOfRequest.ask) {
        	limitOrders.add(new OrderEntry(username,id,"limit","ask",size,price,timestamp));
            totalAskSize += size;
            if (price > maxAskPrice) {	//orderBook tiene traccia del prezzo massimo dei limit order di tipo ask per controllare quando uno stopOrder soddisfa la condizione per essere evaquato
                maxAskPrice = price;
            }
        } else {
        	limitOrders.add(new OrderEntry(username,id,"limit","bid",size,price,timestamp));
            totalBidSize += size;
            if (price < minBidPrice || minBidPrice == 0) {	//analogo a maxAskPrice
                minBidPrice = price;
            }
        }
        limitOrders.sort(Comparator.comparingLong(OrderEntry::getPrice)
                          .thenComparingLong(OrderEntry::getTimestamp));
        
    }

    public void loadLimitOrdersFromFile(String filePath) {	//legge righe da OrderBook.txt , le aggiunge come OrderEntry alla lista limitOrder tramite addLimitOrder
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean askSection = true;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    askSection = false;
                    continue;
                }
                String[] parts = line.split("\\s+");
                if (parts.length != 6) continue;

                int id = Integer.parseInt(parts[0]);
                if (id > ID) ID = id;
                String username = parts[1];
                long timestamp = Long.parseLong(parts[2]);
                long price = Long.parseLong(parts[3]);
                long size = Long.parseLong(parts[4]);
                long total = Long.parseLong(parts[5]);

                addLimitOrder(id, username, timestamp, price, size, total, askSection ? TypeOfRequest.ask : TypeOfRequest.bid);
            }
        } catch (Exception e) {
            System.err.println("Error loading file: " + e.getMessage());
        }
    }

    public void saveLimitOrdersToFile(String filePath) { //memorizza i limitOrders nel file OrderBook.txt per rendere tali informazioni persistenti.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            ArrayList<OrderEntry> askOrders = new ArrayList<>();
            ArrayList<OrderEntry> bidOrders = new ArrayList<>();

            for (OrderEntry entry : limitOrders) {	//contraddistingue e carica in strutture diverse i limi order di tipo ask e bid
                if (entry.getOrderType().equals("limit")) {
                    if (entry.getType().equals("ask")) {
                        askOrders.add(entry);
                    } else if (entry.getType().equals("bid")) {
                        bidOrders.add(entry);
                    }
                }
            }

            askOrders.sort(Comparator.comparingLong(OrderEntry::getPrice)	//ordina i limit order di tipo ask secondo il loro prezzo (crescente)
                    .thenComparingLong(OrderEntry::getTimestamp));

            bidOrders.sort(Comparator.comparingLong(OrderEntry::getPrice).reversed()	//analogo ma in ordine decrescente
                    .thenComparingLong(OrderEntry::getTimestamp));

            for (OrderEntry entry : askOrders) {
                writer.write(String.format("%d %s %d %d %d %d",
                        entry.getOrderId(),
                        entry.getUsername(),
                        entry.getTimestamp(),
                        entry.getPrice(),
                        entry.getSize(),
                        entry.getPrice() * entry.getSize()));
                writer.newLine();
            }

            writer.newLine();	// separa askOrder da bidOrder con una riga vuota, cosi che al prossimo caricamento da file possa distinguerli

            for (OrderEntry entry : bidOrders) {
                writer.write(String.format("%d %s %d %d %d %d",
                        entry.getOrderId(),
                        entry.getUsername(),
                        entry.getTimestamp(),
                        entry.getPrice(),
                        entry.getSize(),
                        entry.getPrice() * entry.getSize()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving file: " + e.getMessage());
        }
    }

    //limitOrder - stopOrder -marketOrder sono i metodi chiamati dai thread del server, configurano e restituiscono una TCPResponse da mandare all'utente come risposta, aggiornano gli arrayList stopOrders - limitOrders - processedOrders, maxAskPrice , minBidPrice, prossimo ID disponibile
    
    public synchronized TCPResponse limitOrder(TypeOfRequest type, String username, long timestamp, long price, long size) {	
        this.addLimitOrder(ID, username, timestamp, price, size, size, type);
        TCPResponse response = new TCPResponse();
        response.setOrderId(ID);
        ID++;
        checkStopOrders();
        return response;
    }

    public synchronized TCPResponse stopOrder(TypeOfRequest type, String username, long timestamp, long price, long size) {
    	OrderEntry newStopOrder = new OrderEntry(username, ID, "stop",type.toString() ,size, price, timestamp);
        stopOrders.add(newStopOrder);
        stopOrders.sort(Comparator.comparing(OrderEntry::getTimestamp));
        TCPResponse response = new TCPResponse();
        response.setOrderId(ID);
        ID++;
        checkStopOrders();
        return response;
    }

    public void checkStopOrders() {	//controlla se qualche stopOrder nella rispettiva ArrayList soddisfa la condizione per essere evaquato, metodo chiamato dopo l'inserimento di un limitOrder o l'esecuzione di un marketOrder
    	TCPResponse res;
        for (Iterator<OrderEntry> iterator = stopOrders.iterator(); iterator.hasNext();) {
        	OrderEntry stopOrder = iterator.next();
            if (stopOrder.getType() == "ask" && stopOrder.getPrice() <= minBidPrice) {
                iterator.remove();
                res = marketOrder(stopOrder.getUsername(), TypeOfRequest.ask, stopOrder.getSize(), Instant.now().getEpochSecond());
                if (res.getOrderId() != -1) evacuateOrder(stopOrder);
                break;
            } else if (stopOrder.getType() == "bid" && stopOrder.getPrice() >= maxAskPrice) {
                iterator.remove();
                res = marketOrder(stopOrder.getUsername(), TypeOfRequest.bid, stopOrder.getSize(), Instant.now().getEpochSecond());
                if (res.getOrderId() != -1) evacuateOrder(stopOrder);
                break;
            }
        }
    }

    public synchronized TCPResponse marketOrder(String username, TypeOfRequest type, long size, long timestamp) {
        long totalOrderPrice = 0;
        TCPResponse response = new TCPResponse();
        long remainingSize = size;
        
        if (type == TypeOfRequest.bid) {
            if (totalAskSize < size) {
                response.setOrderId(-1);
                return response;
            }
            while (remainingSize > 0 && !limitOrders.isEmpty()) {
                OrderEntry bestAsk = getBestAsk();
                if (bestAsk == null) break;
                if (bestAsk.getSize() <= remainingSize) {
                    totalOrderPrice += bestAsk.getPrice() * bestAsk.getSize() ;
                    remainingSize -= bestAsk.getSize();
                    totalAskSize -= bestAsk.getSize();
                    evacuateOrder(bestAsk);
                    limitOrders.remove(bestAsk);
                } else {
                    bestAsk.setSize(bestAsk.getSize() - remainingSize);
                    totalAskSize -= remainingSize;
                    totalOrderPrice += bestAsk.getPrice() * remainingSize;
                    remainingSize = 0;
                }
            }
        } else if (type == TypeOfRequest.ask) {
            if (totalBidSize < size) {
                response.setOrderId(-1);
                return response;
            }

            while (remainingSize > 0 && !limitOrders.isEmpty()) {
                OrderEntry bestBid = getBestBid();
                if (bestBid == null) break;

                if (bestBid.getSize() <= remainingSize) {
                    totalOrderPrice += totalOrderPrice += bestBid.getPrice() * bestBid.getSize() ;
                    remainingSize -= bestBid.getSize();
                    totalBidSize -= bestBid.getSize();
                    evacuateOrder(bestBid);
                    limitOrders.remove(bestBid);
                } else {
                    bestBid.setSize(bestBid.getSize() - remainingSize);
                    totalBidSize -= remainingSize;
                    totalOrderPrice += bestBid.getPrice() * remainingSize;
                    remainingSize = 0;
                }
            }
        }
        processedOrders.addProcessedOrderEntry(new ProcessedOrderEntry(ID, "market" , type.toString(), size, totalOrderPrice,  Instant.now().getEpochSecond()));
        response.setOrderId(ID);
        ID++;
        checkStopOrders();
        return response;
    }

    private OrderEntry getBestAsk() {
        for (OrderEntry entry : limitOrders) {
            if (entry.getType().equals("ask")) {
                return entry;
            }
        }
        return null;
    }

    private OrderEntry getBestBid() {
    	OrderEntry bestBidEntry = null;
        for (OrderEntry entry : limitOrders) {
            if (entry.getType().equals("bid")) {
                bestBidEntry = entry;;
            }
        }
        return bestBidEntry;
    }

    public void printOrderBook() {	//metodo di utilità in fase di test/debug
        System.out.println("Current Orders:");
        for (OrderEntry entry : limitOrders) {
            System.out.println(entry.toString());
        }
        System.out.println("Processed Orders:");
        processedOrders.printTrades();

        System.out.println("Total Bid Size: " + totalBidSize);
        System.out.println("Total Ask Size: " + totalAskSize);
    }

    public void evacuateOrder(OrderEntry entry) {	//aggiunge l'ordine alla lista degli ordini processati, poi se trova IP:Porta associati all'utente di tale ordine, prova a mandargli notifica UDP closedTrades
    	OrderEntry order = null;
        Iterator<OrderEntry> iterator; 
        if (entry.getOrderType() == "limit") {
        	iterator = limitOrders.iterator();
        } 
        else {
        	iterator = stopOrders.iterator();
        }
        
        while (iterator.hasNext()) {
            order = iterator.next();
            if (order.getOrderId() == entry.getOrderId()) {
                iterator.remove();
                processedOrders.addProcessedOrderEntry((ProcessedOrderEntry)order);
            }
        }
        
        String usernameDest = entry.getUsername();
        this.sendUDPNotification(usernameDest,"closedTrades",(ProcessedOrderEntry)entry);
    }
    
    public synchronized TCPResponse cancelOrder(int id) {	//meodo chiamato quando utente invia richiesta di cancellazione ordine, cerca ID ordine nella lista di stop e limit orders
    	int code = 101;
    	String message = "order does not exist or belongs to different";
    	TCPResponse res = new TCPResponse();
        Iterator<OrderEntry> iterator = limitOrders.iterator();
        while (iterator.hasNext()) {
            OrderEntry order = iterator.next();
            if (order.getOrderId() == id) {
                iterator.remove();
                code = 100;
                message = "OK";
                break;
            }
        }
        Iterator<OrderEntry> iterator2 = stopOrders.iterator();
        while (iterator2.hasNext()) {
        	OrderEntry order = iterator2.next();
            if (order.getOrderId() == id) {
                iterator2.remove();
                break;
            }
        }
        res.setCode(code);
        res.setMessage(message);
        return res;
    }
    
    public synchronized TCPResponse priceHystory(long timestamp) {	// lo storico degli ordini processati e metodi per interagire con questi sono nella classe ProcessedOrders.
    	TCPResponse res = processedOrders.getPriceHistory(timestamp);
    	return res;
    }
    
    public synchronized void sendUDPNotification(String username,String notification, ProcessedOrderEntry entry) {
        String[] ipPort = registry.getIpPort(username); 
        UDPNotify notify;
        if (ipPort != null) {
            try {
            	String ip = ipPort[0];
                int port = Integer.parseInt(ipPort[1]); 
                try {
                	notify = new UDPNotify(notification);
                	if (entry != null ) notify.addTrade(entry);
					notify.send(ip,port);
				} catch (Exception e) {
					e.printStackTrace();
				}
            } catch (NumberFormatException e) {
                System.err.println("Error: Port is not a valid number for user " + username);
            }
        } else {
            System.out.println("User " +username + " not found or IP:port not set.");
        }
    }
    
    public void saveProcessedOrdersToFile(String path) {
    	this.processedOrders.saveToJsonFile(path);
    }
    
}