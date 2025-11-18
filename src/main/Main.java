package main;

import config.config;
import java.util.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Main {

    
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("❌ Error hashing password.", e);
        }
    }

    
    public static void viewTenants(config db) {
        String qry = "SELECT * FROM roomrental";
        String[] headers = {"ID", "First Name", "Last Name", "Contact", "Monthly Pay", "Date", "Added By Agent", "Status"};
        String[] columns = {"s_id", "s_fname", "s_lname", "s_contact", "s_monthly", "s_date", "added_by_agent", "t_status"};
        db.viewRecords(qry, headers, columns);
    }

   public static void addTenant(config db, Scanner sc, String agentFullName) {
    String fname, lname, contact, monthly, date;

            System.out.print("Tenant's First Name: ");
                fname = sc.nextLine().trim();
        while (fname.isEmpty()) {
            System.out.print("❌ First Name cannot be empty. Enter Tenant's First Name: ");
            fname = sc.nextLine().trim();
            }

            System.out.print("Tenant's Last Name: ");
            lname = sc.nextLine().trim();
        while (lname.isEmpty()) {
             System.out.print("❌ Last Name cannot be empty. Enter Tenant's Last Name: ");
                lname = sc.nextLine().trim();
            }

            System.out.print("Contact Number: ");
            contact = sc.nextLine().trim();
        while (contact.isEmpty() || !contact.matches("\\d+")) {
            System.out.print("❌ Invalid Contact. Enter numeric Contact Number: ");
                contact = sc.nextLine().trim();
            }

                System.out.print("Monthly Pay: ");
                 monthly = sc.nextLine().trim();
        while (monthly.isEmpty() || !monthly.matches("\\d+(\\.\\d+)?")) {
            System.out.print("❌ Invalid amount. Enter Monthly Pay: ");
            monthly = sc.nextLine().trim();
        }

        System.out.print("Date (YYYY-MM-DD): ");
        date = sc.nextLine().trim();
        while (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            System.out.print("❌ Invalid date format. Enter Date (YYYY-MM-DD): ");
            date = sc.nextLine().trim();
        }

    String sql = "INSERT INTO roomrental (s_fname, s_lname, s_contact, s_monthly, s_date, t_status, added_by_agent) VALUES (?, ?, ?, ?, ?, 'Pending', ?)";
    db.addRecord(sql, fname, lname, contact, monthly, date, agentFullName);
    System.out.println("✅ Tenant added successfully! Pending approval from Landlord.");
}


    public static void updateTenant(config db) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Tenant ID (s_id) to update: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter New First Name: ");
        String newFname = sc.nextLine();
        System.out.print("Enter New Last Name: ");
        String newLname = sc.nextLine();
        System.out.print("Enter New Contact: ");
        String newContact = sc.nextLine();
        System.out.print("Enter New Monthly Pay: ");
        String newMonthly = sc.nextLine();

        String updateQry = "UPDATE roomrental SET s_fname = ?, s_lname = ?, s_contact = ?, s_monthly = ? WHERE s_id = ?";
        db.updateRecord(updateQry, newFname, newLname, newContact, newMonthly, id);
        System.out.println("✅ Tenant updated successfully.");
    }

    public static void deleteTenant(config db) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Tenant ID (s_id) to delete: ");
        int deleteID = sc.nextInt();
        sc.nextLine();

        System.out.print("⚠️ Are you sure you want to delete Tenant ID " + deleteID + "? (Y/N): ");
        char confirm = sc.nextLine().charAt(0);
        if (confirm != 'Y' && confirm != 'y') {
            System.out.println("↩ Deletion cancelled.");
            return;
        }

        String delQry = "DELETE FROM roomrental WHERE s_id = ?";
        db.deleteRecord(delQry, deleteID);
        System.out.println("🗑 Tenant deleted successfully.");
    }

  
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        config db = new config();
        db.connectDB();

        int mainChoice;
        char contMain;

        do {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            mainChoice = sc.nextInt();
            sc.nextLine();

            switch (mainChoice) {
                case 1:
                    loginMenu(db);
                    break;
                case 2:
                    registerMenu(db);
                    break;
                case 3:
                    System.out.println("👋 Exiting program.");
                    System.exit(0);
                    break;
                default:
                    System.out.println("❌ Invalid choice.");
            }

            if (mainChoice != 3) {
                System.out.print("Return to MAIN MENU? (Y/N): ");
                contMain = sc.nextLine().charAt(0);
            } else {
                contMain = 'N';
            }

        } while (contMain == 'Y' || contMain == 'y');

        System.out.println("✅ Thank you! Program ended.");
    }

 
    public static void loginMenu(config db) {
        Scanner sc = new Scanner(System.in);

       System.out.print("Enter Email: ");
            String email = sc.nextLine();

        
        if (email.trim().isEmpty()) {
             System.out.println("❌ Email cannot be empty.");
             return;
        }

           
        if (!email.contains("@") || !email.contains(".")) {
             System.out.println("❌ Invalid email format.");
             return;
        }

            System.out.print("Enter Password: ");
                String password = sc.nextLine();

              
        if (password.trim().isEmpty()) {
               System.out.println("❌ Password cannot be empty.");
             return;
        }


        String hashedPassword = hashPassword(password);

        String qry = "SELECT * FROM tbl_user WHERE u_email = ? AND u_password = ?";
        List<Map<String, Object>> result = db.fetchRecords(qry, email, hashedPassword);

        if (result.isEmpty()) {
            System.out.println("❌ Invalid Credentials.");
            return;
        }

        Map<String, Object> user = result.get(0);
        String stat = user.get("u_status").toString();
        String type = user.get("u_type").toString();
        String fullName = user.get("u_name").toString();
        int userId = Integer.parseInt(user.get("u_id").toString());

        if (stat.equalsIgnoreCase("Pending")) {
            System.out.println("⚠️ Account is pending approval. Please contact the admin.");
            return;
        }

        System.out.println("✅ Login successful!");

        switch (type.toLowerCase()) {
            case "superadmin":
                superAdminMenu(db);
                break;
            case "agent":
                Agent.agentMenu(db, fullName, userId);
                break;
            case "landlord":
                Landlord.landlordMenu(db, fullName);
                break;
            default:
                System.out.println("❌ Invalid user type.");
        }
    }

  
    public static void superAdminMenu(config db) {
        Scanner sc = new Scanner(System.in);
        char cont;
        do {
            System.out.println("\n=== SUPER ADMIN MENU ===");
            System.out.println("1. Approve Account");
            System.out.println("2. View Users");
            System.out.println("3. Delete User");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    viewUsers(db);
                    System.out.print("Enter ID to Approve: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    String sql = "UPDATE tbl_user SET u_status = ? WHERE u_id = ?";
                    db.updateRecord(sql, "Approved", id);
                    System.out.println("✅ User approved successfully!");
                    break;
                case 2:
                    viewUsers(db);
                    break;
                case 3:
                    viewUsers(db);
                    System.out.print("Enter User ID to Delete: ");
                    int deleteId = sc.nextInt();
                    sc.nextLine();

               
                    if (deleteId == 1) {
                        System.out.println("⚠️ Cannot delete the first Super Admin!");
                        break;
                    }

                    System.out.print("⚠️ Are you sure you want to delete User ID " + deleteId + "? (Y/N): ");
                    char confirm = sc.nextLine().charAt(0);
                    if (confirm != 'Y' && confirm != 'y') {
                        System.out.println("↩ Deletion cancelled.");
                        break;
                    }

                    String delQry = "DELETE FROM tbl_user WHERE u_id = ?";
                    db.deleteRecord(delQry, deleteId);
                    System.out.println("🗑️ User deleted successfully!");
                    break;
                case 4:
                    System.out.println("👋 Exiting Super Admin Menu.");
                    return;
                default:
                    System.out.println("❌ Invalid choice.");
            }

            if (choice != 4) {
                System.out.print("Return to SuperAdmin Menu? (Y/N): ");
                cont = sc.nextLine().charAt(0);
            } else {
                cont = 'N';
            }

        } while (cont == 'Y' || cont == 'y');
    }


    public static void registerMenu(config db) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Do you want to register a new user? (Y/N): ");
        char proceed = sc.nextLine().charAt(0);
        if (proceed != 'Y' && proceed != 'y') {
            System.out.println("↩ Returning to main menu.");
            return;
        }

        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Email: ");
        String newEmail = sc.nextLine();

        String checkQry = "SELECT * FROM tbl_user WHERE u_email = ?";
        List<Map<String, Object>> exists = db.fetchRecords(checkQry, newEmail);
        if (!exists.isEmpty()) {
            System.out.println("⚠️ Email already exists!");
            return;
        }

        System.out.print("Enter Password: ");
        String newPassword = sc.nextLine();
        String hashedPassword = hashPassword(newPassword);

        String countQry = "SELECT COUNT(*) AS cnt FROM tbl_user";
        List<Map<String, Object>> countRes = db.fetchRecords(countQry);
        int count = Integer.parseInt(countRes.get(0).get("cnt").toString());

        String userType;
        String status;

        if (count == 0) {
            userType = "SuperAdmin";
            status = "Approved";
            System.out.println("🎉 You are the first registered user. You are now the Super Admin!");
        } else {
            System.out.println("Enter User Type (1 - Admin, 2 - Agent, 3 - Landlord): ");
            int typeChoice = sc.nextInt();
            sc.nextLine();
            switch (typeChoice) {
                case 1:
                    userType = "Admin";
                    break;
                case 2:
                    userType = "Agent";
                    break;
                case 3:
                    userType = "Landlord";
                    break;
                default:
                    userType = "Agent";
                    break;
            }
            status = "Pending";
        }

        String regSql = "INSERT INTO tbl_user (u_name, u_email, u_type, u_status, u_password) VALUES (?, ?, ?, ?, ?)";
        db.addRecord(regSql, name, newEmail, userType, status, hashedPassword);
        System.out.println("✅ Registration successful!");
    }

       public static void viewUsers(config db) {
        String qry = "SELECT * FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        db.viewRecords(qry, headers, columns);
    }
}
