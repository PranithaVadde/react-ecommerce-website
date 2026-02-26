package com.ecommerce.dao;

import com.ecommerce.entity.CartProduct;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class OrderDao {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private ProductDao productDao;

    // Insert order line items and decrease product inventory.
    private void createOrderDetail(Connection conn, int orderId, List<CartProduct> cartProducts) {
        String sql = "INSERT INTO order_detail (fk_order_id, fk_product_id, product_quantity, product_price) VALUES (?, ?, ?, ?)";
        for (CartProduct cartProduct : cartProducts) {
            productDao.decreaseProductAmount(cartProduct.getProduct().getId(), cartProduct.getQuantity());
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, orderId);
                ps.setInt(2, cartProduct.getProduct().getId());
                ps.setInt(3, cartProduct.getQuantity());
                ps.setDouble(4, cartProduct.getPrice());
                ps.executeUpdate();
            } catch (SQLException e) {
                System.out.println("Create order_detail catch: " + e.getMessage());
            }
        }
    }

    // Insert a new order record then insert all its line items.
    // Uses RETURNING to get the new order id atomically (PostgreSQL).
    public void createOrder(int accountId, double totalPrice, List<CartProduct> cartProducts) {
        String sql = "INSERT INTO \"order\" (fk_account_id, order_total) VALUES (?, ?) RETURNING order_id";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setDouble(2, totalPrice);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int orderId = rs.getInt(1);
                    createOrderDetail(conn, orderId, cartProducts);
                }
            }
        } catch (SQLException e) {
            System.out.println("Create order catch: " + e.getMessage());
        }
    }

    // Get all order line items that contain a specific product (for seller view).
    public List<CartProduct> getSellerOrderDetail(int productId) {
        List<CartProduct> list = new ArrayList<>();
        String sql = "SELECT * FROM order_detail WHERE fk_product_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product product = productDao.getProduct(rs.getInt(3));
                    int quantity = rs.getInt(4);
                    double price = rs.getDouble(5);
                    list.add(new CartProduct(product, quantity, price));
                }
            }
        } catch (SQLException e) {
            System.out.println("Query cart product list catch: " + e.getMessage());
        }
        return list;
    }

    // Get the order history (summary) for a customer.
    public List<Order> getOrderHistory(int accountId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM \"order\" WHERE fk_account_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int orderId = rs.getInt(1);
                    double orderTotal = rs.getDouble(3);
                    Date orderDate = rs.getDate(4);
                    list.add(new Order(orderId, orderTotal, orderDate));
                }
            }
        } catch (SQLException e) {
            System.out.println("Order history catch: " + e.getMessage());
        }
        return list;
    }

    // Get the line items for a specific order.
    public List<CartProduct> getOrderDetailHistory(int orderId) {
        List<CartProduct> list = new ArrayList<>();
        String sql = "SELECT * FROM order_detail WHERE fk_order_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product product = productDao.getProduct(rs.getInt(3));
                    int quantity = rs.getInt(4);
                    double price = rs.getDouble(5);
                    list.add(new CartProduct(product, quantity, price));
                }
            }
        } catch (SQLException e) {
            System.out.println("Get order detail catch: " + e.getMessage());
        }
        return list;
    }
}
