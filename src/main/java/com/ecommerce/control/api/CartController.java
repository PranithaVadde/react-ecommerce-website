package com.ecommerce.control.api;

import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.CartProduct;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private ProductDao productDao;

    // GET /api/cart  (intercepted — requires login)
    @GetMapping
    public ResponseEntity<?> getCart(HttpSession session) {
        Order order = (Order) session.getAttribute("order");
        double totalPrice = session.getAttribute("total_price") != null
                ? (double) session.getAttribute("total_price") : 0.0;

        if (order == null) {
            return ResponseEntity.ok(Map.of("cartProducts", new ArrayList<>(), "totalPrice", 0.0));
        }
        return ResponseEntity.ok(Map.of("cartProducts", order.getCartProducts(), "totalPrice", totalPrice));
    }

    // POST /api/cart  (intercepted — requires login)
    @PostMapping
    public ResponseEntity<?> addToCart(
            @RequestParam("product-id") int productId,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session) {

        Product product = productDao.getProduct(productId);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        if (quantity > product.getAmount()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Not enough stock"));
        }

        Order order = (Order) session.getAttribute("order");
        if (order == null) {
            order = new Order();
        }

        boolean found = false;
        for (CartProduct cp : order.getCartProducts()) {
            if (cp.getProduct().getId() == productId) {
                cp.setQuantity(cp.getQuantity() + quantity);
                found = true;
                break;
            }
        }
        if (!found) {
            order.getCartProducts().add(new CartProduct(product, quantity, product.getPrice()));
        }

        double totalPrice = order.getCartProducts().stream()
                .mapToDouble(cp -> cp.getPrice() * cp.getQuantity()).sum();

        session.setAttribute("order", order);
        session.setAttribute("total_price", totalPrice);

        return ResponseEntity.ok(Map.of("cartProducts", order.getCartProducts(), "totalPrice", totalPrice));
    }

    // DELETE /api/cart/{productId}  (intercepted — requires login)
    @DeleteMapping("/{productId}")
    public ResponseEntity<?> removeFromCart(@PathVariable int productId, HttpSession session) {
        Order order = (Order) session.getAttribute("order");
        if (order == null) {
            return ResponseEntity.ok(Map.of("cartProducts", new ArrayList<>(), "totalPrice", 0.0));
        }

        order.getCartProducts().removeIf(cp -> cp.getProduct().getId() == productId);

        double totalPrice = order.getCartProducts().stream()
                .mapToDouble(cp -> cp.getPrice() * cp.getQuantity()).sum();

        session.setAttribute("order", order);
        session.setAttribute("total_price", totalPrice);

        return ResponseEntity.ok(Map.of("cartProducts", order.getCartProducts(), "totalPrice", totalPrice));
    }
}
