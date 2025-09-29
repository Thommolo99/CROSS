package server_package_CROSS;

import java.io.*;
import java.util.*;

public class UserRegistry {
    private final Map<String, String> userDatabase;	//mantiene associazioni utenti registrati - credenziali
    private final Map<String, String> userIpPort;	//utenti - IP:PORT dell'ultima volta che si sono loggati

    public UserRegistry() {
        this.userDatabase = new HashMap<>();
        this.userIpPort = new HashMap<>();
    }

    public synchronized void loadUserData(String filePath) {
        try (BufferedReader fileReader = new BufferedReader(new FileReader(filePath))) {	//load da file
            String line;
            while ((line = fileReader.readLine()) != null) {
                String[] data = line.split(",", 3);
                if (data.length >= 2) {
                    String username = data[0].trim();
                    String password = data[1].trim();
                    userDatabase.put(username, password);

                    if (data.length == 3) {
                        String ipPort = data[2].trim();
                        userIpPort.put(username, ipPort);
                    }
                }
            }
        } catch (IOException e) {
        	e.printStackTrace();
            System.exit(-1);
        }
    }

    public synchronized void saveUserData(String filePath) {	//salvataggio delle info su file per persistenza
        try (BufferedWriter fileWriter = new BufferedWriter(new FileWriter(filePath))) {
            for (String username : userDatabase.keySet()) {
                String password = userDatabase.get(username);
                String ipPort = userIpPort.getOrDefault(username, "");
                fileWriter.write(username + "," + password + (ipPort.isEmpty() ? "" : "," + ipPort));
                fileWriter.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized boolean addNewUser(String username, String password, String ipAddress, int port) {
        if (userDatabase.putIfAbsent(username, password) == null) {
            userIpPort.put(username, ipAddress + ":" + port);
            return true;
        }
        return false;
    }

    public synchronized boolean validateUser(String username, String password) {	//metodo chiamato per verificare correttezza credenziali in fase di login
        return userDatabase.containsKey(username) && userDatabase.get(username).equals(password);
    }

    public synchronized boolean validateIpPort(String username, String ipAddress, int port) {	//metodo chiamato per verificare necessario aggiornamento IP:PORT destinatario memorizzate , chiamato quando utente si autentica
        String ipPort = userIpPort.get(username);
        if (ipPort == null) {
            return false;
        }
        return ipPort.equals(ipAddress + ":" + port);
    }

    public synchronized boolean updateIpPort(String username, String ipAddress, int port) {
        if (userDatabase.containsKey(username)) {
            userIpPort.put(username, ipAddress + ":" + port);
            return true;
        }
        return false;
    }

    public synchronized void listAllUsers() {
        for (String username : userDatabase.keySet()) {
            System.out.println("- " + username);
        }
    }

    public synchronized boolean updatePassword(String username, String oldPassword, String newPassword) {
        return userDatabase.replace(username, oldPassword, newPassword);
    }
    
    public synchronized String[] getIpPort(String username) {
        String ipPort = userIpPort.get(username);
        if (ipPort != null) {
            String[] parts = ipPort.split(":");
            if (parts.length == 2) {
                return new String[] { parts[0], parts[1] }; 
            }
        }
        return null; 
    }
}

