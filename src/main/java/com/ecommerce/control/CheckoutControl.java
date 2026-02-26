package com.ecommerce.control;

import com.ecommerce.dao.AccountDao;
import com.ecommerce.dao.OrderDao;
import com.ecommerce.entity.Account;
import com.ecommerce.entity.Order;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CheckoutControl {

    @Autowired
    private OrderDao orderDao;

    @Autowired
    private AccountDao accountDao;

    @PostMapping("/checkout")
    public String checkout(
            @RequestParam("first-name") String firstName,
            @RequestParam("last-name") String lastName,
            @RequestParam String address,
            @RequestParam String email,
            @RequestParam String phone,
            HttpSession session) {

        double totalPrice = (double) session.getAttribute("total_price");
        Order order = (Order) session.getAttribute("order");
        Account account = (Account) session.getAttribute("account");

        accountDao.updateProfileInformation(account.getId(), firstName, lastName, address, email, phone);
        orderDao.createOrder(account.getId(), totalPrice, order.getCartProducts());

        session.removeAttribute("order");
        session.removeAttribute("total_price");

        return "thankyou";
    }
}
