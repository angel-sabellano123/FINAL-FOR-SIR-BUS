package main;

import config.config;
import java.util.*;

public class Properties {

    
    public static void addProperty(config db, Scanner sc, String agentFullName) {
        System.out.println("\n=== ADD NEW PROPERTY ===");

        System.out.print("Enter Tenant ID to link this property: ");
        int tenantId = sc.nextInt();
        sc.nextLine();

        String checkTenantQry = "SELECT * FROM roomrental WHERE s_id = ?";
        List<Map<String, Object>> tenantResult = db.fetchRecords(checkTenantQry, tenantId);
        if (tenantResult.isEmpty()) {
            System.out.println("❌ Tenant ID not found. Cannot add property.");
            return;
        }

        String checkExistingProperty = "SELECT * FROM properties WHERE s_id = ?";
        List<Map<String, Object>> propertyResult = db.fetchRecords(checkExistingProperty, tenantId);
        if (!propertyResult.isEmpty()) {
            System.out.println("⚠️ Tenant already has a property. Cannot add another.");
            return;
        }

        
        System.out.print("Enter Property Location: ");
        String location = sc.nextLine();
        while (location.trim().isEmpty()) {
            System.out.print("❌ Location cannot be empty. Enter Property Location: ");
            location = sc.nextLine();
        }

        
        System.out.print("Enter Room Type (Studio, Family, One-Bedroom, Two-Bedroom): ");
        String typeOfRoom = sc.nextLine();
        List<String> allowedTypes = Arrays.asList("Studio", "Family", "One-Bedroom", "Two-Bedroom");
        while (!allowedTypes.contains(typeOfRoom)) {
            System.out.print("❌ Invalid Room Type. Enter Room Type (Studio, Family, One-Bedroom, Two-Bedroom): ");
            typeOfRoom = sc.nextLine();
        }

        String sql = "INSERT INTO properties (s_id, location, type_of_room, p_status, added_by_agent) VALUES (?, ?, ?, 'Pending', ?)";
        db.addRecord(sql, tenantId, location, typeOfRoom, agentFullName);

        System.out.println("✅ Property added successfully! Pending approval from Landlord.");
    }

  
    public static void viewProperties(config db) {
        System.out.println("\n=== ALL PROPERTIES ===");
        String qry = "SELECT * FROM properties";
        String[] headers = {"Property ID", "Tenant ID", "Location", "Room Type", "Status", "Added By Agent", "Approved By Landlord"};
        String[] columns = {"property_id", "s_id", "location", "type_of_room", "p_status", "added_by_agent", "approved_by_landlord"};
        db.viewRecords(qry, headers, columns);
    }

  
    public static void updateProperty(config db, Scanner sc) {
        System.out.print("Enter Property ID to Update: ");
        int id = sc.nextInt();
        sc.nextLine();

        String checkQry = "SELECT p_status FROM properties WHERE property_id = ?";
        List<Map<String, Object>> result = db.fetchRecords(checkQry, id);
        if (result.isEmpty()) {
            System.out.println("❌ Property not found.");
            return;
        }
        String status = result.get(0).get("p_status") == null ? "Pending" : result.get(0).get("p_status").toString();
        if (!status.equalsIgnoreCase("Pending")) {
            System.out.println("⚠️ Cannot update property that has already been approved.");
            return;
        }

      
        System.out.print("Enter New Location: ");
        String newLocation = sc.nextLine();
        while (newLocation.trim().isEmpty()) {
            System.out.print("❌ Location cannot be empty. Enter New Location: ");
            newLocation = sc.nextLine();
        }

        
        System.out.print("Enter New Room Type: ");
        String newType = sc.nextLine();
        List<String> allowedTypes = Arrays.asList("Studio", "Family", "One-Bedroom", "Two-Bedroom");
        while (!allowedTypes.contains(newType)) {
            System.out.print("❌ Invalid Room Type. Enter New Room Type (Studio, Family, One-Bedroom, Two-Bedroom): ");
            newType = sc.nextLine();
        }

        String updateQry = "UPDATE properties SET location = ?, type_of_room = ? WHERE property_id = ?";
        db.updateRecord(updateQry, newLocation, newType, id);
        System.out.println("✅ Property updated successfully!");
    }

   
    public static void deleteProperty(config db, Scanner sc) {
        System.out.print("Enter Property ID to Delete: ");
        int id = sc.nextInt();
        sc.nextLine();

        String checkQry = "SELECT * FROM properties WHERE property_id = ?";
        List<Map<String, Object>> result = db.fetchRecords(checkQry, id);
        if (result.isEmpty()) {
            System.out.println("❌ Property not found.");
            return;
        }

        String delQry = "DELETE FROM properties WHERE property_id = ?";
        db.deleteRecord(delQry, id);
        System.out.println("🗑️ Property deleted successfully!");
    }

    public static void fixNullProperties(config db) {
        String sql = "UPDATE properties SET p_status = 'Pending' WHERE p_status IS NULL";
        db.updateRecord(sql);
        String sql2 = "UPDATE properties SET added_by_agent = 'Unknown' WHERE added_by_agent IS NULL";
        db.updateRecord(sql2);
        System.out.println("✅ Fixed old property records with null values.");
    }

   
    public static void propertyMenu(config db, String agentFullName) {
        Scanner sc = new Scanner(System.in);
        char cont;

        do {
            System.out.println("\n=== PROPERTY MENU ===");
            System.out.println("1. Add Property");
            System.out.println("2. View Properties");
            System.out.println("3. Update Property");
            System.out.println("4. Delete Property");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    Main.viewTenants(db);
                    addProperty(db, sc, agentFullName);
                    break;
                case 2:
                    viewProperties(db);
                    break;
                case 3:
                    viewProperties(db);
                    updateProperty(db, sc);
                    break;
                case 4:
                    viewProperties(db);
                    deleteProperty(db, sc);
                    break;
                case 5:
                    System.out.println("👋 Returning to previous menu.");
                    return;
                default:
                    System.out.println("❌ Invalid choice.");
            }

            System.out.print("Return to Property Menu? (Y/N): ");
            cont = sc.nextLine().charAt(0);

        } while (cont == 'Y' || cont == 'y');
    }
}
