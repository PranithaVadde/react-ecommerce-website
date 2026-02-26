package com.ecommerce.control;

import com.ecommerce.dao.OrderDao;
import com.ecommerce.entity.Account;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class OrderHistoryControl {

    @Autowired
    private OrderDao orderDao;

    @GetMapping("/order-history")
    public String orderHistory(HttpSession session, Model model) {
        Account account = (Account) session.getAttribute("account");
        model.addAttribute("order_list", orderDao.getOrderHistory(account.getId()));
        model.addAttribute("order_history_active", "active");
        return "order-history";
    }
}
