package com.ecommerce.control;

import com.ecommerce.dao.CategoryDao;
import com.ecommerce.dao.ProductDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeControl {

    @Autowired
    private ProductDao productDao;

    @Autowired
    private CategoryDao categoryDao;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("product_list", productDao.getAllProducts());
        model.addAttribute("category_list", categoryDao.getAllCategories());
        model.addAttribute("home_active", "active");
        return "index";
    }
}
