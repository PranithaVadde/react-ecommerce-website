package com.ecommerce.dao;

import com.ecommerce.entity.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.*;
import java.util.Base64;

@Repository
public class AccountDao {

    @Autowired
    private DataSource dataSource;

    // Convert BYTEA image to Base64 string (PostgreSQL returns byte[] directly).
    private String getBase64Image(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    // Shared helper: execute a parameterized SELECT and map to Account.
    private Account queryGetAccount(String sql, Object... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account();
                    account.setId(rs.getInt(1));
                    account.setUsername(rs.getString(2));
                    account.setPassword(rs.getString(3));
                    account.setIsSeller(rs.getInt(4));
                    account.setIsAdmin(rs.getInt(5));
                    account.setAddress(rs.getString(7));
                    account.setFirstName(rs.getString(8));
                    account.setLastName(rs.getString(9));
                    account.setEmail(rs.getString(10));
                    account.setPhone(rs.getString(11));
                    byte[] imageBytes = rs.getBytes(6);
                    if (imageBytes != null) {
                        account.setBase64Image(getBase64Image(imageBytes));
                    }
                    return account;
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    // Get account by id.
    public Account getAccount(int accountId) {
        return queryGetAccount("SELECT * FROM account WHERE account_id = ?", accountId);
    }

    // Verify login credentials.
    public Account checkLoginAccount(String username, String password) {
        return queryGetAccount(
                "SELECT * FROM account WHERE account_name = ? AND account_password = ?",
                username, password);
    }

    // Check if a username is already taken.
    public boolean checkUsernameExists(String username) {
        return queryGetAccount("SELECT * FROM account WHERE account_name = ?", username) != null;
    }

    // Create a new account.
    public void createAccount(String username, String password, InputStream image) {
        String sql = "INSERT INTO account (account_name, account_password, account_image, account_is_seller, account_is_admin) "
                + "VALUES (?, ?, ?, 0, 0)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setBinaryStream(3, image);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // Update profile information including a new profile image.
    public void editProfileInformation(int accountId, String firstName, String lastName,
                                       String address, String email, String phone,
                                       InputStream image) {
        String sql = "UPDATE account SET "
                + "account_first_name = ?, "
                + "account_last_name = ?, "
                + "account_address = ?, "
                + "account_email = ?, "
                + "account_phone = ?, "
                + "account_image = ? "
                + "WHERE account_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, address);
            ps.setString(4, email);
            ps.setString(5, phone);
            ps.setBinaryStream(6, image);
            ps.setInt(7, accountId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Update profile catch: " + e.getMessage());
        }
    }

    // Update profile information without changing the profile image.
    public void updateProfileInformation(int accountId, String firstName, String lastName,
                                         String address, String email, String phone) {
        String sql = "UPDATE account SET "
                + "account_first_name = ?, "
                + "account_last_name = ?, "
                + "account_address = ?, "
                + "account_email = ?, "
                + "account_phone = ? "
                + "WHERE account_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, address);
            ps.setString(4, email);
            ps.setString(5, phone);
            ps.setInt(6, accountId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Update profile catch: " + e.getMessage());
        }
    }
}
