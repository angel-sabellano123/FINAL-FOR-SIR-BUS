package main;

import config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Landlord {

    
    public static void landlordMenu(config db, String landlordFullName) {
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n=== LANDLORD MENU ===");
            System.out.println("1. Manage Tenants");
            System.out.println("2. Manage Properties");
            System.out.println("3. Manage Rooms");
            System.out.println("4. Manage Contracts");
            System.out.println("5. Exit");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); 

            switch (choice) {
                case 1:
                    manageTenants(db, sc);
                    break;
                case 2:
                    manageProperties(db, sc, landlordFullName);
                    break;
                case 3:
                    manageRooms(db, sc, landlordFullName);
                    break;
                case 4:
                    manageContracts(db, sc, landlordFullName);
                    break;
                case 5:
                    running = false;
                    System.out.println("👋 Exiting Landlord Menu...");
                    break;
                default:
                    System.out.println("❌ Invalid choice.");
            }
        }
    }

   
    private static void manageTenants(config db, Scanner sc) {
        boolean tenantMenu = true;
        while (tenantMenu) {
            System.out.println("\n=== MANAGE TENANTS ===");
            System.out.println("1. View All Tenants");
            System.out.println("2. Approve Pending Tenants");
            System.out.println("3. Back");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    Main.viewTenants(db);
                    break;
                case 2:
                    approvePendingTenants(db, sc);
                    break;
                case 3:
                    tenantMenu = false;
                    break;
                default:
                    System.out.println("❌ Invalid choice.");
            }
        }
    }

  
    private static void manageRooms(config db, Scanner sc, String landlordFullName) {
        boolean roomMenu = true;
        while (roomMenu) {
            System.out.println("\n=== MANAGE ROOMS ===");
            System.out.println("1. View All Rooms");
            System.out.println("2. Approve Pending Rooms");
            System.out.println("3. Back");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    viewAllRooms(db);
                    break;
                case 2:
                    approvePendingRooms(db, sc, landlordFullName);
                    break;
                case 3:
                    roomMenu = false;
                    break;
                default:
                    System.out.println("❌ Invalid choice.");
            }
        }
    }

    
    private static void manageProperties(config db, Scanner sc, String landlordFullName) {
        boolean propMenu = true;
        while (propMenu) {
            System.out.println("\n=== MANAGE PROPERTIES ===");
            System.out.println("1. View All Properties");
            System.out.println("2. Approve Pending Properties");
            System.out.println("3. Back");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    viewAllProperties(db);
                    break;
                case 2:
                    approvePendingProperties(db, sc, landlordFullName);
                    break;
                case 3:
                    propMenu = false;
                    break;
                default:
                    System.out.println("❌ Invalid choice.");
            }
        }
    }

    
    private static void manageContracts(config db, Scanner sc, String landlordFullName) {
        boolean contractMenu = true;
        while (contractMenu) {
            System.out.println("\n=== MANAGE CONTRACTS ===");
            System.out.println("1. View All Contracts");
            System.out.println("2. Approve Pending Contracts");
            System.out.println("3. Back");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    Contracts.viewContracts(db);
                    break;
                case 2:
                    approvePendingContracts(db, sc, landlordFullName);
                    break;
                case 3:
                    contractMenu = false;
                    break;
                default:
                    System.out.println("❌ Invalid choice.");
            }
        }
    }

 
    public static void approvePendingTenants(config db, Scanner sc) {
        System.out.println("\n=== PENDING TENANTS ===");
        String qry = "SELECT * FROM roomrental WHERE t_status = 'Pending'";
        String[] headers = {"ID", "First Name", "Last Name", "Added By Agent"};
        String[] columns = {"s_id", "s_fname", "s_lname", "added_by_agent"};
        db.viewRecords(qry, headers, columns);

        System.out.print("Enter Tenant ID to approve: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE roomrental SET t_status = 'Approved' WHERE s_id = ?";
        db.updateRecord(sql, id);
        System.out.println("✅ Tenant approved successfully!");
    }

   
    public static void viewAllRooms(config db) {
        System.out.println("\n=== ALL ROOMS ===");
        String qry = "SELECT * FROM rooms";
        String[] headers = {"Room ID", "Description", "Price", "Status", "Added By Agent", "Approved By Landlord"};
        String[] columns = {"room_id", "r_description", "r_price", "r_status", "added_by_agent", "approved_by_landlord"};
        db.viewRecords(qry, headers, columns);
    }

    public static void approvePendingRooms(config db, Scanner sc, String landlordFullName) {
        System.out.println("\n=== PENDING ROOMS ===");
        String qry = "SELECT * FROM rooms WHERE r_status = 'Pending'";
        String[] headers = {"Room ID", "Description", "Price", "Added By Agent", "Status"};
        String[] columns = {"room_id", "r_description", "r_price", "added_by_agent", "r_status"};
        db.viewRecords(qry, headers, columns);

        System.out.print("Enter Room ID to approve: ");
        int roomId = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE rooms SET r_status = 'Available', approved_by_landlord = ? WHERE room_id = ?";
        db.updateRecord(sql, landlordFullName, roomId);
        System.out.println("🏠 Room approved successfully! Approved by " + landlordFullName + ".");
    }

    public static boolean hasApprovedTenants(config db) {
        String qry = "SELECT COUNT(*) AS count FROM roomrental WHERE t_status = 'Approved'";
        List<Map<String, Object>> result = db.fetchRecords(qry);
        int count = Integer.parseInt(result.get(0).get("count").toString());
        return count > 0;
    }

   
    public static void viewAllProperties(config db) {
        System.out.println("\n=== ALL PROPERTIES ===");
        String qry = "SELECT * FROM properties";
        String[] headers = {"Property ID", "Location", "Room Type", "Status", "Added By Agent", "Approved By Landlord"};
        String[] columns = {"property_id", "location", "type_of_room", "p_status", "added_by_agent", "approved_by_landlord"};
        db.viewRecords(qry, headers, columns);
    }

    public static void approvePendingProperties(config db, Scanner sc, String landlordFullName) {
        System.out.println("\n=== PENDING PROPERTIES ===");
        String qry = "SELECT * FROM properties WHERE p_status = 'Pending'";
        String[] headers = {"Property ID", "Location", "Room Type", "Added By Agent", "Status"};
        String[] columns = {"property_id", "location", "type_of_room", "added_by_agent", "p_status"};
        db.viewRecords(qry, headers, columns);

        System.out.print("Enter Property ID to approve: ");
        int propId = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE properties SET p_status = 'Available', approved_by_landlord = ? WHERE property_id = ?";
        db.updateRecord(sql, landlordFullName, propId);
        System.out.println("🏡 Property approved successfully! Approved by " + landlordFullName + ".");
    }

  
    public static void approvePendingContracts(config db, Scanner sc, String landlordFullName) {
        System.out.println("\n=== PENDING CONTRACTS ===");
        String qry = "SELECT * FROM contracts WHERE c_status = 'Pending'";
        String[] headers = {"Contract ID", "Tenant ID", "Room ID", "Monthly Pay", "Inquired By", "Payment Method", "Status"};
        String[] columns = {"contract_id", "s_id", "r_id", "monthly_pay", "inquired_by", "payment_method", "c_status"};
        db.viewRecords(qry, headers, columns);

        System.out.print("Enter Contract ID to approve: ");
        int contractId = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE contracts SET c_status = 'Approved', approved_by = ? WHERE contract_id = ?";
        db.updateRecord(sql, landlordFullName, contractId);
        System.out.println("✅ Contract approved successfully by " + landlordFullName + "!");
    }
}
