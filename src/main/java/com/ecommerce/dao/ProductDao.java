package com.ecommerce.dao;

import com.ecommerce.entity.Account;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Repository
public class ProductDao {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private AccountDao accountDao;

    @Autowired
    private CategoryDao categoryDao;

    // Convert BYTEA image to Base64 string (PostgreSQL returns byte[] directly).
    private String getBase64Image(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    // Shared helper: execute a parameterized SELECT and map rows to a Product list.
    private List<Product> getListProductQuery(String sql, Object... params) {
        List<Product> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt(1);
                    String name = rs.getString(2);
                    double price = rs.getDouble(4);
                    String description = rs.getString(5);
                    Category category = categoryDao.getCategory(rs.getInt(6));
                    Account account = accountDao.getAccount(rs.getInt(7));
                    boolean isDeleted = rs.getBoolean(8);
                    int amount = rs.getInt(9);
                    byte[] imageBytes = rs.getBytes(3);
                    String base64Image = (imageBytes != null) ? getBase64Image(imageBytes) : null;
                    list.add(new Product(id, name, base64Image, price, description, category, account, isDeleted, amount));
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return list;
    }

    // Get all non-deleted products.
    public List<Product> getAllProducts() {
        return getListProductQuery("SELECT * FROM product WHERE product_is_deleted = false");
    }

    // Get a single product by id.
    public Product getProduct(int productId) {
        Product product = new Product();
        String sql = "SELECT * FROM product WHERE product_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    product.setId(rs.getInt(1));
                    product.setName(rs.getString(2));
                    product.setPrice(rs.getDouble(4));
                    product.setDescription(rs.getString(5));
                    product.setCategory(categoryDao.getCategory(rs.getInt(6)));
                    product.setAccount(accountDao.getAccount(rs.getInt(7)));
                    product.setDeleted(rs.getBoolean(8));
                    product.setAmount(rs.getInt(9));
                    byte[] imageBytes = rs.getBytes(3);
                    if (imageBytes != null) {
                        product.setBase64Image(getBase64Image(imageBytes));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return product;
    }

    // Get all non-deleted products for a given category.
    public List<Product> getAllCategoryProducts(int categoryId) {
        return getListProductQuery(
                "SELECT * FROM product WHERE fk_category_id = ? AND product_is_deleted = false",
                categoryId);
    }

    // Search non-deleted products by name keyword.
    public List<Product> searchProduct(String keyword) {
        return getListProductQuery(
                "SELECT * FROM product WHERE product_name LIKE ? AND product_is_deleted = false",
                "%" + keyword + "%");
    }

    // Get all products (including deleted) belonging to a seller.
    public List<Product> getSellerProducts(int sellerId) {
        return getListProductQuery("SELECT * FROM product WHERE fk_account_id = ?", sellerId);
    }

    // Soft-delete a product by its id.
    public void removeProduct(Product product) {
        String sql = "UPDATE product SET product_is_deleted = true WHERE product_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, product.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // Add a new product.
    public void addProduct(String productName, InputStream productImage, double productPrice,
                           String productDescription, int productCategory, int sellerId,
                           int productAmount) {
        String sql = "INSERT INTO product (product_name, product_image, product_price, product_description, "
                + "fk_category_id, fk_account_id, product_is_deleted, product_amount) "
                + "VALUES (?, ?, ?, ?, ?, ?, false, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productName);
            ps.setBinaryStream(2, productImage);
            ps.setDouble(3, productPrice);
            ps.setString(4, productDescription);
            ps.setInt(5, productCategory);
            ps.setInt(6, sellerId);
            ps.setInt(7, productAmount);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // Edit an existing product. Image is only updated when a new one is provided.
    public void editProduct(int productId, String productName, InputStream productImage,
                            double productPrice, String productDescription, int productCategory,
                            int productAmount) {
        if (productImage != null) {
            String sql = "UPDATE product SET product_name = ?, product_image = ?, product_price = ?, "
                    + "product_description = ?, fk_category_id = ?, product_amount = ? "
                    + "WHERE product_id = ?";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, productName);
                ps.setBinaryStream(2, productImage);
                ps.setDouble(3, productPrice);
                ps.setString(4, productDescription);
                ps.setInt(5, productCategory);
                ps.setInt(6, productAmount);
                ps.setInt(7, productId);
                ps.executeUpdate();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        } else {
            String sql = "UPDATE product SET product_name = ?, product_price = ?, "
                    + "product_description = ?, fk_category_id = ?, product_amount = ? "
                    + "WHERE product_id = ?";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, productName);
                ps.setDouble(2, productPrice);
                ps.setString(3, productDescription);
                ps.setInt(4, productCategory);
                ps.setInt(5, productAmount);
                ps.setInt(6, productId);
                ps.executeUpdate();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // Get 12 products for the given page index (1-based). PostgreSQL uses LIMIT n OFFSET m.
    public List<Product> get12ProductsOfPage(int index) {
        int offset = (index - 1) * 12;
        return getListProductQuery(
                "SELECT * FROM product WHERE product_is_deleted = false LIMIT 12 OFFSET ?",
                offset);
    }

    // Count total non-deleted products (used for pagination).
    public int getTotalNumberOfProducts() {
        String sql = "SELECT COUNT(*) FROM product WHERE product_is_deleted = false";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 0;
    }

    // Decrease a product's inventory by the purchased quantity.
    public void decreaseProductAmount(int productId, int productAmount) {
        String sql = "UPDATE product SET product_amount = product_amount - ? WHERE product_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productAmount);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
