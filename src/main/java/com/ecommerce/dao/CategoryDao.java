package com.ecommerce.dao;

import com.ecommerce.entity.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CategoryDao {

    @Autowired
    private DataSource dataSource;

    // Count non-deleted products belonging to a category and set it on the object.
    private void queryCategoryProductAmount(Category category) {
        String sql = "SELECT COUNT(*) FROM product WHERE fk_category_id = ? AND product_is_deleted = false";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, category.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    category.setTotalCategoryProduct(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.out.println("Get category products amount catch: " + e.getMessage());
        }
    }

    // Get a single category by id (including its product count).
    public Category getCategory(int categoryId) {
        Category category = new Category();
        String sql = "SELECT * FROM category WHERE category_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    category.setId(rs.getInt(1));
                    category.setName(rs.getString(2));
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        queryCategoryProductAmount(category);
        return category;
    }

    // Get all categories (each with its product count).
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT * FROM category";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category category = new Category();
                category.setId(rs.getInt(1));
                category.setName(rs.getString(2));
                list.add(category);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        for (Category category : list) {
            queryCategoryProductAmount(category);
        }
        return list;
    }
}
