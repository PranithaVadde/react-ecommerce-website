package com.ecommerce.control;

import com.ecommerce.dao.AccountDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Controller
public class RegisterControl {

    @Autowired
    private AccountDao accountDao;

    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam("repeat-password") String repeatPassword,
            @RequestParam("profile-image") MultipartFile profileImage,
            Model model) throws IOException {

        if (!password.equals(repeatPassword)) {
            String alert = "<div class=\"alert alert-danger wrap-input100\">"
                    + "<p style=\"font-family:Ubuntu-Bold;font-size:18px;margin:0.25em 0;text-align:center\">"
                    + "Incorrect password!"
                    + "</p></div>";
            model.addAttribute("alert", alert);
            return "register";
        }

        if (accountDao.checkUsernameExists(username)) {
            String alert = "<div class=\"alert alert-danger wrap-input100\">"
                    + "<p style=\"font-family:Ubuntu-Bold;font-size:18px;margin:0.25em 0;text-align:center\">"
                    + "Username already exist!"
                    + "</p></div>";
            model.addAttribute("alert", alert);
            return "register";
        }

        try (InputStream inputStream = profileImage.getInputStream()) {
            accountDao.createAccount(username, password, inputStream);
        }

        String alert = "<div class=\"alert alert-success wrap-input100\">"
                + "<p style=\"font-family:Ubuntu-Bold;font-size:18px;margin:0.25em 0;text-align:center\">"
                + "Create account successfully!"
                + "</p></div>";
        model.addAttribute("alert", alert);
        return "login";
    }
}
