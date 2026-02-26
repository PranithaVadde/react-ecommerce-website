package com.ecommerce.control.api;

import com.ecommerce.dao.CategoryDao;
import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.Account;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@DisplayName("ProductController Tests")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductDao productDao;

    @MockBean
    private CategoryDao categoryDao;

    private Account mockAccount;
    private Product mockProduct;
    private Category mockCategory;

    @BeforeEach
    void setUp() {
        mockCategory = new Category(1, "Men", 8);
        mockAccount  = new Account(1, "truonghoangthuan", "12345", 1, 1,
                "Can Tho", "Hoang Thuan", "Truong", "thuan@gmail.com", "0123456789", null);
        mockProduct  = new Product(15, "Parra x Air Max 1", null, 499.99,
                "A great shoe", mockCategory, mockAccount, false, 20);
    }

    // ── GET /api/products ─────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/products - returns paginated products and categories")
    void getProducts_defaultPage_returns200() throws Exception {
        when(productDao.get12ProductsOfPage(1)).thenReturn(List.of(mockProduct));
        when(productDao.getTotalNumberOfProducts()).thenReturn(23);
        when(categoryDao.getAllCategories()).thenReturn(List.of(mockCategory));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products").isArray())
                .andExpect(jsonPath("$.products[0].name").value("Parra x Air Max 1"))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.categories").isArray());
    }

    @Test
    @DisplayName("GET /api/products?page=2 - returns correct page")
    void getProducts_page2_callsCorrectMethod() throws Exception {
        when(productDao.get12ProductsOfPage(2)).thenReturn(List.of(mockProduct));
        when(productDao.getTotalNumberOfProducts()).thenReturn(23);
        when(categoryDao.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/api/products").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(2));

        verify(productDao).get12ProductsOfPage(2);
    }

    @Test
    @DisplayName("GET /api/products?keyword=nike - returns search results")
    void getProducts_withKeyword_callsSearch() throws Exception {
        when(productDao.searchProduct("nike")).thenReturn(List.of(mockProduct));
        when(productDao.getTotalNumberOfProducts()).thenReturn(1);
        when(categoryDao.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/api/products").param("keyword", "nike"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products").isArray());

        verify(productDao).searchProduct("nike");
        verify(productDao, never()).get12ProductsOfPage(anyInt());
    }

    @Test
    @DisplayName("GET /api/products?categoryId=1 - filters by category")
    void getProducts_withCategoryId_callsCategoryFilter() throws Exception {
        when(productDao.getAllCategoryProducts(1)).thenReturn(List.of(mockProduct));
        when(productDao.getTotalNumberOfProducts()).thenReturn(1);
        when(categoryDao.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/api/products").param("categoryId", "1"))
                .andExpect(status().isOk());

        verify(productDao).getAllCategoryProducts(1);
    }

    // ── GET /api/products/{id} ────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/products/15 - returns product")
    void getProduct_existingId_returns200() throws Exception {
        when(productDao.getProduct(15)).thenReturn(mockProduct);

        mockMvc.perform(get("/api/products/15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Parra x Air Max 1"))
                .andExpect(jsonPath("$.price").value(499.99));
    }

    @Test
    @DisplayName("GET /api/products/999 - returns 404 for unknown product")
    void getProduct_unknownId_returns404() throws Exception {
        when(productDao.getProduct(999)).thenReturn(null);

        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound());
    }

    // ── GET /api/products/seller ──────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/products/seller - returns seller products")
    void getSellerProducts_loggedIn_returns200() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("account", mockAccount);

        when(productDao.getSellerProducts(1)).thenReturn(List.of(mockProduct));
        when(categoryDao.getAllCategories()).thenReturn(List.of(mockCategory));

        mockMvc.perform(get("/api/products/seller").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products").isArray())
                .andExpect(jsonPath("$.products[0].name").value("Parra x Air Max 1"));
    }

    // ── DELETE /api/products/seller/{id} ─────────────────────────────────────

    @Test
    @DisplayName("DELETE /api/products/seller/15 - soft deletes product")
    void deleteProduct_existingId_returns200() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("account", mockAccount);

        when(productDao.getProduct(15)).thenReturn(mockProduct);

        mockMvc.perform(delete("/api/products/seller/15").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Product removed"));

        verify(productDao).removeProduct(mockProduct);
    }

    @Test
    @DisplayName("DELETE /api/products/seller/999 - returns 404 for unknown product")
    void deleteProduct_unknownId_returns404() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("account", mockAccount);

        when(productDao.getProduct(999)).thenReturn(null);

        mockMvc.perform(delete("/api/products/seller/999").session(session))
                .andExpect(status().isNotFound());
    }
}
