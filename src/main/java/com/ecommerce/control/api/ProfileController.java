package com.ecommerce.control.api;

import com.ecommerce.dao.AccountDao;
import com.ecommerce.entity.Account;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @Autowired
    private AccountDao accountDao;

    // GET /api/profile  (intercepted — requires login)
    @GetMapping
    public ResponseEntity<?> getProfile(HttpSession session) {
        Account account = (Account) session.getAttribute("account");
        return ResponseEntity.ok(Map.of(
                "id", account.getId(),
                "username", account.getUsername(),
                "firstName", account.getFirstName() != null ? account.getFirstName() : "",
                "lastName", account.getLastName() != null ? account.getLastName() : "",
                "email", account.getEmail() != null ? account.getEmail() : "",
                "phone", account.getPhone() != null ? account.getPhone() : "",
                "address", account.getAddress() != null ? account.getAddress() : "",
                "isSeller", account.getIsSeller(),
                "isAdmin", account.getIsAdmin(),
                "base64Image", account.getBase64Image() != null ? account.getBase64Image() : ""
        ));
    }

    // PUT /api/profile  (intercepted — requires login)
    @PutMapping
    public ResponseEntity<?> updateProfile(
            @RequestParam("first-name") String firstName,
            @RequestParam("last-name") String lastName,
            @RequestParam String address,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam(value = "profile-image", required = false) MultipartFile profileImage,
            HttpSession session) throws IOException {

        Account account = (Account) session.getAttribute("account");

        if (profileImage != null && !profileImage.isEmpty()) {
            try (InputStream is = profileImage.getInputStream()) {
                accountDao.editProfileInformation(account.getId(), firstName, lastName,
                        address, email, phone, is);
            }
        } else {
            accountDao.updateProfileInformation(account.getId(), firstName, lastName,
                    address, email, phone);
        }

        // Refresh session with updated account
        Account updated = accountDao.getAccount(account.getId());
        session.setAttribute("account", updated);

        return ResponseEntity.ok(Map.of("message", "Profile updated"));
    }
}
