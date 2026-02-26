package com.ecommerce.control;

import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.CartProduct;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Controller
public class CartControl {

    @Autowired
    private ProductDao productDao;

    // Remove a product from the cart and update the session total.
    private void removeCartProduct(int productId, Order order, HttpSession session) {
        List<CartProduct> list = order.getCartProducts();
        double totalPrice = (double) session.getAttribute("total_price");
        for (Iterator<CartProduct> it = list.iterator(); it.hasNext(); ) {
            CartProduct cartProduct = it.next();
            if (cartProduct.getProduct().getId() == productId) {
                totalPrice -= cartProduct.getPrice() * cartProduct.getQuantity();
                it.remove();
            }
        }
        session.setAttribute("total_price", totalPrice);
    }

    @GetMapping("/cart")
    public String cart(
            @RequestParam(name = "remove-product-id", required = false) Integer removeProductId,
            @RequestParam(name = "product-id", required = false) Integer productId,
            @RequestParam(required = false, defaultValue = "1") int quantity,
            HttpSession session) {

        // --- Remove product from cart ---
        if (removeProductId != null) {
            Order order = (Order) session.getAttribute("order");
            if (order != null) {
                removeCartProduct(removeProductId, order, session);
            }
            return "redirect:/cart";
        }

        // --- Add product to cart ---
        if (productId != null) {
            Product product = productDao.getProduct(productId);
            if (product != null) {
                if (product.getAmount() - quantity < 0) {
                    return "redirect:/product-detail?id=" + productId + "&invalid-quantity=1";
                }

                double totalPrice = session.getAttribute("total_price") == null
                        ? 0
                        : (double) session.getAttribute("total_price");

                if (session.getAttribute("order") == null) {
                    Order order = new Order();
                    List<CartProduct> list = new ArrayList<>();
                    CartProduct cartProduct = new CartProduct(product, quantity, product.getPrice());
                    totalPrice += product.getPrice() * quantity;
                    list.add(cartProduct);
                    order.setCartProducts(list);
                    session.setAttribute("order", order);
                } else {
                    Order order = (Order) session.getAttribute("order");
                    List<CartProduct> list = order.getCartProducts();
                    boolean found = false;
                    for (CartProduct cp : list) {
                        if (cp.getProduct().getId() == product.getId()) {
                            cp.setQuantity(cp.getQuantity() + quantity);
                            totalPrice += product.getPrice() * quantity;
                            found = true;
                        }
                    }
                    if (!found) {
                        list.add(new CartProduct(product, quantity, product.getPrice()));
                        totalPrice += product.getPrice() * quantity;
                    }
                    session.setAttribute("order", order);
                }
                session.setAttribute("total_price", totalPrice);
            }
            return "redirect:/product-detail?id=" + productId;
        }

        // --- Show cart page ---
        return "cart";
    }
}
