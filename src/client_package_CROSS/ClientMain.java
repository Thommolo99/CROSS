package client_package_CROSS;
import shared_utils_CROSS.*;
import java.io.*;
import java.net.*;
import java.util.Scanner;

import com.google.gson.Gson;

public class ClientMain {
	public static int PORT = 1024;
	static InetAddress IP;
	

	public static void main(String[] args) {
		boolean loggedIn = false;
		OperationOfRequest actualoperation;
		Socket socket = null;
		Scanner scanner = new Scanner(System.in);
	    NotificationListenerUDP listenerUDP = null;
		
		try {	//cerca ip localHost e si connette alla porta 1024 del server, se errore -> client chiuso.
			IP = InetAddress.getLocalHost();
			socket = new Socket(IP, PORT);
		    System.out.println("Connection established with the server, local port: " + socket.getLocalPort());
		    listenerUDP = new NotificationListenerUDP(PORT);
	        listenerUDP.start();
		} catch (UnknownHostException ex) {
			System.out.println("Could not find this computer's address"); 
			System.exit(-1);
		} catch (java.net.ConnectException e) {
		    System.out.println("Connection refused: Unable to connect to the server. Please check if the server is running.");
		    System.exit(-1);
		} catch (Exception e) {
		    System.out.println("An error occurred while trying to connect to the server.");
		    e.printStackTrace();
		    System.exit(-1);
		}
		
		
		try (
			 OutputStream out = socket.getOutputStream();
			 PrintWriter writer = new PrintWriter(out, true);
			 Scanner in = new Scanner(socket.getInputStream());
			){
			
			TCPRequest newMessage= new TCPRequest();
			boolean end=false;
			while (!end) {
				int choise;
				if (loggedIn) {	//se utente loggato, può fare determinate operazioni, sennò Register-login-update credentials
					 System.out.print("Select an option:\n" +
						        "\t1. Logout\n" +
						        "\t2. Insert Limit Order\n" +
						        "\t3. Insert Market Order\n" +
						        "\t4. Insert Stop Order\n" +
						        "\t5. Cancel Order\n" +
						        "\t6. Get Price History\n" +
						        "\tOtherNumber. Quit\n" +
						        "Enter your choice: ");
					 
					 if (scanner.hasNextLine()) {
						    choise = Integer.parseInt(scanner.nextLine());
					 } else {
						    System.out.println("No input available. Exiting.");
						    break; 
					 }
					 
					 switch (choise) {	//a seconda della scelta dell'utente (fra quelle consentite) esegue metodo classe TCPRequest adatto a configurare la richiesta da mandare al server .
					    case 1:			//actualOperation è impostato per contraddistinguere il tipo di risposta inviata dal server , il cui "formato" varia a seconda della richiesta stessa
				            newMessage.LogoutMessage();
				            actualoperation = OperationOfRequest.Logout;
				            break;
				        case 2:
				            newMessage.InsertLimitOrderMessage();
				            actualoperation = OperationOfRequest.InsertLimitOrder;
				            break;
				        case 3:
				            newMessage.InsertMarketOrderMessage();
				            actualoperation = OperationOfRequest.InsertMarketOrder;
				            break;
				        case 4:
				            newMessage.InsertStopOrderMessage();
				            actualoperation = OperationOfRequest.InsertStopOrder;
				            break;
				        case 5:
				            newMessage.CancelOrderMessage();
				            actualoperation = OperationOfRequest.CancelOrder;
				            break;
				        case 6:
				            newMessage.GetPriceHistoryMessage();
				            actualoperation = OperationOfRequest.GetPriceHistory;
				            break;
				        default:
				        	 actualoperation = null;
				        	 end=true;
				    }
				} else {
					System.out.print("\nHi! please log in or register to continue.\nSelect an option:\n" +
					        "\t1. Register\n" +
					        "\t2. Login\n" +
					        "\t3. Update Credentials\n" +
					        "\tOtherNumber. Quit\n" +
					        "Enter your choice: ");
					
					if (scanner.hasNextLine()) {
					    choise = Integer.parseInt(scanner.nextLine());
					} else {
					    System.out.println("No input available. Exiting.");
					    break; 
					}
					
					switch (choise) {
			        case 1:
			            newMessage.RegisterMessage();
			            actualoperation = OperationOfRequest.Register;
			            break;
			        case 2:
			            newMessage.LoginMessage();
			            actualoperation = OperationOfRequest.Login;
			            break;
			        case 3:
			            newMessage.UpdateCredentialsMessage();
			            actualoperation = OperationOfRequest.UpdateCredentials;
			            break;
			        default:
			        	 actualoperation = null;
			        	 end=true;
			        }
				}
			   
			    if (!end) {	//dopo aver mandato la richiesta al server, se questo non si è disconnesso (se si -> end=true), si aspetta risposta
			    	try {
						String json = null;
						newMessage.SendMessage(writer);
						if (in.hasNextLine()) {
							try{
								json = in.nextLine();
			                    System.out.println("New message received: " + json);
			                } catch (Exception e){
			                	System.out.println("Error reading new message\n ");
			                	System.exit(-1);
			                }
							
							Gson gson = new Gson();
							TCPResponse response = gson.fromJson(json.toString(), TCPResponse.class);
							switch (actualoperation) {
							    case Register:
							    	int code = response.getCode();
							    	String message = response.getMessage();
							    	if (code == 100) {
							    		System.out.print("Successfuly registered!\n");
							    	} else System.out.print(message);
		    			        break;
		    					case UpdateCredentials:
		    						code = response.getCode();
							    	message = response.getMessage();
							    	if (code == 100) {
							    		System.out.print("Credentials updated!\n");
							    	} else System.out.print(message);
		    					break;
		    					case Login:
		    						code = response.getCode();
							    	message = response.getMessage();
							    	if (code == 100) {
							    		loggedIn = true;
							    		System.out.print("Logged in.\n");
							    	} else System.out.print(message);
		    			        break;
		    					case Logout:
		    						code = response.getCode();
		    						message = response.getMessage();
		    						if (code == 100) {
							    		loggedIn = false;
							    		System.out.print("Logged out.\n");
							    	} else System.out.print(message);
		    			        break;
		    					case InsertLimitOrder:
		    			        break;
		    					case InsertMarketOrder:
		    			        break;
		    					case InsertStopOrder:
		    			        break;
		    					case CancelOrder:
		    			        break;
		    					case GetPriceHistory:
		    			        break;
		    					default:
		    						System.out.println("Type of request not supported\n");
							}
						} else break;
						
					} catch (Exception e) {
						System.out.println("Error in ClientMain trying to send socket message: ");
	                	e.printStackTrace();
	                	System.exit(-1);
					}
			    } else break;
			} 
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				socket.close();
			} catch (Exception e) {e.printStackTrace();}
		}
		if (listenerUDP != null) listenerUDP.stopListener();
		scanner.close();
		System.out.println("Connection closed.\n");
		System.exit(0);
    }
}

