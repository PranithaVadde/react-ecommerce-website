package com.ecommerce.control;

import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.Account;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Controller
public class AddProductControl {

    @Autowired
    private ProductDao productDao;

    @PostMapping("/add-product")
    public String addProduct(
            @RequestParam("product-name") String productName,
            @RequestParam("product-price") double productPrice,
            @RequestParam("product-description") String productDescription,
            @RequestParam("product-category") int productCategory,
            @RequestParam("product-amount") int productAmount,
            @RequestParam("product-image") MultipartFile productImage,
            HttpSession session) throws IOException {

        Account account = (Account) session.getAttribute("account");
        int sellerId = account.getId();

        try (InputStream inputStream = productImage.getInputStream()) {
            productDao.addProduct(productName, inputStream, productPrice, productDescription,
                    productCategory, sellerId, productAmount);
        }
        return "redirect:/product-management";
    }
}
