import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DbConnection {
    // XAMPP default MySQL settings
    private static final String URL = "jdbc:mysql://localhost:3306/ecommerce";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Get a database connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Save or update a customer order status (Thread-safe)
    public static void saveOrder(int orderId, String customerName, String productId, int quantity, String status) {
        String sql = "INSERT INTO customer_orders (order_id, customer_name, product_id, quantity, status) " +
                     "VALUES (?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE customer_name = VALUES(customer_name), " + "product_id = VALUES(product_id), quantity = VALUES(quantity), " + "status = VALUES(status)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            stmt.setString(2, customerName);
            stmt.setString(3, productId);
            stmt.setInt(4, quantity);
            stmt.setString(5, status);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("DB Error saving order " + orderId + ": " + e.getMessage());
        }
    }

    // Update remaining stock in the database
    public static void updateInventory(String productId, int newStock) {
        String sql = "UPDATE inventory SET stock_quantity = ? WHERE product_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, newStock);
            stmt.setString(2, productId);
            int rows = stmt.executeUpdate();
            if (rows == 0) {
                System.err.println("DB Warning: no inventory row for " + productId);
            }

        } catch (SQLException e) {
            System.err.println("DB Error updating inventory: " + e.getMessage());
        }
    }

    // Now properly INSIDE the DbConnection class!
    public static void saveAllResults(java.util.List<CustomerOrder> orders, InventoryManager inventory) {
        for (CustomerOrder order : orders) {
            saveOrder(
                order.getOrderId(),
                order.getCustomerName(),
                order.getProductName(),
                order.getQuantity(),
                order.getStatus().name()
            );
        }

        updateInventory(CustomerOrder.PRODUCT_A, inventory.getAvailableStock(CustomerOrder.PRODUCT_A));
        updateInventory(CustomerOrder.PRODUCT_B, inventory.getAvailableStock(CustomerOrder.PRODUCT_B));
        System.out.println("\n[DB] All " + orders.size() + " orders and final inventory saved to MySQL!");
    }
}
