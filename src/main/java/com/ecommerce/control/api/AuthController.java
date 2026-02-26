package com.ecommerce.control.api;

import com.ecommerce.dao.AccountDao;
import com.ecommerce.entity.Account;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AccountDao accountDao;

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(name = "rememberMe", required = false) boolean rememberMe,
            HttpServletRequest request,
            HttpServletResponse response) {

        Account account = accountDao.checkLoginAccount(username, password);
        if (account == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Wrong username or password"));
        }

        request.getSession().setAttribute("account", account);

        if (rememberMe) {
            Cookie usernameCookie = new Cookie("username", account.getUsername());
            usernameCookie.setMaxAge(600);
            response.addCookie(usernameCookie);
            Cookie passwordCookie = new Cookie("password", account.getPassword());
            passwordCookie.setMaxAge(600);
            response.addCookie(passwordCookie);
        }

        return ResponseEntity.ok(safeAccount(account));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        request.getSession().invalidate();
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("username".equals(cookie.getName()) || "password".equals(cookie.getName())) {
                    cookie.setMaxAge(0);
                    response.addCookie(cookie);
                }
            }
        }
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(name = "repeat-password") String repeatPassword,
            @RequestParam(name = "profile-image", required = false) MultipartFile profileImage) throws IOException {

        if (!password.equals(repeatPassword)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Passwords do not match"));
        }
        if (accountDao.checkUsernameExists(username)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username already taken"));
        }

        InputStream imageStream = (profileImage != null && !profileImage.isEmpty())
                ? profileImage.getInputStream() : null;
        accountDao.createAccount(username, password, imageStream);
        return ResponseEntity.ok(Map.of("message", "Account created"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Account account = (Account) session.getAttribute("account");
        if (account == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }
        return ResponseEntity.ok(safeAccount(account));
    }

    // Return account without password
    private Map<String, Object> safeAccount(Account a) {
        return Map.of(
                "id", a.getId(),
                "username", a.getUsername(),
                "firstName", a.getFirstName() != null ? a.getFirstName() : "",
                "lastName", a.getLastName() != null ? a.getLastName() : "",
                "email", a.getEmail() != null ? a.getEmail() : "",
                "phone", a.getPhone() != null ? a.getPhone() : "",
                "address", a.getAddress() != null ? a.getAddress() : "",
                "isSeller", a.getIsSeller(),
                "isAdmin", a.getIsAdmin(),
                "base64Image", a.getBase64Image() != null ? a.getBase64Image() : ""
        );
    }
}
