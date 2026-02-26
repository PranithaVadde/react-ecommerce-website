package com.ecommerce.control;

import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RemoveProductControl {

    @Autowired
    private ProductDao productDao;

    @GetMapping("/remove-product")
    public String removeProduct(@RequestParam("product-id") int productId) {
        Product product = productDao.getProduct(productId);
        productDao.removeProduct(product);
        return "redirect:/product-management";
    }
}
