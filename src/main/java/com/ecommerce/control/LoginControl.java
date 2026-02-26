package com.ecommerce.control;

import com.ecommerce.dao.AccountDao;
import com.ecommerce.entity.Account;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginControl {

    @Autowired
    private AccountDao accountDao;

    // Try to find an Account using username/password cookies (remember-me).
    private Account getAccountFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        String username = null;
        String password = null;
        for (Cookie cookie : cookies) {
            if ("username".equals(cookie.getName())) {
                username = cookie.getValue();
            }
            if ("password".equals(cookie.getName())) {
                password = cookie.getValue();
            }
        }
        if (username == null || password == null) {
            return null;
        }
        return accountDao.checkLoginAccount(username, password);
    }

    // Set session and optionally remember-me cookies, then redirect to home.
    private void doLogin(Account account, boolean rememberMe,
                         HttpServletResponse response, HttpSession session) {
        session.setAttribute("account", account);
        if (rememberMe) {
            Cookie usernameCookie = new Cookie("username", account.getUsername());
            usernameCookie.setMaxAge(600);
            response.addCookie(usernameCookie);

            Cookie passwordCookie = new Cookie("password", account.getPassword());
            passwordCookie.setMaxAge(600);
            response.addCookie(passwordCookie);
        }
    }

    // GET /login — auto-login from cookie if present, otherwise show login form.
    @GetMapping("/login")
    public String loginGet(HttpServletRequest request, HttpServletResponse response,
                           HttpSession session) {
        Account account = getAccountFromCookie(request);
        if (account != null) {
            doLogin(account, false, response, session);
            return "redirect:/";
        }
        return "login";
    }

    // POST /login — validate submitted credentials.
    @PostMapping("/login")
    public String loginPost(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(name = "remember-me-checkbox", required = false) String rememberMe,
            HttpServletResponse response,
            HttpSession session,
            Model model) {

        Account account = accountDao.checkLoginAccount(username, password);
        if (account == null) {
            String alert = "<div class=\"alert alert-danger wrap-input100\">"
                    + "<p style=\"font-family:Ubuntu-Bold;font-size:18px;margin:0.25em 0;text-align:center\">"
                    + "Wrong username or password!"
                    + "</p></div>";
            model.addAttribute("alert", alert);
            return "login";
        }
        doLogin(account, rememberMe != null, response, session);
        return "redirect:/";
    }
}
