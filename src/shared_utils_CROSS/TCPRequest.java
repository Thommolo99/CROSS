package shared_utils_CROSS;

import java.io.PrintWriter;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import com.google.gson.Gson;

public class TCPRequest {
    private OperationOfRequest operation;
    private Map<String, Object> values;

    public TCPRequest() {
        this.operation = null;
        this.values = new HashMap<>();
    }

    public void RegisterMessage() {
        Scanner scanner = new Scanner(System.in);
        this.values.clear();
        this.operation = OperationOfRequest.Register;

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        this.values.put("username", username);
        this.values.put("password", password);
        
    }

    public void UpdateCredentialsMessage() {
        Scanner scanner = new Scanner(System.in);
        this.values.clear();
        this.operation = OperationOfRequest.UpdateCredentials;

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter current password: ");
        String currentPassword = scanner.nextLine();

        System.out.print("Enter new password: ");
        String newPassword = scanner.nextLine();

        this.values.put("username", username);
        this.values.put("old_password", currentPassword);
        this.values.put("new_password", newPassword);
    }

    public void LoginMessage() {
        Scanner scanner = new Scanner(System.in);
        this.values.clear();
        this.operation = OperationOfRequest.Login;

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        this.values.put("username", username);
        this.values.put("password", password);
    }

    public void LogoutMessage() {
        Scanner scanner = new Scanner(System.in);
        this.values.clear();
        this.operation = OperationOfRequest.Logout;

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        this.values.put("username", username);
    }

    public void InsertLimitOrderMessage() {
        Scanner scanner = new Scanner(System.in);
        this.values.clear();
        this.operation = OperationOfRequest.InsertLimitOrder;

        TypeOfRequest type=null;
        while (type==null)type=TypeOfRequest.getUserChoice();

        System.out.print("Enter size: ");
        long dimensione = scanner.nextLong();

        System.out.print("Enter limit price: ");
        long prezzoLimite = scanner.nextLong();

        this.values.put("type", type);
        this.values.put("size", dimensione);
        this.values.put("price", prezzoLimite);
    }

    public void InsertMarketOrderMessage() {
        Scanner scanner = new Scanner(System.in);
        this.values.clear();
        this.operation = OperationOfRequest.InsertMarketOrder;

        TypeOfRequest type=null;
        while (type==null)type=TypeOfRequest.getUserChoice();

        System.out.print("Enter size: ");
        long dimensione = scanner.nextLong();

        this.values.put("type", type);
        this.values.put("size", dimensione);
    }

    public void InsertStopOrderMessage() {
        Scanner scanner = new Scanner(System.in);
        this.values.clear();
        this.operation = OperationOfRequest.InsertStopOrder;

        TypeOfRequest type=null;
        while (type==null)type=TypeOfRequest.getUserChoice();

        System.out.print("Enter size: ");
        long dimensione = scanner.nextLong();

        System.out.print("Enter stop price: ");
        long stopPrice = scanner.nextLong();

        this.values.put("type", type);
        this.values.put("size", dimensione);
        this.values.put("price", stopPrice);
    }

    public void CancelOrderMessage() {
        Scanner scanner = new Scanner(System.in);
        this.values.clear();
        this.operation = OperationOfRequest.CancelOrder;

        System.out.print("Enter order ID: ");
        String orderID = scanner.nextLine();

        this.values.put("orderId", orderID);
    }

    public void GetPriceHistoryMessage() {
    	int currentYear = Year.now().getValue();
        Scanner scanner = new Scanner(System.in);
        this.values.clear();
        this.operation = OperationOfRequest.GetPriceHistory;
        int year = 0;
        int month = 0;
        long timestamp;
        boolean flag = true;

        while (flag) {
        	System.out.print("Enter the year: ");
            year = Integer.parseInt(scanner.nextLine());
            if (year < 1900 || year > currentYear) {
            	System.out.print("Invalid year. Enter a value between 1900 and " + currentYear + "\n");
            } else flag = false;
        }
        
        flag = true;
        while (flag) {
            System.out.print("Enter the month (1-12): ");
            month = Integer.parseInt(scanner.nextLine());
            if (month < 1 || month > 12) {
            	System.out.print("Invalid month. Enter a value between 1 and 12.");
            } else flag = false;
        }
        
        YearMonth yearMonth = YearMonth.of(year, month);

        timestamp = yearMonth.atDay(1)
                                   .atStartOfDay(ZoneId.of("GMT"))
                                   .toInstant()
                                   .toEpochMilli();

        this.values.put("month", timestamp/1000);
    }

    public void SendMessage(PrintWriter writer) {
        if (writer == null) {
            System.out.print("Error in SendMessage using Writer: Writer is null\n");
            return;
        } else if (this.values == null || this.values.isEmpty() || this.operation == null) {
            System.out.print("Error in SendMessage: you must configure the type/values of the message first.\n");
            return;
        }
        try {
            Gson gson = new Gson();
            String json = gson.toJson(this);
            writer.println(json);
            System.out.println("Message sent: " + json);
        } catch (Exception e) {
            System.out.print("Error in SendMessage using Writer: ");
            e.printStackTrace();
        }
    }

    public OperationOfRequest getRequestType() {
        return operation;
    }

    public void setRequestType(OperationOfRequest operation) {
        this.operation = operation;
    }

    public Map<String, Object> getvalues() {
        return values;
    }

    public void setvalues(Map<String, Object> values) {
        this.values = values;
    }

    @Override
    public String toString() {
        return "TCPMessage{" +
                "requestType=" + operation +
                ", values=" + values +
                '}';
    }
}
