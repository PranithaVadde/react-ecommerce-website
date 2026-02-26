package com.ecommerce.control;

import com.ecommerce.dao.OrderDao;
import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.Account;
import com.ecommerce.entity.CartProduct;
import com.ecommerce.entity.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class OrderManagementControl {

    @Autowired
    private ProductDao productDao;

    @Autowired
    private OrderDao orderDao;

    @GetMapping("/order-management")
    public String orderManagement(HttpSession session, Model model) {
        Account account = (Account) session.getAttribute("account");
        int accountId = account.getId();

        List<Product> productList = productDao.getSellerProducts(accountId);
        List<CartProduct> cartProductList = new ArrayList<>();
        for (Product product : productList) {
            cartProductList.addAll(orderDao.getSellerOrderDetail(product.getId()));
        }

        model.addAttribute("order_detail_list", cartProductList);
        model.addAttribute("order_management_active", "active");
        return "order-management";
    }
}
