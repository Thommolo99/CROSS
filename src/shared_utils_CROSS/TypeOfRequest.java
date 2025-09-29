package shared_utils_CROSS;

import java.util.Scanner;

public enum TypeOfRequest {
    ask,
    bid;

    public static TypeOfRequest getUserChoice() {
        Scanner scanner = new Scanner(System.in);
        int choice = -1;

        System.out.println("Select an option:\n" +
        	    "1. Ask\n" +
        	    "2. Bid\n" +
        	    "Enter your choice (1 or 2): ");

        try {
            choice = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return null; 
        }

        switch (choice) {
            case 1:
                return TypeOfRequest.ask;
            case 2:
                return TypeOfRequest.bid;
            default:
                System.out.println("Invalid choice. Please enter 1 or 2.");
                return null; 
        }
    }
}
