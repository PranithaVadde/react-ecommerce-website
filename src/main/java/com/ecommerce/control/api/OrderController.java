package com.ecommerce.control.api;

import com.ecommerce.dao.AccountDao;
import com.ecommerce.dao.OrderDao;
import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.Account;
import com.ecommerce.entity.Order;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderDao orderDao;

    @Autowired
    private AccountDao accountDao;

    @Autowired
    private ProductDao productDao;

    // GET /api/orders  (intercepted — requires login)
    @GetMapping
    public ResponseEntity<?> getOrderHistory(HttpSession session) {
        Account account = (Account) session.getAttribute("account");
        List<Order> orders = orderDao.getOrderHistory(account.getId());
        return ResponseEntity.ok(orders);
    }

    // GET /api/orders/{id}  (intercepted — requires login)
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderDetail(@PathVariable int id) {
        return ResponseEntity.ok(orderDao.getOrderDetailHistory(id));
    }

    // POST /api/orders  (intercepted — requires login)
    @PostMapping
    public ResponseEntity<?> checkout(
            @RequestParam("first-name") String firstName,
            @RequestParam("last-name") String lastName,
            @RequestParam String address,
            @RequestParam String email,
            @RequestParam String phone,
            HttpSession session) {

        Account account = (Account) session.getAttribute("account");
        Order order = (Order) session.getAttribute("order");
        double totalPrice = session.getAttribute("total_price") != null
                ? (double) session.getAttribute("total_price") : 0.0;

        if (order == null || order.getCartProducts().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cart is empty"));
        }

        accountDao.updateProfileInformation(account.getId(), firstName, lastName, address, email, phone);
        orderDao.createOrder(account.getId(), totalPrice, order.getCartProducts());

        session.removeAttribute("order");
        session.removeAttribute("total_price");

        return ResponseEntity.ok(Map.of("message", "Order placed successfully"));
    }

    // GET /api/orders/seller  (intercepted — requires login)
    @GetMapping("/seller")
    public ResponseEntity<?> getSellerOrders(HttpSession session) {
        Account account = (Account) session.getAttribute("account");
        var productList = productDao.getSellerProducts(account.getId());
        var cartProductList = new ArrayList<>();
        for (var product : productList) {
            cartProductList.addAll(orderDao.getSellerOrderDetail(product.getId()));
        }
        return ResponseEntity.ok(cartProductList);
    }
}
