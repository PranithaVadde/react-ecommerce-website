package com.ecommerce.control.api;

import com.ecommerce.dao.AccountDao;
import com.ecommerce.entity.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@DisplayName("AuthController Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountDao accountDao;

    private Account mockAccount;

    @BeforeEach
    void setUp() {
        mockAccount = new Account(1, "truonghoangthuan", "12345", 1, 1,
                "Can Tho", "Hoang Thuan", "Truong", "thuan@gmail.com", "0123456789", null);
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/auth/login - success returns account JSON")
    void login_validCredentials_returns200() throws Exception {
        when(accountDao.checkLoginAccount("truonghoangthuan", "12345")).thenReturn(mockAccount);

        mockMvc.perform(post("/api/auth/login")
                        .param("username", "truonghoangthuan")
                        .param("password", "12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("truonghoangthuan"))
                .andExpect(jsonPath("$.isSeller").value(1))
                .andExpect(jsonPath("$.isAdmin").value(1))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/auth/login - wrong password returns 401")
    void login_wrongPassword_returns401() throws Exception {
        when(accountDao.checkLoginAccount("truonghoangthuan", "wrongpass")).thenReturn(null);

        mockMvc.perform(post("/api/auth/login")
                        .param("username", "truonghoangthuan")
                        .param("password", "wrongpass"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Wrong username or password"));
    }

    @Test
    @DisplayName("POST /api/auth/login - unknown username returns 401")
    void login_unknownUser_returns401() throws Exception {
        when(accountDao.checkLoginAccount("nobody", "12345")).thenReturn(null);

        mockMvc.perform(post("/api/auth/login")
                        .param("username", "nobody")
                        .param("password", "12345"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/auth/login - password not exposed in response")
    void login_passwordNotExposedInResponse() throws Exception {
        when(accountDao.checkLoginAccount("truonghoangthuan", "12345")).thenReturn(mockAccount);

        mockMvc.perform(post("/api/auth/login")
                        .param("username", "truonghoangthuan")
                        .param("password", "12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/auth/logout - invalidates session and returns 200")
    void logout_returns200() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("account", mockAccount);

        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out"));
    }

    // ── Register ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/auth/register - success returns 200")
    void register_validData_returns200() throws Exception {
        when(accountDao.checkUsernameExists("newuser")).thenReturn(false);

        mockMvc.perform(post("/api/auth/register")
                        .param("username", "newuser")
                        .param("password", "pass123")
                        .param("repeat-password", "pass123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Account created"));

        verify(accountDao).createAccount(eq("newuser"), eq("pass123"), isNull());
    }

    @Test
    @DisplayName("POST /api/auth/register - mismatched passwords returns 400")
    void register_passwordMismatch_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .param("username", "newuser")
                        .param("password", "pass123")
                        .param("repeat-password", "different"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Passwords do not match"));
    }

    @Test
    @DisplayName("POST /api/auth/register - duplicate username returns 400")
    void register_duplicateUsername_returns400() throws Exception {
        when(accountDao.checkUsernameExists("truonghoangthuan")).thenReturn(true);

        mockMvc.perform(post("/api/auth/register")
                        .param("username", "truonghoangthuan")
                        .param("password", "pass123")
                        .param("repeat-password", "pass123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Username already taken"));
    }

    // ── /me ───────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/auth/me - logged in returns account")
    void me_withSession_returnsAccount() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("account", mockAccount);

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("truonghoangthuan"));
    }

    @Test
    @DisplayName("GET /api/auth/me - no session returns 401")
    void me_noSession_returns401() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Not logged in"));
    }
}
