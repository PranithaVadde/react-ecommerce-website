package com.ecommerce.control;

import com.ecommerce.dao.CategoryDao;
import com.ecommerce.dao.ProductDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Controller
public class EditProductControl {

    @Autowired
    private ProductDao productDao;

    @Autowired
    private CategoryDao categoryDao;

    @GetMapping("/edit-product")
    public String editProductGet(@RequestParam("product-id") int productId, Model model) {
        model.addAttribute("product", productDao.getProduct(productId));
        model.addAttribute("category_list", categoryDao.getAllCategories());
        return "edit-product";
    }

    @PostMapping("/edit-product")
    public String editProductPost(
            @RequestParam("product-id") int productId,
            @RequestParam("product-name") String productName,
            @RequestParam("product-price") double productPrice,
            @RequestParam("product-description") String productDescription,
            @RequestParam("product-category") int productCategory,
            @RequestParam("product-amount") int productAmount,
            @RequestParam("product-image") MultipartFile productImage) throws IOException {

        try (InputStream inputStream = productImage.getInputStream()) {
            productDao.editProduct(productId, productName, inputStream, productPrice,
                    productDescription, productCategory, productAmount);
        }
        return "redirect:/product-management";
    }
}
