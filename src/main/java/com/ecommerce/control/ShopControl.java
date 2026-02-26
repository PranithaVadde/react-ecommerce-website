package com.ecommerce.control;

import com.ecommerce.dao.CategoryDao;
import com.ecommerce.dao.ProductDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ShopControl {

    @Autowired
    private ProductDao productDao;

    @Autowired
    private CategoryDao categoryDao;

    @GetMapping("/shop")
    public String shop(@RequestParam(defaultValue = "1") int index, Model model) {
        model.addAttribute("product_list", productDao.get12ProductsOfPage(index));
        model.addAttribute("category_list", categoryDao.getAllCategories());

        int totalProduct = productDao.getTotalNumberOfProducts();
        int totalPages = totalProduct / 12;
        if (totalProduct % 12 != 0) {
            totalPages++;
        }

        model.addAttribute("total_pages", totalPages);
        model.addAttribute("shop_active", "active");
        model.addAttribute("page_active", String.valueOf(index));
        return "shop";
    }
}
