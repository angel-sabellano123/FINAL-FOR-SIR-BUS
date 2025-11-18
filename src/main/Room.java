package main;

import config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Room {

    
    public static void addRoom(config db, Scanner sc, String agentFullName, int agentId) {
        System.out.println("\n=== ADD NEW ROOM ===");

       
        String propQry = "SELECT property_id, s_id, location, type_of_room, p_status, added_by_agent, approved_by_landlord FROM properties";
        List<Map<String, Object>> properties = db.fetchRecords(propQry);

        if (properties.isEmpty()) {
            System.out.println("⚠️ No properties found in the system.");
            return;
        }


        System.out.println("-------------------------------------------------------------------------------------------");
        System.out.printf("| %-6s | %-5s | %-20s | %-15s | %-10s | %-12s | %-15s |\n",
                "ID", "S_ID", "Location", "Type of Room", "Status", "Added By", "Approved By");
        System.out.println("-------------------------------------------------------------------------------------------");

        for (Map<String, Object> prop : properties) {
            System.out.printf("| %-6s | %-5s | %-20s | %-15s | %-10s | %-12s | %-15s |\n",
                    prop.get("property_id"),
                    prop.get("s_id"),
                    prop.get("location"),
                    prop.get("type_of_room"),
                    prop.get("p_status"),
                    prop.get("added_by_agent"),
                    prop.get("approved_by_landlord"));
        }
        System.out.println("-------------------------------------------------------------------------------------------");

       
        System.out.print("Enter Property ID to assign room: ");
        int propertyId = sc.nextInt();
        sc.nextLine();

   
        Map<String, Object> selectedProperty = properties.stream()
                .filter(p -> Integer.parseInt(p.get("property_id").toString()) == propertyId)
                .findFirst()
                .orElse(null);

        if (selectedProperty == null) {
            System.out.println("❌ Property not found.");
            return;
        }

       
        String approvedBy = selectedProperty.get("approved_by_landlord") != null ?
                selectedProperty.get("approved_by_landlord").toString() : "";
        if (approvedBy.isEmpty()) {
            System.out.println("⚠️ Cannot add room. Property is not approved by landlord yet.");
            return;
        }

       
        String tenantIdStr = selectedProperty.get("s_id") != null ? selectedProperty.get("s_id").toString() : "";
        if (tenantIdStr.isEmpty()) {
            System.out.println("⚠️ Cannot add room. No tenant assigned to this property yet.");
            return;
        }
        int tenantId = Integer.parseInt(tenantIdStr);


        String roomCheckQry = "SELECT * FROM rooms WHERE property_id = ?";
        List<Map<String, Object>> existingRoom = db.fetchRecords(roomCheckQry, propertyId);
        if (!existingRoom.isEmpty()) {
            System.out.println("⚠️ This property already has a room assigned. Cannot add another room.");
            return;
        }

     
        System.out.print("Enter Room Description: ");
        String description = sc.nextLine();
        while (description.trim().isEmpty()) {
            System.out.print("❌ Description cannot be empty. Enter Room Description: ");
            description = sc.nextLine();
        }

        System.out.print("Enter Room Price: ");
        String price = sc.nextLine();
        while (price.trim().isEmpty() || !price.matches("\\d+(\\.\\d{1,2})?")) {
            System.out.print("❌ Invalid price. Enter a valid Room Price: ");
            price = sc.nextLine();
        }

     
        String qry = "INSERT INTO rooms (r_description, r_price, r_status, added_by_agent, approved_by_landlord, room, property_id) " +
                "VALUES (?, ?, 'Pending', ?, ?, ?, ?)";
        db.addRecord(qry, description, price, agentFullName, approvedBy, tenantId, propertyId);

        System.out.println("✅ Room successfully added under Property ID: " + propertyId + " and Tenant ID: " + tenantId);
    }

   
    public static void viewRooms(config db) {
        System.out.println("\n=== ALL ROOMS ===");
        String qry = "SELECT * FROM rooms";
        List<Map<String, Object>> rooms = db.fetchRecords(qry);

        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
            return;
        }

        System.out.println("--------------------------------------------------------------");
        System.out.printf("| %-5s | %-20s | %-10s | %-10s | %-10s | %-15s |\n",
                "ID", "Description", "Tenant ID", "Price", "Status", "Added By");
        System.out.println("--------------------------------------------------------------");

        for (Map<String, Object> room : rooms) {
            System.out.printf("| %-5s | %-20s | %-10s | %-10s | %-10s | %-15s |\n",
                    room.get("room_id"),
                    room.get("r_description"),
                    room.get("room"), // tenant ID
                    room.get("r_price"),
                    room.get("r_status"),
                    room.get("added_by_agent"));
        }

        System.out.println("--------------------------------------------------------------");
    }

   
    public static void viewPendingRooms(config db, Scanner sc) {
        System.out.println("\n=== PENDING ROOMS ===");
        String qry = "SELECT room_id, r_description, r_price, added_by_agent, r_status FROM rooms WHERE r_status = 'Pending'";
        List<Map<String, Object>> rooms = db.fetchRecords(qry);

        if (rooms.isEmpty()) {
            System.out.println("No pending rooms found.");
            return;
        }

        System.out.println("--------------------------------------------------------------");
        System.out.printf("| %-7s | %-20s | %-10s | %-15s | %-10s |\n",
                "Room ID", "Description", "Price", "Added By", "Status");
        System.out.println("--------------------------------------------------------------");

        for (Map<String, Object> room : rooms) {
            System.out.printf("| %-7s | %-20s | %-10s | %-15s | %-10s |\n",
                    room.get("room_id"),
                    room.get("r_description"),
                    room.get("r_price"),
                    room.get("added_by_agent"),
                    room.get("r_status"));
        }

        System.out.println("--------------------------------------------------------------");

        
        System.out.print("Enter Room ID to approve: ");
        int roomId = sc.nextInt();
        sc.nextLine();

        String approveQry = "UPDATE rooms SET r_status = 'Available' WHERE room_id = ?";
        db.updateRecord(approveQry, roomId);
        System.out.println("✅ Room approved successfully.");
    }

 
    public static void updateRoom(config db, Scanner sc) {
        System.out.print("Enter Room ID to update: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter new Description: ");
        String desc = sc.nextLine();
        while (desc.trim().isEmpty()) {
            System.out.print("❌ Description cannot be empty. Enter new Description: ");
            desc = sc.nextLine();
        }

        System.out.print("Enter new Price: ");
        String price = sc.nextLine();
        while (price.trim().isEmpty() || !price.matches("\\d+(\\.\\d{1,2})?")) {
            System.out.print("❌ Invalid price. Enter a valid new Price: ");
            price = sc.nextLine();
        }

        String qry = "UPDATE rooms SET r_description = ?, r_price = ? WHERE room_id = ?";
        db.updateRecord(qry, desc, price, id);

        System.out.println("✅ Room updated successfully.");
    }


    public static void deleteRoom(config db, Scanner sc) {
        System.out.print("Enter Room ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine();

        String qry = "DELETE FROM rooms WHERE room_id = ?";
        db.deleteRecord(qry, id);

        System.out.println("🗑️ Room deleted successfully.");
    }
}
