package repository;

import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    public void showAvailableWorkspaces() {
        String sql = "SELECT * FROM workspaces";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- Available workspaces ---");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id") +
                        " | " + rs.getString("name") +
                        " | " + rs.getDouble("hourly_rate") + " tg/h");
            }
        } catch (SQLException e) {
            System.out.println("Error showing workspaces: " + e.getMessage());
        }
    }

    public boolean workspaceExists(int id) {
        String sql = "SELECT id FROM workspaces WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            System.out.println("workspaceExists error: " + e.getMessage());
            return false;
        }
    }

    public void createBooking(String userName, int wsId, double price) {
        String sql = "INSERT INTO bookings (user_name, workspace_id, total_price) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userName);
            pstmt.setInt(2, wsId);
            pstmt.setDouble(3, price);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Booking error: " + e.getMessage());
        }
    }

    public void showAllBookings() {
        String sql = "SELECT user_name, total_price, booking_date FROM bookings ORDER BY booking_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- GLOBAL BOOKING HISTORY ---");
            while (rs.next()) {
                String name = rs.getString("user_name");
                double price = rs.getDouble("total_price");
                Timestamp date = rs.getTimestamp("booking_date");

                System.out.println("User: [" + name + "] | Price: " + price + " tg | Date: " + date);
            }
        } catch (SQLException e) {
            System.out.println("Error reading history: " + e.getMessage());
        }
    }

    public void showAllBookingsFullInfo() {
        String sql =
                "SELECT b.id AS booking_id, b.user_name, " +
                        "w.name AS workspace_name, w.hourly_rate, " +
                        "c.title AS category_title, " +
                        "b.total_price, b.booking_date " +
                        "FROM bookings b " +
                        "JOIN workspaces w ON b.workspace_id = w.id " +
                        "LEFT JOIN workspace_categories c ON w.category_id = c.id " +
                        "ORDER BY b.booking_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- FULL BOOKING HISTORY (JOIN) ---");

            List<model.FullBookingInfo> list = new ArrayList<>();

            while (rs.next()) {
                int bookingId = rs.getInt("booking_id");
                String userName = rs.getString("user_name");

                String workspaceName = rs.getString("workspace_name");
                double hourlyRate = rs.getDouble("hourly_rate");

                String categoryTitle = rs.getString("category_title");
                if (categoryTitle == null) categoryTitle = "No category";

                double totalPrice = rs.getDouble("total_price");

                Timestamp ts = rs.getTimestamp("booking_date");
                java.time.LocalDateTime bookingDate = (ts != null) ? ts.toLocalDateTime() : null;

                list.add(new model.FullBookingInfo(
                        bookingId,
                        userName,
                        workspaceName,
                        hourlyRate,
                        categoryTitle,
                        totalPrice,
                        bookingDate
                ));
            }

            // lambda (требование из LMS)
            list.forEach(info -> System.out.println(
                    "Booking#" + info.getBookingId() +
                            " | User: " + info.getUserName() +
                            " | Workspace: " + info.getWorkspaceName() +
                            " | Category: " + info.getCategoryTitle() +
                            " | Rate: " + info.getHourlyRate() +
                            " | Total: " + info.getTotalPrice() +
                            " | Date: " + info.getBookingDate()
            ));

        } catch (SQLException e) {
            System.out.println("Error reading full booking history: " + e.getMessage());
        }
    }
}
