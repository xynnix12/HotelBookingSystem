import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.ArrayList;

public class HotelBookingSystem {

    public static void main(String[] args) {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/hotel_db",
                    "root",
                    "root"
            );

            System.out.println("Connection Established\n");

            Scanner sc = new Scanner(System.in);
            ArrayList<Integer> occupiedRooms = new ArrayList<>();
            String loadRoomsQuery =
            	    "SELECT DISTINCT room_no FROM bookings WHERE active=true";
            PreparedStatement lrps = con.prepareStatement(loadRoomsQuery);

            ResultSet lrs = lrps.executeQuery();

            while(lrs.next()) {

                occupiedRooms.add(lrs.getInt("room_no"));

            }
            while(true) {

                System.out.println("\n===== HOTEL BOOKING SYSTEM =====");

                System.out.println("1. Add Customer");
                System.out.println("2. Add Room");
                System.out.println("3. View Customer Details");
                System.out.println("4. View Available Rooms");
                System.out.println("5. Check In");
                System.out.println("6. Check Out");
                System.out.println("7. Generate Bill");
                System.out.println("8. Delete Room");
                System.out.println("9. Exit");

                System.out.print("Enter Choice: ");

                int choice = sc.nextInt();

                switch(choice) {

                    case 1:

                        sc.nextLine();

                        System.out.print("Enter Customer Name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter Phone Number: ");
                        String phone = sc.nextLine();

                        String customerQuery =
                                "INSERT INTO customers(name,phone) VALUES(?,?)";

                        PreparedStatement cps =
                                con.prepareStatement(customerQuery);

                        cps.setString(1, name);
                        cps.setString(2, phone);

                        cps.executeUpdate();

                        System.out.println("Customer Added");

                        break;

                    case 2:

                        System.out.print("Enter Room Number: ");
                        int roomNo = sc.nextInt();

                        sc.nextLine();

                        System.out.print("Enter Room Type: ");
                        String type = sc.nextLine();

                        System.out.print("Enter Price: ");
                        double price = sc.nextDouble();

                        String roomQuery =
                                "INSERT INTO rooms VALUES(?,?,?,?)";

                        PreparedStatement rps =
                                con.prepareStatement(roomQuery);

                        rps.setInt(1, roomNo);
                        rps.setString(2, type);
                        rps.setDouble(3, price);
                        rps.setBoolean(4, true);

                        rps.executeUpdate();

                        System.out.println("Room Added");

                        break;

                    case 3:

                    	String viewCustomerQuery = "SELECT * FROM customers";

                    	PreparedStatement vcps = con.prepareStatement(viewCustomerQuery);

                    	ResultSet crs = vcps.executeQuery();
                    	
                        System.out.println("\n===== CUSTOMER DETAILS =====");

                        while(crs.next()) {

                        	System.out.println("Customer ID: " + crs.getInt("customer_id"));

                        	System.out.println("Name: " + crs.getString("name"));

                        	System.out.println("Phone: " + crs.getString("phone"));

                            System.out.println("----------------------");
                        }

                        break;

                    case 4:

                    	String roomViewQuery = "SELECT * FROM rooms";

                    	PreparedStatement vrps = con.prepareStatement(roomViewQuery);

                    	ResultSet rrs = vrps.executeQuery();

                    	System.out.println("\n===== AVAILABLE ROOMS =====");

                    	while(rrs.next()) {

                    	    int roomNo1 = rrs.getInt("room_no");

                    	    if(!occupiedRooms.contains(roomNo1)) {

                    	        System.out.println("Room Number: " + roomNo1);

                    	        System.out.println("Room Type: " + rrs.getString("room_type"));

                    	        System.out.println("Price: " + rrs.getDouble("price"));

                    	        System.out.println("----------------------");
                    	    }
                    	}

                        break;

                    case 5:

                    	System.out.print("Enter Customer ID: ");
                	    int customerId = sc.nextInt();

                	    System.out.print("Enter Room Number: ");
                	    int checkInRoom = sc.nextInt();

                	    if(occupiedRooms.contains(checkInRoom)) {
                	        System.out.println("Room Already Occupied");
                	        break;
                	    }

                	    occupiedRooms.add(checkInRoom);

                	    System.out.print("Enter Number Of Days To Stay: ");
                	    int stayDays = sc.nextInt();

                	    LocalDate checkInDate = LocalDate.now();

                	    Calendar cal = Calendar.getInstance();

                	    cal.add(Calendar.DATE, stayDays);

                	    java.sql.Date checkOutDate = new java.sql.Date(cal.getTimeInMillis());

                	    String bookingQuery =
                	    		"INSERT INTO bookings(customer_id,room_no,check_in,check_out,total_bill,active) VALUES(?,?,?,?,?,?)";

                	    PreparedStatement bps = con.prepareStatement(bookingQuery);

                	    bps.setInt(1, customerId);
                	    bps.setInt(2, checkInRoom);
                	    bps.setString(3, checkInDate.toString());
                	    bps.setDate(4, checkOutDate);
                	    bps.setDouble(5, 0);
                	    bps.setBoolean(6, true);
                	    
                	    bps.executeUpdate();

                	    System.out.println("Customer Checked In");

                	    System.out.println("Check In Date: " + checkInDate);

                	    System.out.println("Check Out Date: " + checkOutDate);

                	    break;
                	    
                    case 6:

                    	System.out.print("Enter Room Number: ");

                	    int checkoutRoom = sc.nextInt();
                	    occupiedRooms.remove(Integer.valueOf(checkoutRoom));
                	    
                	    String updateBooking =
                	    		"UPDATE bookings SET active=false WHERE room_no=?";

                	    		PreparedStatement ubps =
                	    		con.prepareStatement(updateBooking);

                	    		ubps.setInt(1, checkoutRoom);

                	    		ubps.executeUpdate();

                	    LocalDate checkoutDate = LocalDate.now();

                	    Calendar checkoutCal = Calendar.getInstance();

                	    System.out.println("Customer Checked Out");

                	    System.out.println("Check Out Date: " + checkoutDate);

                	    System.out.println("Check Out Time: " + checkoutCal.getTime());

                        break;

                    case 7:

                        System.out.print("Enter Customer ID: ");
                        int billCustomerId = sc.nextInt();

                        String billQuery =
                                "SELECT * FROM bookings b, rooms r, customers c " +
                                "WHERE b.room_no=r.room_no " +
                                "AND b.customer_id=c.customer_id " +
                                "AND b.customer_id=?";

                        PreparedStatement ps = con.prepareStatement(billQuery);

                        ps.setInt(1, billCustomerId);

                        ResultSet rs = ps.executeQuery();

                        if(rs.next()) {

                            String customerName = rs.getString("name");

                            int billRoomNo = rs.getInt("room_no");

                            double roomPrice = rs.getDouble("price");

                            String checkIn = rs.getString("check_in");

                            String checkOut = rs.getString("check_out");

                            java.sql.Date inDate = java.sql.Date.valueOf(checkIn);

                            java.sql.Date outDate = java.sql.Date.valueOf(checkOut);

                            long days =
                                    (outDate.getTime() - inDate.getTime())
                                    / (1000 * 60 * 60 * 24);

                            if(days == 0) {

                                days = 1;

                            }

                            double totalBill = days * roomPrice;

                            System.out.println("\n========================================");
                            System.out.println("             HOTEL INVOICE");
                            System.out.println("========================================");
                            System.out.println("Customer Name : " + customerName);
                            System.out.println("Room Number   : " + billRoomNo);
                            System.out.println("Check In Date : " + checkIn);
                            System.out.println("Check Out Date: " + checkOut);
                            System.out.println("Days Stayed   : " + days);
                            System.out.println("Rate Per Day  : Rs. " + roomPrice);
                            System.out.println("----------------------------------------");
                            System.out.println("TOTAL BILL    : Rs. " + totalBill);
                            System.out.println("========================================");
                            System.out.println("       Thank You, Visit Again!");
                            System.out.println("========================================");

                            FileWriter fw =
                                    new FileWriter(customerName + "_Bill.txt");

                            fw.write("========================================\n");
                            fw.write("             HOTEL INVOICE\n");
                            fw.write("========================================\n");
                            fw.write("Customer Name : " + customerName + "\n");
                            fw.write("Room Number   : " + billRoomNo + "\n");
                            fw.write("Check In Date : " + checkIn + "\n");
                            fw.write("Check Out Date: " + checkOut + "\n");
                            fw.write("Days Stayed   : " + days + "\n");
                            fw.write("Rate Per Day  : Rs. " + roomPrice + "\n");
                            fw.write("----------------------------------------\n");
                            fw.write("TOTAL BILL    : Rs. " + totalBill + "\n");
                            fw.write("========================================\n");
                            fw.write("       Thank You, Visit Again!\n");
                            fw.write("========================================");

                            fw.close();

                            System.out.println("\nBill Saved Successfully");

                        }

                        else {

                            System.out.println("Booking Not Found");

                        }

                        break;
                    
                    case 8:

                        System.out.print("Enter Room Number To Delete: ");
                        int deleteRoomNo = sc.nextInt();

                        if(occupiedRooms.contains(deleteRoomNo)) {

                            System.out.println("Cannot Delete Occupied Room");
                            break;

                        }

                        String checkBookingQuery =
                                "SELECT * FROM bookings WHERE room_no=?";

                        PreparedStatement cbps =
                                con.prepareStatement(checkBookingQuery);

                        cbps.setInt(1, deleteRoomNo);

                        ResultSet brs = cbps.executeQuery();

                        if(brs.next()) {

                            System.out.println("Rooms with booking history cannot be deleted to preserve data integrity.");

                        }

                        else {

                            String deleteQuery =
                                    "DELETE FROM rooms WHERE room_no=?";

                            PreparedStatement dps =
                                    con.prepareStatement(deleteQuery);

                            dps.setInt(1, deleteRoomNo);

                            int rows = dps.executeUpdate();

                            if(rows > 0)
                                System.out.println("Room Deleted Successfully");
                            else
                                System.out.println("Room Not Found");

                        }

                        break;
                    case 9:

                        System.out.println("Thank You");

                        System.exit(0);

                    default:

                        System.out.println("Invalid Choice");
                }
            }

        }

        catch(Exception e) {

            System.out.println(e);
        }
    }
}