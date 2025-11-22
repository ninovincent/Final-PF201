package Main;

import Config.config;
import java.util.Scanner;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.text.DecimalFormat;

public class Main {
    
    private static config dbConfig;
    
    private static final String APPROVED_STATUS = "Approved";
    private static final String PENDING_STATUS = "Pending";
    private static final String COMPLETED_STATUS = "Completed";
    
    public static void main(String[] args) {
        // Initialize database and config
        dbConfig = new config();
        config.initializeSchema();
        
        Scanner sc = new Scanner(System.in);
        
        dbConfig.println("=== PARKING TOLL SYSTEM ===");
        dbConfig.println("Welcome to the Parking Management System!");
        
        // Main menu loop
        do {
            dbConfig.println("\n=== MAIN MENU ===");
            dbConfig.println("1. Login");
            dbConfig.println("2. Register");
            dbConfig.println("3. Exit");
            dbConfig.print("Enter your choice (1-3): ");
            
            try {
                int choice = sc.nextInt();
                
                switch (choice) {
                    case 1:
                        Map<String, Object> loggedInUser = loginUser(sc);
                        if (loggedInUser != null) {
                            userDashboard(loggedInUser, sc);
                        }
                        break;
                    case 2:
                        registerUser(sc);
                        break;
                    case 3:
                        dbConfig.println("Thank you for using Parking Toll System!");
                        sc.close();
                        return;
                    default:
                        dbConfig.println("Invalid choice. Please select 1-3.");
                }
            } catch (Exception e) {
                dbConfig.println("Invalid input. Please enter a number between 1-3.");
                sc.nextLine(); // Clear buffer
            }
            
            dbConfig.print("Do you want to continue? (Y/N): ");
            char cont = sc.next().charAt(0);
            if (cont != 'Y' && cont != 'y') break;
            
        } while (true);
        
        sc.close();
    }

    private static Map<String, Object> loginUser(Scanner sc) {
        dbConfig.println("=== USER LOGIN ===");
        sc.nextLine(); // Clear buffer

        dbConfig.print("Enter Username: ");
        String userNumber = sc.nextLine().trim();
        
        dbConfig.print("Enter password: ");
        String password = sc.nextLine().trim();
        
        String hashedPassword = hashPassword(password);
        if (hashedPassword == null) {
            dbConfig.println("Login failed due to a system error (password hashing).");
            return null;
        }

        String sql = "SELECT * FROM tbl_user WHERE u_number = ? AND u_pass = ?";
        List<Map<String, Object>> results = dbConfig.fetchRecords(sql, userNumber, hashedPassword); // <-- Use hashedPassword
        
        if (!results.isEmpty()) {
            Map<String, Object> user = results.get(0);
            dbConfig.println("Login successful!");
            dbConfig.println("Welcome, " + user.get("complete_name") + "!");
            dbConfig.println("User Type: " + user.get("u_type"));
            dbConfig.println("Status: " + user.get("u_status"));
            return user;
        } else {
            dbConfig.println("Login failed! Invalid credentials.");
            return null;
        }
    }
    
    private static void registerUser(Scanner sc) {
    dbConfig.println("=== USER REGISTRATION ===");
    sc.nextLine(); // Clear buffer
    
    dbConfig.print("Enter complete name: ");
    String completeName = sc.nextLine().trim();
    
    dbConfig.print("Enter email: ");
    String email = sc.nextLine().trim();
    
    // START OF MODIFICATION for user type selection (already in your code)
    dbConfig.println("Enter user type:");
    dbConfig.println("1. Driver");
    dbConfig.println("2. Operator");
    dbConfig.println("3. Admin");
    dbConfig.print("Enter your choice (1-3): ");
    
    String userType;
    int typeChoice = 0;
    boolean validChoice = false;
    
    while (!validChoice) {
        try {
            typeChoice = sc.nextInt();
            sc.nextLine(); // Consume newline
            switch (typeChoice) {
                case 1:
                    userType = "Driver";
                    validChoice = true;
                    break;
                case 2:
                    userType = "Operator";
                    validChoice = true;
                    break;
                case 3:
                    userType = "Admin";
                    validChoice = true;
                    break;
                default:
                    dbConfig.println("Invalid choice. Please enter 1, 2, or 3.");
                    dbConfig.print("Enter your choice (1-3): ");
            }
        } catch (java.util.InputMismatchException e) {
            dbConfig.println("Invalid input. Please enter a number.");
            sc.nextLine(); // Clear buffer
            dbConfig.print("Enter your choice (1-3): ");
        }
    }
    
    // Re-initialize userType after the loop
    if (typeChoice == 1) userType = "Driver";
    else if (typeChoice == 2) userType = "Operator";
    else if (typeChoice == 3) userType = "Admin";
    else userType = "Unknown"; // Should not happen with current logic
    // END OF MODIFICATION (user type selection)
    
    // MODIFICATION APPLIED HERE: Changed "Enter user number" to "Enter Username"
    dbConfig.print("Enter Username: ");
    String userNumber = sc.nextLine().trim();
    
    dbConfig.print("Enter license plate: ");
    String licensePlate = sc.nextLine().trim();
    
    dbConfig.print("Enter address: ");
    String address = sc.nextLine().trim();
    
    dbConfig.print("Enter password: ");
    String password = sc.nextLine().trim();
    
    // **MODIFICATION START: Hash the password before insertion**
    String hashedPassword = hashPassword(password);
    if (hashedPassword == null) {
        dbConfig.println("Registration failed due to a system error (password hashing).");
        return; 
    }
    // **MODIFICATION END**
    
    // Insert new user
    String sql = "INSERT INTO tbl_user (complete_name, u_email, u_type, u_status, u_pass, u_number, license_plate, u_address) VALUES (?,?,?,?,?,?,?,?)";
    // **Use hashedPassword instead of raw password**
    dbConfig.addRecord(sql, completeName, email, userType, PENDING_STATUS, hashedPassword, userNumber, licensePlate, address);
}

    private static void userDashboard(Map<String, Object> user, Scanner sc) {
        String userType = user.get("u_type").toString();
        String userStatus = user.get("u_status").toString(); // Get user status
        String userName = user.get("complete_name").toString();

        if (userType.equals("Driver") && !userStatus.equals(APPROVED_STATUS)) {
            dbConfig.println("\n Access Denied! Your registration is currently **" + userStatus + "**.");
            dbConfig.println("Please wait for an Admin to approve your account.");
            return;
        }
        
        do {
            dbConfig.println("\n=== DASHBOARD - Welcome " + userName + " ===");
            dbConfig.println("User Type: " + userType);
            
            // Show different options based on user type
            if ("Admin".equals(userType)) {
                adminDashboard(sc);
            } else if ("Operator".equals(userType)) {
                operatorDashboard(sc);
            } else {
                driverDashboard(user, sc); 
            }
            
            dbConfig.print("Do you want to continue in dashboard? (Y/N): ");
            char cont = sc.next().charAt(0);
            if (cont != 'Y' && cont != 'y') break;
            
        } while (true);
    }

    private static void adminDashboard(Scanner sc) {
        do {
            dbConfig.println("\n=== ADMIN DASHBOARD ===");
            dbConfig.println("1. User Management");
            dbConfig.println("2. Car Management");
            dbConfig.println("3. Payment Management");
            dbConfig.println("4. Approve/Delete User Registrations"); // NEW OPTION
            dbConfig.println("5. Logout"); // Choice 6 is now Choice 5
            dbConfig.print("Enter your choice (1-5): ");

            try {
                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        userManagement(sc);
                        break;
                    case 2:
                        carManagement(sc);
                        break;
                    case 3:
                        paymentManagement(sc);
                        break;
                    case 4: // New Case for Approval/Deletion
                        manageUserApproval(sc);
                        break;
                    case 5:
                        dbConfig.println("Logged out successfully!");
                        return;
                    default:
                        dbConfig.println("Invalid choice. Please select 1-5.");
                }
            } catch (Exception e) {
                dbConfig.println("Invalid input. Please enter a number between 1-5.");
                sc.nextLine(); // Clear buffer
            }
            
            dbConfig.print("Continue with Admin Dashboard? (Y/N): ");
            char cont = sc.next().charAt(0);
            if (cont != 'Y' && cont != 'y') break;
            
        } while (true);
    }
    
    /**
     * Operator dashboard with limited access
     */
private static void operatorDashboard(Scanner sc) {
    while (true) { // Added loop to keep the dashboard running until logout
        dbConfig.println("\n=== OPERATOR DASHBOARD ===");
        dbConfig.println("1. View Users");
        dbConfig.println("2. View Cars");
        dbConfig.println("3. Payment Management");
        dbConfig.println("4. Toll Information Management");
        dbConfig.println("5. Logout");
        dbConfig.print("Enter your choice (1-5): ");
        
        try {
            int choice = sc.nextInt();
            sc.nextLine(); // Consume newline
            
            switch (choice) {
                case 1:
                    viewAllUsers(); // Assumed method
                    break;
                case 2:
                    viewAllCars();
                    break;
                case 3:
                    paymentManagement(sc); // Assumed method
                    break;
                case 4:
                    tollInformationManagement(sc); // Assumed method
                    break;
                case 5:
                    dbConfig.println("Logged out successfully!");
                    return;
                default:
                    dbConfig.println("Invalid choice. Please select 1-5.");
            }
        } catch (java.util.InputMismatchException e) {
            dbConfig.println("Invalid input. Please enter a number between 1-5.");
            sc.nextLine(); // Clear buffer
        } catch (Exception e) {
            dbConfig.println("An unexpected error occurred: " + e.getMessage());
        }
    }
}
    

private static final int CURRENT_USER_ID = 101; 

private static void driverDashboard(Map<String, Object> user, Scanner sc) { // New signature
    // Extract the user ID and License Plate from the map
    int currentUserId;
    String currentLicensePlate;
    try {
        // Safe cast from Object to Integer (assuming u_id is stored as Integer)
        Object uIdObj = user.get("u_id");
        if (uIdObj instanceof Integer) {
            currentUserId = (Integer) uIdObj;
        } else {
            currentUserId = Integer.parseInt(uIdObj.toString());
        }
        
        currentLicensePlate = user.get("license_plate").toString();
        } catch (Exception e) {
            dbConfig.println("Error: Could not retrieve user ID or License Plate from session data. Returning to main menu. " + e.getMessage());
            return;
        }

        while (true) {
        dbConfig.println("\n=== DRIVER DASHBOARD ===");
        dbConfig.println("1. View My Profile");
        dbConfig.println("2. View My Payment History");
        dbConfig.println("3. Make a Payment"); 
        dbConfig.println("4. Logout");
        dbConfig.print("Enter your choice (1-4): ");

        try {
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    viewMyProfile(sc, currentUserId);
                    break;
                case 2:
                    viewMyPayments(currentUserId);
                    break;
                case 3:
                    makeDriverPayment(currentUserId, sc);
                    break;
                case 4:
                    dbConfig.println("Logged out successfully!");
                    return;
                default:
                    dbConfig.println("Invalid choice. Please select 1-4.");
            }
        } catch (Exception e) {
            dbConfig.println("Invalid input. Enter numbers only.");
            sc.nextLine();
        }
    }
}
    

    private static double calculateTollAmount(long hours, long minutes) {
        final double BASE_FEE = 1.00; // Flat fee
        final double FIRST_HOUR_RATE = 5.00; 
        final double SUBSEQUENT_HOUR_RATE = 2.50; 
        
        double totalToll = BASE_FEE;
        
        // If minutes are > 0, we count it as a full extra hour (standard parking logic)
        long billableHours = hours + (minutes > 0 ? 1 : 0); 
        
        if (billableHours > 0) {
            totalToll += FIRST_HOUR_RATE;
            
            if (billableHours > 1) {
                totalToll += (billableHours - 1) * SUBSEQUENT_HOUR_RATE;
            }
        } else {
            // Edge case: parked for < 1 minute (should not happen for entry/exit but for completeness)
            totalToll += 0.00;
        }

        return totalToll;
    }
    // --- END OF NEW METHOD FOR TOLL PAYMENT ---

    private static void viewMyProfile(Scanner sc, int userId) {
    dbConfig.println("\n--- My Profile (User ID: " + userId + ") ---");

    // 1. Fetch user data from the database
    String sql = "SELECT complete_name, u_email, u_address, u_number, license_plate FROM tbl_user WHERE u_id = ?";
    List<Map<String, Object>> results = dbConfig.fetchRecords(sql, userId);

    if (results.isEmpty()) {
        dbConfig.println("Error: User profile not found.");
        return;
    }

    Map<String, Object> userData = results.get(0);
    
    String name = userData.get("complete_name").toString();
    String email = userData.get("u_email").toString();
    String address = userData.get("u_address").toString();
    String userNumber = userData.get("u_number").toString(); // Username/User Number
    String licensePlate = userData.get("license_plate").toString();

    // 3. Display the actual data
    dbConfig.println("1. Name: " + name);
    dbConfig.println("2. Email: " + email);
    dbConfig.println("3. Username: " + userNumber);
    dbConfig.println("4. Address: " + address);
    dbConfig.println("5. License Plate: " + licensePlate);
    dbConfig.println("6. Back to Dashboard");
    dbConfig.print("Enter number to edit (1-5) or 6 to go back: ");
    
    try {
        int editChoice = sc.nextInt();
        sc.nextLine(); // Consume newline
        
        switch (editChoice) {
            case 1:
                dbConfig.print("Enter new Name: ");
                String newName = sc.nextLine();
                // Logic to update name in the database would go here
                dbConfig.println("Name updated to: " + newName);
                break;
            case 2:
                dbConfig.print("Enter new Email: ");
                String newEmail = sc.nextLine();
                // Logic to update email in the database would go here
                dbConfig.println("Email updated to: " + newEmail);
                break;
            case 3:
                dbConfig.print("Enter new Phone: ");
                String newPhone = sc.nextLine();
                // Logic to update phone in the database would go here
                dbConfig.println("Phone updated to: " + newPhone);
                break;
            case 4:
                // Return to the main dashboard loop
                break; 
            default:
                dbConfig.println("Invalid choice.");
        }
    } catch (Exception e) {
        dbConfig.println("Invalid input.");
        sc.nextLine(); // Clear buffer
    }
}
    
    private static void viewMyCars(int userId) {
    dbConfig.println("\n--- My Registered Cars (User ID: " + userId + ") ---");
    
    // Simulate retrieving car data associated with the user
    String[][] cars = {
        {"1A-2B3C", "Honda Civic (2020)", "Toll Tag: TAG101", "Active"},
        {"XYZ-987", "Ford F-150 (2023)", "Toll Tag: TAG102", "Expired"}
    };
    
    if (cars.length == 0) {
        dbConfig.println("No cars are currently registered to your account.");
        return;
    }
    
    dbConfig.println("| Plate Number | Make/Model               | Transponder/Tag | Status |");
    dbConfig.println("|--------------|--------------------------|-----------------|--------|");
    
    for (int i = 0; i < cars.length; i++) {
        // Format output to look like a table for better readability
        dbConfig.println(String.format("| %-12s | %-24s | %-15s | %-6s |", 
                                        cars[i][0], cars[i][1], cars[i][2], cars[i][3]));
    }
    
    dbConfig.println("\nVerification Note: Check the License Plate Number and Status to confirm your car is linked and active.");
}
    
    private static void viewMyPayments(int userId) {
    dbConfig.println("\n=== MY PAYMENT HISTORY ===");
    String sql = "SELECT payment_time, amount_paid, payment_method, transaction_status " +
                 "FROM tbl_payments WHERE user_id = ? ORDER BY payment_time DESC";
   
    List<Map<String, Object>> payments = dbConfig.fetchRecords(sql, userId);

    if (payments.isEmpty()) {
        dbConfig.println("No payments found. Make a payment first.");
        return;
    }
    dbConfig.println("| Date/Time              | Amount | Method     | Status     |");
    dbConfig.println("|------------------------|--------|------------|------------|");

    for (Map<String, Object> p : payments) {
        String time = p.get("payment_time").toString();
        double amount = Double.parseDouble(p.get("amount_paid").toString());
        String method = p.get("payment_method").toString();
        String status = p.get("transaction_status").toString();

        dbConfig.println(String.format("| %-22s | %-6.2f | %-10s | %-10s |",
            time, amount, method, status));
    }
}

    private static void userManagement(Scanner sc) {
        do {
            dbConfig.println("\n=== USER MANAGEMENT ===");
            dbConfig.println("1. View All Users");
            dbConfig.println("2. Add New User");
            dbConfig.println("3. Back to Dashboard");
            dbConfig.print("Enter your choice (1-3): ");
            
            try {
                int choice = sc.nextInt();
                
                switch (choice) {
                    case 1:
                        viewAllUsers();
                        break;
                    case 2:
                        addNewUser(sc);
                        break;
                    case 3:
                        return;
                    default:
                        dbConfig.println("Invalid choice. Please select 1-3.");
                }
            } catch (Exception e) {
                dbConfig.println("Invalid input. Please enter a number between 1-3.");
                sc.nextLine(); // Clear buffer
            }
            
            dbConfig.print("Continue with User Management? (Y/N): ");
            char cont = sc.next().charAt(0);
            if (cont != 'Y' && cont != 'y') break;
            
        } while (true);
    }
    
    private static void carManagement(Scanner sc) {
        do {
            dbConfig.println("\n=== CAR MANAGEMENT ===");
            dbConfig.println("1. View All Cars");
            dbConfig.println("2. Add New Car");
            dbConfig.println("3. Back to Dashboard");
            dbConfig.print("Enter your choice (1-3): ");
            
            try {
                int choice = sc.nextInt();
                
                switch (choice) {
                    case 1:
                        viewAllCars();
                        break;
                    case 2:
                        addNewCar(sc);
                        break;
                    case 3:
                        return;
                    default:
                        dbConfig.println("Invalid choice. Please select 1-3.");
                }
            } catch (Exception e) {
                dbConfig.println("Invalid input. Please enter a number between 1-3.");
                sc.nextLine(); // Clear buffer
            }
            
            dbConfig.print("Continue with Car Management? (Y/N): ");
            char cont = sc.next().charAt(0);
            if (cont != 'Y' && cont != 'y') break;
            
        } while (true);
    }

    private static void paymentManagement(Scanner sc) {
        do {
            dbConfig.println("\n=== PAYMENT MANAGEMENT ===");
            dbConfig.println("1. View All Payments");
            dbConfig.println("2. Add New Payment");
            dbConfig.println("3. Back to Dashboard");
            dbConfig.print("Enter your choice (1-3): ");
            
            try {
                int choice = sc.nextInt();
                
                switch (choice) {
                    case 1:
                        viewAllPayments();
                        break;
                    case 2:
                        addNewPayment(sc);
                        break;
                    case 3:
                        return;
                    default:
                        dbConfig.println("Invalid choice. Please select 1-3.");
                }
            } catch (Exception e) {
                dbConfig.println("Invalid input. Please enter a number between 1-3.");
                sc.nextLine(); // Clear buffer
            }
            
            dbConfig.print("Continue with Payment Management? (Y/N): ");
            char cont = sc.next().charAt(0);
            if (cont != 'Y' && cont != 'y') break;
            
        } while (true);
    }
    

    private static void tollInformationManagement(Scanner sc) {
        do {
            dbConfig.println("\n=== TOLL INFORMATION MANAGEMENT ===");
            dbConfig.println("1. View All Toll Sessions");
            dbConfig.println("2. Add New Toll Session");
            dbConfig.println("3. Update Toll Session (Exit)");
            dbConfig.println("4. View Toll Sessions by Status");
            dbConfig.println("5. View Toll Sessions by Car ID");
            dbConfig.println("6. Delete Toll Session");
            dbConfig.println("7. Back to Dashboard");
            dbConfig.print("Enter your choice (1-7): ");
            
            try {
                int choice = sc.nextInt();
                
                switch (choice) {
                    case 1:
                        viewAllTollSessions();
                        break;
                    case 2:
                        addNewTollSession(sc);
                        break;
                    case 3:
                        updateTollSession(sc);
                        break;
                    case 4:
                        viewTollSessionsByStatus(sc);
                        break;
                    case 5:
                        viewTollSessionsByCarId(sc);
                        break;
                    case 6:
                        deleteTollSession(sc);
                        break;
                    case 7:
                        return;
                    default:
                        dbConfig.println("Invalid choice. Please select 1-7.");
                }
            } catch (Exception e) {
                dbConfig.println("Invalid input. Please enter a number between 1-7.");
                sc.nextLine(); // Clear buffer
            }
            
            dbConfig.print("Continue with Toll Information Management? (Y/N): ");
            char cont = sc.next().charAt(0);
            if (cont != 'Y' && cont != 'y') break;
            
        } while (true);
    }
    
    private static void viewAllData() {
        dbConfig.println("=== ALL SYSTEM DATA ===");
        
        dbConfig.println("\n--- USERS ---");
        viewAllUsers();
        
        dbConfig.println("\n--- CARS ---");
        viewAllCars();
        
        dbConfig.println("\n--- PAYMENTS ---");
        viewAllPayments();
        
        dbConfig.println("\n--- TOLL SESSIONS ---");
        viewAllTollSessions();
    }

    private static void viewAllUsers() {
        dbConfig.println("=== ALL USERS ===");
        String sql = "SELECT u_id, complete_name, u_email, u_type, u_status, u_number, license_plate, u_address, created_date FROM tbl_user ORDER BY u_id";
        String[] headers = {"ID", "Name", "Email", "Type", "Status", "Number", "License", "Address", "Created"};
        String[] columns = {"u_id", "complete_name", "u_email", "u_type", "u_status", "u_number", "license_plate", "u_address", "created_date"};
        dbConfig.viewRecords(sql, headers, columns);
    }

    private static void addNewUser(Scanner sc) {
        dbConfig.println("=== ADD NEW USER ===");
        sc.nextLine(); // Clear buffer
        
        dbConfig.print("Enter complete name: ");
        String completeName = sc.nextLine().trim();
        
        dbConfig.print("Enter email: ");
        String email = sc.nextLine().trim();
        
        dbConfig.print("Enter user type: ");
        String userType = sc.nextLine().trim();
        
        dbConfig.print("Enter user number: ");
        String userNumber = sc.nextLine().trim();
        
        dbConfig.print("Enter license plate: ");
        String licensePlate = sc.nextLine().trim();
        
        dbConfig.print("Enter address: ");
        String address = sc.nextLine().trim();
        
        dbConfig.print("Enter password: ");
        String password = sc.nextLine().trim();
        
        dbConfig.print("Enter status (Pending/Approved/Suspended): ");
        String status = sc.nextLine().trim();
        
        // Hash the password
        String hashedPassword = hashPassword(password);
        if (hashedPassword == null) {
            dbConfig.println("Failed to hash password. User not added.");
            return;
        }
        
        // Insert new user
        String sql = "INSERT INTO tbl_user (complete_name, u_email, u_type, u_status, u_pass, u_number, license_plate, u_address) VALUES (?,?,?,?,?,?,?,?)";
        dbConfig.addRecord(sql, completeName, email, userType, status, hashedPassword, userNumber, licensePlate, address);
    }

    private static void viewAllCars() {
    dbConfig.println("\n=== REGISTERED DRIVER CARS ===");
    
    // SQL to fetch the driver's name and their associated license plate.
    // Filters by u_type = 'Driver' and ensures license_plate is not empty.
    String sql = "SELECT complete_name, license_plate FROM tbl_user WHERE u_type = 'Driver' AND license_plate IS NOT NULL AND license_plate <> ''";
    
    try {
        // Assuming dbConfig.getRecords returns List<Map<String, Object>>
        List<Map<String, Object>> cars = dbConfig.getRecords(sql);
        
        if (cars == null || cars.isEmpty()) {
            dbConfig.println("No driver cars found in the system.");
            return;
        }

        dbConfig.println(String.format("%-30s | %-15s", "DRIVER NAME", "LICENSE PLATE"));
        dbConfig.println("--------------------------------------------------");
        
        for (Map<String, Object> car : cars) {
            String name = (String) car.get("complete_name");
            String licensePlate = (String) car.get("license_plate");
            
            // Output the data in a formatted way
            dbConfig.println(String.format("%-30s | %-15s", name, licensePlate));
        }
        
        dbConfig.println("--------------------------------------------------");
        dbConfig.println("Total cars found: " + cars.size());

    } catch (Exception e) {
        dbConfig.println("Error retrieving car information: " + e.getMessage());
    }
}

    private static void addNewCar(Scanner sc) {
        dbConfig.println("=== ADD NEW CAR ===");
        sc.nextLine(); // Clear buffer
        
        dbConfig.print("Enter license plate: ");
        String licensePlate = sc.nextLine().trim();
        
        dbConfig.print("Enter user ID: ");
        String userId = sc.nextLine().trim();
        
        dbConfig.print("Enter vehicle model: ");
        String vehicleModel = sc.nextLine().trim();
        
        dbConfig.print("Enter vehicle color: ");
        String vehicleColor = sc.nextLine().trim();
        
        // Insert new car
        String sql = "INSERT INTO tbl_car (license_plate, user_id, vehicle_model, vehicle_color) VALUES (?,?,?,?)";
        // Assuming car_id is auto-incremented, removed 'car_id' from the list of columns to be inserted
        dbConfig.addRecord(sql, licensePlate, userId, vehicleModel, vehicleColor);
    }

    private static void viewAllPayments() {
        dbConfig.println("=== ALL PAYMENTS ===");
        String sql = "SELECT payment_id, user_id, session_id, amount_paid, payment_time, payment_method, transaction_status FROM tbl_payments ORDER BY payment_id";
        String[] headers = {"Payment ID", "User ID", "Session ID", "Amount", "Time", "Method", "Status"};
        String[] columns = {"payment_id", "user_id", "session_id", "amount_paid", "payment_time", "payment_method", "transaction_status"};
        dbConfig.viewRecords(sql, headers, columns);
    }
    
    private static void addNewPayment(Scanner sc) {
        dbConfig.println("=== ADD NEW PAYMENT ===");
        sc.nextLine(); // Clear buffer
        
        dbConfig.print("Enter user ID: ");
        int userId = sc.nextInt();
        
        dbConfig.print("Enter session ID: ");
        int sessionId = sc.nextInt();
        
        dbConfig.print("Enter amount paid: ");
        double amountPaid = sc.nextDouble();
        
        sc.nextLine(); // Clear buffer
        // Note: In a real system, paymentTime should default to NOW().
        dbConfig.print("Enter payment time (Optional, press Enter for current time): ");
        String paymentTime = sc.nextLine().trim();
        if (paymentTime.isEmpty()) {
            paymentTime = LocalDateTime.now().toString();
        }
        
        dbConfig.print("Enter payment method (Cash/Card/Digital/Mobile): ");
        String paymentMethod = sc.nextLine().trim();
        
        dbConfig.print("Enter transaction status (Pending/Completed/Failed/Refunded): ");
        String transactionStatus = sc.nextLine().trim();
        
        // Insert new payment
        String sql = "INSERT INTO tbl_payments (user_id, session_id, amount_paid, payment_time, payment_method, transaction_status) VALUES (?,?,?,?,?,?)";
        dbConfig.addRecord(sql, userId, sessionId, amountPaid, paymentTime, paymentMethod, transactionStatus);
    }
    
    private static void viewAllTollSessions() {
        dbConfig.println("=== ALL TOLL SESSIONS ===");
        dbConfig.viewAllTollSessions();
    }
    
    private static void addNewTollSession(Scanner sc) {
        dbConfig.println("=== ADD NEW TOLL SESSION ===");
        sc.nextLine();  
        
        
        dbConfig.print("Enter car ID: ");
        int carId = sc.nextInt();
        
        sc.nextLine(); 
        dbConfig.print("Enter spot ID: ");
        String spotId = sc.nextLine().trim();
        
        // In a real system, entry time should be LocalDateTime.now()
        // Here, we take input or default for consistency with other methods.
        dbConfig.print("Enter entry time (yyyy-MM-ddTHH:mm:ss format or press Enter for current time): ");
        String entryTimeStr = sc.nextLine().trim();
        if (entryTimeStr.isEmpty()) {
            entryTimeStr = LocalDateTime.now().toString();
        }
        
        dbConfig.print("Enter toll rate applied: ");
        String tollRateApplied = sc.nextLine().trim();
        
        dbConfig.print("Enter total amount due (e.g., 0.00 for initial entry): ");
        String totalAmountDue = sc.nextLine().trim();
        
        dbConfig.print("Enter session status (Active/Completed/Cancelled): ");
        String sessionStatus = sc.nextLine().trim();
        
        
        dbConfig.addTollSession(carId, spotId, entryTimeStr, tollRateApplied, totalAmountDue, sessionStatus);
    }
    

    private static void updateTollSession(Scanner sc) {
        dbConfig.println("=== UPDATE TOLL SESSION (EXIT) ===");
        sc.nextLine(); // Clear buffer
        
        dbConfig.print("Enter session ID to update: ");
        int sessionId = sc.nextInt();
        
        sc.nextLine(); // Clear buffer
        dbConfig.print("Enter exit time (yyyy-MM-ddTHH:mm:ss format or press Enter for current time): ");
        String exitTime = sc.nextLine().trim();
        if (exitTime.isEmpty()) {
            exitTime = LocalDateTime.now().toString();
        }
        
        dbConfig.print("Enter new session status (Active/Completed/Cancelled): ");
        String sessionStatus = sc.nextLine().trim();
        
        // Update toll session
        dbConfig.updateTollSession(sessionId, exitTime, sessionStatus);
    }
    

    private static void viewTollSessionsByStatus(Scanner sc) {
        dbConfig.println("=== VIEW TOLL SESSIONS BY STATUS ===");
        sc.nextLine(); // Clear buffer
        
        dbConfig.print("Enter status (Active/Completed/Cancelled): ");
        String status = sc.nextLine().trim();
        
        dbConfig.println("=== TOLL SESSIONS WITH STATUS: " + status + " ===");
        dbConfig.viewTollSessionsByStatus(status);
    }
    
    private static void viewTollSessionsByCarId(Scanner sc) {
        dbConfig.println("=== VIEW TOLL SESSIONS BY CAR ID ===");
        sc.nextLine(); // Clear buffer
        
        dbConfig.print("Enter car ID: ");
        int carId = sc.nextInt();
        
        dbConfig.println("=== TOLL SESSIONS FOR CAR ID: " + carId + " ===");
        List<Map<String, Object>> sessions = dbConfig.getTollSessionsByCarId(carId);
        
        if (sessions.isEmpty()) {
            dbConfig.println("No toll sessions found for car ID: " + carId);
            return;
        }
        
        // Assuming viewRecords is available in config, but using manual print if not
        String[] headers = {"Session ID", "Car ID", "Spot ID", "Entry Time", "Exit Time", "Amount Due", "Status"};
        dbConfig.println("| Session ID | Car ID | Spot ID | Entry Time | Exit Time | Amount Due | Status |");
        dbConfig.println("|------------|--------|---------|------------|-----------|------------|--------|");

        for (Map<String, Object> session : sessions) {
            dbConfig.println(String.format("| %-10s | %-6s | %-7s | %-10s | %-9s | %-10s | %-6s |", 
                session.get("session_id"), 
                session.get("car_id"), 
                session.get("spot_id"),
                // Truncate time strings for display
                session.get("entry_time").toString().length() > 10 ? session.get("entry_time").toString().substring(0, 10) : session.get("entry_time"),
                session.get("exit_time") != null ? (session.get("exit_time").toString().length() > 9 ? session.get("exit_time").toString().substring(0, 9) : session.get("exit_time")) : "N/A",
                session.get("total_amount_due"),
                session.get("session_status")
            ));
        }
    }
    
    private static void deleteTollSession(Scanner sc) {
        dbConfig.println("=== DELETE TOLL SESSION ===");
        sc.nextLine(); // Clear buffer
        
        dbConfig.print("Enter session ID to delete: ");
        int sessionId = sc.nextInt();
        
        String sql = "DELETE FROM tbl_toll_sessions WHERE session_id = ?";
        dbConfig.deleteRecord(sql, sessionId);
    }
    
    private static void makeDriverPayment(int userId, Scanner sc) {
    dbConfig.println("\n=== MAKE A PAYMENT ===");
    sc.nextLine();  // Clear input buffer

    // STEP 1 — Ask for parking hours and minutes
    dbConfig.print("Enter number of hours parked: ");
    int hours = sc.nextInt();

    dbConfig.print("Enter number of minutes parked: ");
    int minutes = sc.nextInt();
    sc.nextLine();

    // STEP 2 — Calculate amount
    double amount = calculateTollFromHours(hours, minutes);

    dbConfig.println("\nCalculated Toll Fee:");
    dbConfig.println("Hours: " + hours + " | Minutes: " + minutes);
    dbConfig.println("TOTAL FEE = ₱" + String.format("%.2f", amount));

    // STEP 3 — Confirm payment
    dbConfig.print("Do you want to proceed with this payment? (Y/N): ");
    String confirm = sc.nextLine().trim().toUpperCase();

    if (!confirm.equals("Y")) {
        dbConfig.println("Payment cancelled.");
        return;
    }

    // STEP 4 — Payment method
    String method = "";
    boolean validMethod = false;

    while (!validMethod) {
        dbConfig.print("Enter payment method (1-Cash / 2-Card / 3-Digital): ");
        String input = sc.nextLine().trim(); // <-- make sure no leftover newline

        if (input.isEmpty()) {
            // In case leftover newline causes empty input, prompt again
            continue;
        }

        switch (input) {
            case "1":
                method = "Cash";
                validMethod = true;
                break;
            case "2":
                method = "Card";
                validMethod = true;
                break;
            case "3":
                method = "Digital";
                validMethod = true;
                break;
            default:
                dbConfig.println("Invalid choice. Please enter 1, 2, or 3.");
        }
    }


    // STEP 5 — Insert payment
    String paymentTime = LocalDateTime.now().toString();
    String status = "Completed";

    String sql = "INSERT INTO tbl_payments (user_id, session_id, amount_paid, payment_time, payment_method, transaction_status) VALUES (?,?,?,?,?,?)";
    dbConfig.addRecord(sql, userId, null, amount, paymentTime, method, status);

    dbConfig.println("✔ Payment successfully recorded!");

    // STEP 6 — Automatically view payment history
    viewMyPayments(userId);  // <--- added line
}
    
    private static void manageUserApproval(Scanner sc) {
        dbConfig.println("\n=== MANAGE USER APPROVAL ===");
        dbConfig.println("1. View Pending Users");
        dbConfig.println("2. Approve/Reject User");
        dbConfig.println("3. Back to Admin Dashboard");
        dbConfig.print("Enter your choice (1-3): ");

        try {
            int choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    viewPendingUsers();
                    break;
                case 2:
                    approveRejectUser(sc);
                    break;
                case 3:
                    return;
                default:
                    dbConfig.println("Invalid choice. Please select 1-3.");
            }
        } catch (java.util.InputMismatchException e) {
            dbConfig.println("Invalid input. Please enter a number.");
            sc.nextLine(); // Clear buffer
        }
    }

    private static void viewPendingUsers() {
        dbConfig.println("\n--- PENDING USER REGISTRATIONS ---");
        String sql = "SELECT u_id, complete_name, u_email, u_type, license_plate, created_date FROM tbl_user WHERE u_status = ? ORDER BY u_id";
        String[] headers = {"ID", "Name", "Email", "Type", "License Plate", "Registered Date"};
        String[] columns = {"u_id", "complete_name", "u_email", "u_type", "license_plate", "created_date"};
        dbConfig.viewRecords(sql, headers, columns, PENDING_STATUS); // Assuming viewRecords can take an extra parameter for status
    }

    private static void approveRejectUser(Scanner sc) {
        dbConfig.println("\n--- APPROVE / REJECT USER ---");
        dbConfig.print("Enter the User ID to approve or reject: ");
        int userId = sc.nextInt();
        sc.nextLine(); // Consume newline

        dbConfig.print("Action (A for Approve, R for Reject/Suspend): ");
        String action = sc.nextLine().trim().toUpperCase();
        
        String newStatus;
        if (action.equals("A")) {
            newStatus = APPROVED_STATUS;
            dbConfig.println("User ID " + userId + " will be set to **Approved**.");
        } else if (action.equals("R")) {
            newStatus = "Suspended";
            dbConfig.println("User ID " + userId + " will be set to **Suspended**.");
        } else {
            dbConfig.println("Invalid action. Returning to menu.");
            return;
        }

        String sql = "UPDATE tbl_user SET u_status = ? WHERE u_id = ?";
        dbConfig.updateRecord(sql, newStatus, userId);
    }
    
    private static double calculateTollFromHours(int hours, int minutes) {
    final double BASE_FEE = 1.00; 
    final double FIRST_HOUR_RATE = 5.00; 
    final double SUBSEQUENT_HOUR_RATE = 2.50; 

    double total = BASE_FEE;

    long billableHours = hours + (minutes > 0 ? 1 : 0);

    if (billableHours > 0) {
        total += FIRST_HOUR_RATE;

        if (billableHours > 1) {
            total += (billableHours - 1) * SUBSEQUENT_HOUR_RATE;
        }
    }

    return total;
}
    
    public static String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            
            // Convert byte array to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashedBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            System.out.println("Error hashing password: " + e.getMessage());
            return null;
        }
    }
    
}
    
