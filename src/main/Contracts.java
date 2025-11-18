package main;

import config.config;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Contracts {

   
    public static void addContract(config db, Scanner sc, String agentFullName, int agentUserId) {
        System.out.println("\n=== ADD NEW CONTRACT ===");

       
        String roomQry = "SELECT room_id, room, r_description, r_price, r_status, added_by_agent, approved_by_landlord FROM rooms";
        List<Map<String, Object>> rooms = db.fetchRecords(roomQry);

        if (rooms.isEmpty()) {
            System.out.println("❌ No rooms available in the system.");
            return;
        }

     
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("| %-6s | %-10s | %-25s | %-8s | %-10s | %-12s | %-12s |\n",
                "ID", "Room", "Description", "Price", "Status", "Added By", "Approved By");
        System.out.println("-----------------------------------------------------------------------------------------");

        for (Map<String, Object> room : rooms) {
            String approval = room.get("approved_by_landlord") == null ? "Pending" : room.get("approved_by_landlord").toString();
            System.out.printf("| %-6s | %-10s | %-25s | %-8s | %-10s | %-12s | %-12s |\n",
                    room.get("room_id"),
                    room.get("room"),
                    room.get("r_description"),
                    room.get("r_price"),
                    room.get("r_status"),
                    room.get("added_by_agent"),
                    approval);
        }
        System.out.println("-----------------------------------------------------------------------------------------");

        
        System.out.print("Enter Room ID to create contract: ");
        int roomId = sc.nextInt();
        sc.nextLine();

        
        Map<String, Object> selectedRoom = rooms.stream()
                .filter(r -> Integer.parseInt(r.get("room_id").toString()) == roomId)
                .findFirst()
                .orElse(null);

        if (selectedRoom == null) {
            System.out.println("❌ Invalid Room ID.");
            return;
        }

       
        String approval = selectedRoom.get("approved_by_landlord") == null ? "Pending" : selectedRoom.get("approved_by_landlord").toString();
        if (approval.equalsIgnoreCase("Pending") || approval.equalsIgnoreCase("No")) {
            System.out.println("⚠️ Cannot create contract. Room not approved by landlord.");
            return;
        }

        
        String checkContractQry = "SELECT * FROM contracts WHERE r_id = ?";
        List<Map<String, Object>> existingContract = db.fetchRecords(checkContractQry, roomId);
        if (!existingContract.isEmpty()) {
            System.out.println("⚠️ Cannot create contract. Room already has an active contract.");
            return;
        }

        
        System.out.print("Enter Tenant ID for this contract: ");
        int tenantId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Payment Method (Cash, GCash, Bank Transfer): ");
        String paymentMethod = sc.nextLine();

        String sql = "INSERT INTO contracts (s_id, r_id, monthly_pay, inquired_by, payment_method, c_status, approved_by) "
                   + "VALUES (?, ?, ?, ?, ?, 'Pending', NULL)";
        db.addRecord(sql, tenantId, roomId, selectedRoom.get("r_price"), agentUserId, paymentMethod);

        System.out.println("✅ Contract added successfully! Pending approval from Landlord.");
    }

   
    public static void viewContracts(config db) {
        System.out.println("\n=== ALL CONTRACTS ===");
        String qry = "SELECT * FROM contracts";
        List<Map<String, Object>> contracts = db.fetchRecords(qry);

        if (contracts.isEmpty()) {
            System.out.println("No contracts found.");
            return;
        }

        System.out.println("-------------------------------------------------------------------------------------------------");
        System.out.printf("| %-12s | %-9s | %-7s | %-12s | %-12s | %-15s | %-10s | %-12s |\n",
                "Contract ID", "Tenant ID", "Room ID", "Monthly Pay", "Inquired By", "Payment Method", "Status", "Approved By (User ID)");
        System.out.println("-------------------------------------------------------------------------------------------------");

        for (Map<String, Object> contract : contracts) {
            String approvedBy = contract.get("approved_by") == null ? "Pending" : contract.get("approved_by").toString();
            System.out.printf("| %-12s | %-9s | %-7s | %-12s | %-12s | %-15s | %-10s | %-12s |\n",
                    contract.get("contract_id"),
                    contract.get("s_id"),
                    contract.get("r_id"),
                    contract.get("monthly_pay"),
                    contract.get("inquired_by"),
                    contract.get("payment_method"),
                    contract.get("c_status"),
                    approvedBy);
        }
        System.out.println("-------------------------------------------------------------------------------------------------");
    }

    
    public static void updateContract(config db, Scanner sc, int agentUserId) {
        System.out.print("Enter Contract ID to Update: ");
        int id = sc.nextInt();
        sc.nextLine();

        String checkQry = "SELECT c_status FROM contracts WHERE contract_id = ?";
        List<Map<String, Object>> result = db.fetchRecords(checkQry, id);
        if (result.isEmpty()) {
            System.out.println("❌ Contract not found.");
            return;
        }

        String status = result.get(0).get("c_status").toString();
        if (!status.equalsIgnoreCase("Pending")) {
            System.out.println("⚠️ Cannot update a contract that is already approved or rejected.");
            return;
        }

        System.out.print("Enter New Payment Method: ");
        String newPayment = sc.nextLine();

        String updateQry = "UPDATE contracts SET payment_method = ? WHERE contract_id = ?";
        db.updateRecord(updateQry, newPayment, id);

        System.out.println("✅ Contract updated successfully!");
    }

    //landlord
    public static void approvePendingContracts(config db, Scanner sc, int landlordUserId) {
        System.out.println("\n=== PENDING CONTRACTS ===");
        String qry = "SELECT * FROM contracts WHERE c_status = 'Pending'";
        String[] headers = {"Contract ID", "Tenant ID", "Room ID", "Monthly Pay", "Inquired By", "Payment Method", "Status", "Approved By"};
        String[] columns = {"contract_id", "s_id", "r_id", "monthly_pay", "inquired_by", "payment_method", "c_status", "approved_by"};
        db.viewRecords(qry, headers, columns);

        System.out.print("Enter Contract ID to approve: ");
        int contractId = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE contracts SET c_status = 'Approved', approved_by = ? WHERE contract_id = ?";
        db.updateRecord(sql, landlordUserId, contractId); 
        System.out.println("✅ Contract approved successfully by u_id: " + landlordUserId);
    }
}
