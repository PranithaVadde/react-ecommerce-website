package com.ecommerce.control.api;

import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.Account;
import com.ecommerce.entity.CartProduct;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
@DisplayName("CartController Tests")
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductDao productDao;

    private Account mockAccount;
    private Product mockProduct;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        mockAccount = new Account(1, "truonghoangthuan", "12345", 1, 1,
                "Can Tho", "Hoang", "Truong", "thuan@gmail.com", "0123456789", null);
        mockProduct = new Product();
        mockProduct.setId(7);
        mockProduct.setName("Constancia");
        mockProduct.setPrice(19.0);
        mockProduct.setAmount(20);

        session = new MockHttpSession();
        session.setAttribute("account", mockAccount);
    }

    // ── GET /api/cart ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/cart - empty session returns empty cart")
    void getCart_noOrder_returnsEmptyCart() throws Exception {
        mockMvc.perform(get("/api/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartProducts").isArray())
                .andExpect(jsonPath("$.cartProducts").isEmpty())
                .andExpect(jsonPath("$.totalPrice").value(0.0));
    }

    @Test
    @DisplayName("GET /api/cart - with items returns cart contents and total")
    void getCart_withOrder_returnsCartContents() throws Exception {
        Order order = new Order();
        order.getCartProducts().add(new CartProduct(mockProduct, 2, 19.0));
        session.setAttribute("order", order);
        session.setAttribute("total_price", 38.0);

        mockMvc.perform(get("/api/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartProducts").isArray())
                .andExpect(jsonPath("$.cartProducts[0].quantity").value(2))
                .andExpect(jsonPath("$.totalPrice").value(38.0));
    }

    // ── POST /api/cart ────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/cart - adds new product to empty cart")
    void addToCart_newProduct_addsSuccessfully() throws Exception {
        when(productDao.getProduct(7)).thenReturn(mockProduct);

        mockMvc.perform(post("/api/cart")
                        .param("product-id", "7")
                        .param("quantity", "1")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartProducts").isArray())
                .andExpect(jsonPath("$.cartProducts[0].quantity").value(1))
                .andExpect(jsonPath("$.totalPrice").value(19.0));
    }

    @Test
    @DisplayName("POST /api/cart - increments quantity if product already in cart")
    void addToCart_existingProduct_incrementsQuantity() throws Exception {
        when(productDao.getProduct(7)).thenReturn(mockProduct);

        Order order = new Order();
        order.getCartProducts().add(new CartProduct(mockProduct, 1, 19.0));
        session.setAttribute("order", order);
        session.setAttribute("total_price", 19.0);

        mockMvc.perform(post("/api/cart")
                        .param("product-id", "7")
                        .param("quantity", "1")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartProducts[0].quantity").value(2))
                .andExpect(jsonPath("$.totalPrice").value(38.0));
    }

    @Test
    @DisplayName("POST /api/cart - returns 404 for unknown product")
    void addToCart_unknownProduct_returns404() throws Exception {
        when(productDao.getProduct(999)).thenReturn(null);

        mockMvc.perform(post("/api/cart")
                        .param("product-id", "999")
                        .param("quantity", "1")
                        .session(session))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/cart - returns 400 when quantity exceeds stock")
    void addToCart_exceedsStock_returns400() throws Exception {
        mockProduct.setAmount(1);
        when(productDao.getProduct(7)).thenReturn(mockProduct);

        mockMvc.perform(post("/api/cart")
                        .param("product-id", "7")
                        .param("quantity", "5")
                        .session(session))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Not enough stock"));
    }

    // ── DELETE /api/cart/{productId} ──────────────────────────────────────────

    @Test
    @DisplayName("DELETE /api/cart/7 - removes product from cart")
    void removeFromCart_existingProduct_removesIt() throws Exception {
        Order order = new Order();
        order.getCartProducts().add(new CartProduct(mockProduct, 2, 19.0));
        session.setAttribute("order", order);
        session.setAttribute("total_price", 38.0);

        mockMvc.perform(delete("/api/cart/7").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartProducts").isEmpty())
                .andExpect(jsonPath("$.totalPrice").value(0.0));
    }

    @Test
    @DisplayName("DELETE /api/cart/7 - empty cart returns empty cart")
    void removeFromCart_emptyCart_returnsEmptyCart() throws Exception {
        mockMvc.perform(delete("/api/cart/7").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartProducts").isEmpty())
                .andExpect(jsonPath("$.totalPrice").value(0.0));
    }
}
