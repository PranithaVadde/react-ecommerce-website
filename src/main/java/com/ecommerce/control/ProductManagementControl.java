package com.ecommerce.control;

import com.ecommerce.dao.CategoryDao;
import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.Account;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProductManagementControl {

    @Autowired
    private ProductDao productDao;

    @Autowired
    private CategoryDao categoryDao;

    @GetMapping("/product-management")
    public String productManagement(HttpSession session, Model model) {
        Account account = (Account) session.getAttribute("account");
        int sellerId = account.getId();

        model.addAttribute("product_list", productDao.getSellerProducts(sellerId));
        model.addAttribute("category_list", categoryDao.getAllCategories());
        model.addAttribute("product_management_active", "active");
        return "product-management";
    }
}
