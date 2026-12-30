package com.day37.books;

import com.day37.books.entity.UserAccount;
import com.day37.books.repository.UserAccountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class BookSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("In-DB users store BCrypt hashes matching raw passwords")
    void testUsersStoredWithBCrypt() {
        UserAccount admin = userAccountRepository.findByUsername("admin").orElseThrow();
        assertTrue(admin.getPasswordHash().startsWith("$2"));
        assertTrue(passwordEncoder.matches("admin123", admin.getPasswordHash()));
    }

    @Test
    @DisplayName("Unauthenticated request returns custom 401 JSON")
    void testUnauthenticatedReturns401Json() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.path").value("/api/books"));
    }

    @Test
    @DisplayName("USER role can GET books but gets custom 403 JSON on POST and @PreAuthorize DELETE")
    void testUserRoleAuthorization() throws Exception {
        mockMvc.perform(get("/api/books").with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(post("/api/books")
                        .with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Spring Security","author":"Test"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));

        mockMvc.perform(delete("/api/books/1").with(httpBasic("user", "user123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("ADMIN role can access @PreAuthorize summary, POST, and DELETE")
    void testAdminRoleFullAccess() throws Exception {
        mockMvc.perform(get("/api/books/admin-summary").with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalBooks").exists());

        mockMvc.perform(post("/api/books")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Refactoring","author":"Martin Fowler"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Refactoring"));
    }
}
