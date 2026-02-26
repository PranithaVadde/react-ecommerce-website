package com.ecommerce.control;

import com.ecommerce.dao.OrderDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class orderDetailControl {

    @Autowired
    private OrderDao orderDao;

    @GetMapping("/order-detail")
    public String orderDetail(@RequestParam("order-id") int orderId, Model model) {
        model.addAttribute("order_detail_list", orderDao.getOrderDetailHistory(orderId));
        return "order-detail";
    }
}
