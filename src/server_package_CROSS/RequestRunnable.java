package server_package_CROSS;

import shared_utils_CROSS.*;
import java.io.*;
import java.net.*;
import java.time.Instant;
import java.util.Scanner;

import com.google.gson.*;

public class RequestRunnable implements Runnable {
	Socket connection;
	String loggedIn;
	UserRegistry registry;
	OrderBook orderBook;

	public RequestRunnable(Socket connection, UserRegistry registry, OrderBook book) {
		this.connection = connection;
		this.registry = registry;
		this.orderBook = book;
	}

	@Override
	public void run() {
		this.loggedIn = null;
		System.out.println(Thread.currentThread().getName() + " is serving new client\n");
		try {
			connection.setSoTimeout(340000);
		} catch (SocketException e) {
			
		}
		
		try (Scanner in = new Scanner(connection.getInputStream());
			 OutputStream out = connection.getOutputStream();
		) {
			String json;
			PrintWriter writer = new PrintWriter(out, true);
			TCPResponse response = new TCPResponse();
			while (in.hasNextLine()) {
				try {
					json = in.nextLine();
					Gson gson = new Gson();
					TCPRequest request = gson.fromJson(json, TCPRequest.class);
					switch (request.getRequestType()) {	//casi che contraddistinguono la richiesta dell'utente, ciascuno invoca metodi di OrderBook differenti per la giusta configurazione della risposta
						case Register:
							String username = (String) request.getvalues().get("username");
							String password = (String) request.getvalues().get("password");
							if (password.length() <= 0) {
								response.setCode(101);
								response.setMessage("invalid password");
								break;
							}
							String clientIp = connection.getInetAddress().getHostAddress();
							int clientPort = connection.getPort();
							boolean res = registry.addNewUser(username, password, clientIp, clientPort);
							if (res) {
								response.setCode(100);
								response.setMessage("OK");
								loggedIn = username;
							} else {
								response.setCode(102);
								response.setMessage("username not available");
							}
							break;
						case UpdateCredentials:
							username = (String) request.getvalues().get("username");
							password = (String) request.getvalues().get("old_password");
							String newPassword = (String) request.getvalues().get("new_password");
							if (loggedIn != null) {
								response.setCode(104);
								response.setMessage("user currently logged in");
							} else if (!registry.updatePassword(username, password, newPassword)) {
								response.setCode(102);
								response.setMessage("username/old_password mismatch or non existent username");
							} else if (newPassword.length() <= 0) {
								response.setCode(101);
								response.setMessage("invalid password");
							} else if (password.equals(newPassword)) {
								response.setCode(103);
								response.setMessage("new password equal to old one");
							} else {
								response.setCode(100);
								response.setMessage("OK");
							}
							break;
						case Login:
							username = (String) request.getvalues().get("username");
							password = (String) request.getvalues().get("password");
							if (loggedIn == username) {
								response.setCode(102);
								response.setMessage("user already logged in");
								break;
							}
							res = registry.validateUser(username, password);
							if (res) {
								String currentIp = connection.getInetAddress().getHostAddress();
								int currentPort = connection.getPort();
								if (!registry.validateIpPort(username, currentIp, currentPort)) {
									registry.updateIpPort(username, currentIp, currentPort);
								}
								response.setCode(100);
								response.setMessage("OK");
								loggedIn = username;
							} else {
								response.setCode(101);
								response.setMessage("username/password mismatch or non existent username");
							}
							break;
						case Logout:
							username = (String) request.getvalues().get("username");
							if (loggedIn.equals(username)) {
								response.setCode(100);
								response.setMessage("OK");
								loggedIn = null;
							} else {
								response.setCode(101);
								response.setMessage("username/connection mismatch or non existent username or user not logged in or other error cases");
							}
							break;
						case InsertMarketOrder:
							long size;
							String type;
							long price;
							if (loggedIn != null) {
								long timestamp = Instant.now().getEpochSecond();
								size = ((Number) request.getvalues().get("size")).longValue();
								type = (String) request.getvalues().get("type");
								response = orderBook.marketOrder(loggedIn,TypeOfRequest.valueOf(type), size, timestamp);
							} else response.setOrderId(-1);
							break;
						case InsertLimitOrder:
						    if (loggedIn != null) {
						        long timestamp = Instant.now().getEpochSecond();
						        type = (String) request.getvalues().get("type");
						        size = ((Number) request.getvalues().get("size")).longValue();
						        price = ((Number) request.getvalues().get("price")).longValue(); 
						        response = orderBook.limitOrder(TypeOfRequest.valueOf(type), loggedIn, timestamp, price, size);
						    } else {
						        response.setOrderId(-1);
						    }
						    break;

						case InsertStopOrder:
						    if (loggedIn != null) {
						        long timestamp = Instant.now().getEpochSecond();
						        type = (String) request.getvalues().get("type");
						        size = ((Number) request.getvalues().get("size")).longValue();
						        price = ((Number) request.getvalues().get("price")).longValue();
						        response = orderBook.stopOrder(TypeOfRequest.valueOf(type), loggedIn, timestamp, price, size);
						    } else {
						        response.setOrderId(-1);
						    }
						    break;
						case CancelOrder:
							if (loggedIn != null) {
								
							} else response.setCode(103);
							break;
						case GetPriceHistory:
							if (loggedIn != null) {
								long timestamp = ((Number)request.getvalues().get("month")).longValue();
								response = orderBook.priceHystory(timestamp);
							} else response.setCode(103);
							break;
						default:
							response.setCode(103);
							response.setMessage(" other error cases");
							break;
						}
						response.SendMessage(writer);
					} catch (Exception e) {
						e.printStackTrace();
						break;
					}
				}
				loggedIn = null;
			} catch (SocketTimeoutException e) {
                orderBook.sendUDPNotification(this.loggedIn,"timeout",null);
			}catch (Exception e) {
				e.printStackTrace();
			}

			try {
				connection.close();
			} catch (IOException e) {
				e.printStackTrace();
			}

			System.out.println(Thread.currentThread().getName() + "\nend:" + Instant.now() + "\n");
	}
}
