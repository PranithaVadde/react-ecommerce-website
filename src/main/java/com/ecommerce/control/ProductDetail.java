package com.ecommerce.control;

import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProductDetail {

    @Autowired
    private ProductDao productDao;

    @GetMapping("/product-detail")
    public String productDetail(@RequestParam int id,
                                @RequestParam(name = "invalid-quantity", required = false) String invalidQuantity,
                                Model model) {
        boolean alert = (invalidQuantity != null);
        Product product = productDao.getProduct(id);

        String disabled = "";
        if (product.getAmount() <= 0) {
            disabled = "disabled";
        }

        model.addAttribute("alert", alert);
        model.addAttribute("disabled", disabled);
        model.addAttribute("shop_active", "active");
        model.addAttribute("product", product);
        model.addAttribute("product_list", productDao.getAllProducts());
        return "product-detail";
    }
}
