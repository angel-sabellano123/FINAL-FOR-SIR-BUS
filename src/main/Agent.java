package main;

import config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Agent {

    public static void agentMenu(config db, String agentFullName, int agentId) {
        Scanner sc = new Scanner(System.in);
        char cont;

        do {
            System.out.println("\n=== AGENT MENU ===");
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
                    tenantMenu(db, sc, agentFullName);   
                    break;
                case 2:
                    Properties.propertyMenu(db, agentFullName);
                    break;
                case 3:
                     roomMenu(db, sc, agentFullName, agentId);
                    break;
                case 4:
                    contractMenu(db, sc, agentFullName, agentId); // ✅ pass agentId
                    break;
                case 5:
                    System.out.println("👋 Exiting Agent Menu...");
                    return;
                default:
                    System.out.println("❌ Invalid choice.");
            }

            if (choice != 5) {
                System.out.print("Return to Agent Menu? (Y/N): ");
                cont = sc.nextLine().charAt(0);
            } else {
                cont = 'N';
            }

        } while (cont == 'Y' || cont == 'y');
    }


    private static void tenantMenu(config db, Scanner sc, String agentFullName) {
        char contTenant;
        do {
            System.out.println("\n=== TENANT MANAGEMENT ===");
            System.out.println("1. Add Tenant");
            System.out.println("2. View Tenants");
            System.out.println("3. Update Tenant");
            System.out.println("4. Delete Tenant");
            System.out.println("5. Back to Agent Menu");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    Main.addTenant(db, sc, agentFullName);
                    break;
                case 2:
                    Main.viewTenants(db);
                    break;
                case 3:
                    Main.viewTenants(db);
                    Main.updateTenant(db);
                    break;
                case 4:
                    Main.viewTenants(db);
                    Main.deleteTenant(db);
                    break;
                case 5:
                    return;
                default:
                    System.out.println("❌ Invalid choice.");
            }

            if (choice != 5) {
                System.out.print("Return to Tenant Management? (Y/N): ");
                contTenant = sc.nextLine().charAt(0);
            } else {
                contTenant = 'N';
            }

        } while (contTenant == 'Y' || contTenant == 'y');
    }

 
    private static void roomMenu(config db, Scanner sc, String agentFullName, int agentId) {
        char contRoom;
        do {
            System.out.println("\n=== ROOM MANAGEMENT ===");
            System.out.println("1. Add Room");
            System.out.println("2. View Rooms");
            System.out.println("3. Update Room");
            System.out.println("4. Delete Room");
            System.out.println("5. Back to Agent Menu");
            System.out.print("Enter Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    Room.addRoom(db, sc, agentFullName, agentId);
                    break;
                case 2:
                    Room.viewRooms(db);
                    break;
                case 3:
                    Room.viewRooms(db);
                    Room.updateRoom(db, sc);
                    break;
                case 4:
                    Room.viewRooms(db);
                    Room.deleteRoom(db, sc);
                    break;
                case 5:
                    return;
                default:
                    System.out.println("❌ Invalid choice.");
            }

            if (choice != 5) {
                System.out.print("Return to Room Management? (Y/N): ");
                contRoom = sc.nextLine().charAt(0);
            } else {
                contRoom = 'N';
            }

        } while (contRoom == 'Y' || contRoom == 'y');
    }

   
   
private static void contractMenu(config db, Scanner sc, String agentFullName, int agentId) {
    char contContract;
    do {
        System.out.println("\n=== CONTRACT MANAGEMENT ===");
        System.out.println("1. Add Contract");
        System.out.println("2. View Contracts");
        System.out.println("3. Update Contract");
        System.out.println("4. Back to Agent Menu");
        System.out.print("Enter Choice: ");
        int choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {
            case 1:
                Contracts.addContract(db, sc, agentFullName, agentId);
                break;
            case 2:
                Contracts.viewContracts(db);
                break;
            case 3:
                Contracts.viewContracts(db);
                Contracts.updateContract(db, sc, agentId);
                break;
            case 4:
                return;
            default:
                System.out.println("❌ Invalid choice.");
        }

        if (choice != 4) {
            System.out.print("Return to Contract Management? (Y/N): ");
            contContract = sc.nextLine().charAt(0);
        } else {
            contContract = 'N';
        }

    } while (contContract == 'Y' || contContract == 'y');
}


    
    private static boolean hasApprovedTenants(config db) {
        String qry = "SELECT COUNT(*) AS count FROM roomrental WHERE t_status = 'Approved'";
        List<Map<String, Object>> result = db.fetchRecords(qry);
        int count = Integer.parseInt(result.get(0).get("count").toString());
        return count > 0;
    }
}
