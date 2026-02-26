package com.ecommerce.control;

import com.ecommerce.dao.AccountDao;
import com.ecommerce.entity.Account;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Controller
public class ProfileControl {

    @Autowired
    private AccountDao accountDao;

    @GetMapping("/profile-page")
    public String profileGet() {
        return "profile-page";
    }

    @PostMapping("/profile-page")
    public String profilePost(
            @RequestParam("first-name") String firstName,
            @RequestParam("last-name") String lastName,
            @RequestParam String address,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam("profile-image") MultipartFile profileImage,
            HttpSession session) throws IOException {

        Account account = (Account) session.getAttribute("account");
        int accountId = account.getId();

        try (InputStream inputStream = profileImage.getInputStream()) {
            accountDao.editProfileInformation(accountId, firstName, lastName, address, email, phone, inputStream);
        }
        return "redirect:/login";
    }
}
