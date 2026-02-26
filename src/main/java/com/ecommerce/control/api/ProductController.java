package com.ecommerce.control.api;

import com.ecommerce.dao.CategoryDao;
import com.ecommerce.dao.ProductDao;
import com.ecommerce.entity.Account;
import com.ecommerce.entity.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductDao productDao;

    @Autowired
    private CategoryDao categoryDao;

    // GET /api/products?page=1&keyword=...&categoryId=...
    @GetMapping
    public ResponseEntity<?> getProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer categoryId) {

        List<Product> products;
        if (keyword != null && !keyword.isBlank()) {
            products = productDao.searchProduct(keyword);
        } else if (categoryId != null) {
            products = productDao.getAllCategoryProducts(categoryId);
        } else {
            products = productDao.get12ProductsOfPage(page);
        }

        int totalProducts = productDao.getTotalNumberOfProducts();
        int totalPages = (int) Math.ceil((double) totalProducts / 12);

        return ResponseEntity.ok(Map.of(
                "products", products,
                "totalPages", totalPages,
                "page", page,
                "categories", categoryDao.getAllCategories()
        ));
    }

    // GET /api/products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getProduct(@PathVariable int id) {
        Product product = productDao.getProduct(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(product);
    }

    // GET /api/products/seller  (intercepted — requires login)
    @GetMapping("/seller")
    public ResponseEntity<?> getSellerProducts(HttpSession session) {
        Account account = (Account) session.getAttribute("account");
        return ResponseEntity.ok(Map.of(
                "products", productDao.getSellerProducts(account.getId()),
                "categories", categoryDao.getAllCategories()
        ));
    }

    // POST /api/products  (intercepted — requires login)
    @PostMapping("/seller")
    public ResponseEntity<?> addProduct(
            @RequestParam("product-name") String productName,
            @RequestParam("product-price") double productPrice,
            @RequestParam("product-description") String productDescription,
            @RequestParam("product-category") int productCategory,
            @RequestParam("product-amount") int productAmount,
            @RequestParam("product-image") MultipartFile productImage,
            HttpSession session) throws IOException {

        Account account = (Account) session.getAttribute("account");
        try (InputStream is = productImage.getInputStream()) {
            productDao.addProduct(productName, is, productPrice, productDescription,
                    productCategory, account.getId(), productAmount);
        }
        return ResponseEntity.ok(Map.of("message", "Product added"));
    }

    // PUT /api/products/{id}  (intercepted — requires login)
    @PutMapping("/seller/{id}")
    public ResponseEntity<?> editProduct(
            @PathVariable int id,
            @RequestParam("product-name") String productName,
            @RequestParam("product-price") double productPrice,
            @RequestParam("product-description") String productDescription,
            @RequestParam("product-category") int productCategory,
            @RequestParam("product-amount") int productAmount,
            @RequestParam(value = "product-image", required = false) MultipartFile productImage) throws IOException {

        InputStream is = (productImage != null && !productImage.isEmpty())
                ? productImage.getInputStream() : null;
        productDao.editProduct(id, productName, is, productPrice, productDescription,
                productCategory, productAmount);
        return ResponseEntity.ok(Map.of("message", "Product updated"));
    }

    // DELETE /api/products/{id}  (intercepted — requires login)
    @DeleteMapping("/seller/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable int id) {
        Product product = productDao.getProduct(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        productDao.removeProduct(product);
        return ResponseEntity.ok(Map.of("message", "Product removed"));
    }
}
