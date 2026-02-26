package com.ecommerce.control.api;

import com.ecommerce.dao.AccountDao;
import com.ecommerce.dao.OrderDao;
import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.*;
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

@WebMvcTest(OrderController.class)
@DisplayName("OrderController Tests")
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderDao orderDao;

    @MockBean
    private AccountDao accountDao;

    @MockBean
    private ProductDao productDao;

    private Account mockAccount;
    private Product mockProduct;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        mockAccount = new Account(1, "truonghoangthuan", "12345", 1, 1,
                "Can Tho", "Hoang Thuan", "Truong", "thuan@gmail.com", "0123456789", null);
        mockProduct = new Product();
        mockProduct.setId(15);
        mockProduct.setName("Parra x Air Max 1");
        mockProduct.setPrice(499.99);
        mockProduct.setAmount(20);

        session = new MockHttpSession();
        session.setAttribute("account", mockAccount);
    }

    // ── GET /api/orders ───────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/orders - returns order history list")
    void getOrderHistory_returnsOrders() throws Exception {
        Order order = new Order();
        order.setId(5);
        order.setTotal(499.99);
        when(orderDao.getOrderHistory(1)).thenReturn(List.of(order));

        mockMvc.perform(get("/api/orders").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(5));
    }

    @Test
    @DisplayName("GET /api/orders - returns empty list when no orders")
    void getOrderHistory_noOrders_returnsEmptyList() throws Exception {
        when(orderDao.getOrderHistory(1)).thenReturn(List.of());

        mockMvc.perform(get("/api/orders").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    // ── GET /api/orders/{id} ──────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/orders/5 - returns order line items")
    void getOrderDetail_returnsLineItems() throws Exception {
        CartProduct cp = new CartProduct(mockProduct, 1, 499.99);
        when(orderDao.getOrderDetailHistory(5)).thenReturn(List.of(cp));

        mockMvc.perform(get("/api/orders/5").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].quantity").value(1))
                .andExpect(jsonPath("$[0].price").value(499.99));
    }

    // ── POST /api/orders (checkout) ───────────────────────────────────────────

    @Test
    @DisplayName("POST /api/orders - places order successfully and clears cart")
    void checkout_validCart_placesOrder() throws Exception {
        Order order = new Order();
        order.getCartProducts().add(new CartProduct(mockProduct, 1, 499.99));
        session.setAttribute("order", order);
        session.setAttribute("total_price", 499.99);

        mockMvc.perform(post("/api/orders")
                        .param("first-name", "Hoang Thuan")
                        .param("last-name", "Truong")
                        .param("address", "Can Tho")
                        .param("email", "thuan@gmail.com")
                        .param("phone", "0123456789")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Order placed successfully"));

        verify(orderDao).createOrder(eq(1), eq(499.99), any());
        verify(accountDao).updateProfileInformation(eq(1), eq("Hoang Thuan"), eq("Truong"),
                eq("Can Tho"), eq("thuan@gmail.com"), eq("0123456789"));
    }

    @Test
    @DisplayName("POST /api/orders - empty cart returns 400")
    void checkout_emptyCart_returns400() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .param("first-name", "Hoang Thuan")
                        .param("last-name", "Truong")
                        .param("address", "Can Tho")
                        .param("email", "thuan@gmail.com")
                        .param("phone", "0123456789")
                        .session(session))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Cart is empty"));

        verify(orderDao, never()).createOrder(anyInt(), anyDouble(), any());
    }

    // ── GET /api/orders/seller ────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/orders/seller - returns seller order items")
    void getSellerOrders_returnsItems() throws Exception {
        CartProduct cp = new CartProduct(mockProduct, 2, 499.99);
        when(productDao.getSellerProducts(1)).thenReturn(List.of(mockProduct));
        when(orderDao.getSellerOrderDetail(15)).thenReturn(List.of(cp));

        mockMvc.perform(get("/api/orders/seller").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].quantity").value(2));
    }

    @Test
    @DisplayName("GET /api/orders/seller - no products returns empty list")
    void getSellerOrders_noProducts_returnsEmptyList() throws Exception {
        when(productDao.getSellerProducts(1)).thenReturn(List.of());

        mockMvc.perform(get("/api/orders/seller").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
