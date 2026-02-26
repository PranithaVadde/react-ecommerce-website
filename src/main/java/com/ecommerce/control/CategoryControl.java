package com.ecommerce.control;

import com.ecommerce.dao.CategoryDao;
import com.ecommerce.dao.ProductDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CategoryControl {

    @Autowired
    private ProductDao productDao;

    @Autowired
    private CategoryDao categoryDao;

    @GetMapping("/category")
    public String category(@RequestParam int category_id, Model model) {
        model.addAttribute("product_list", productDao.getAllCategoryProducts(category_id));
        model.addAttribute("category_list", categoryDao.getAllCategories());
        return "shop";
    }
}
