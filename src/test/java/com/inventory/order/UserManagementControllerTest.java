package com.inventory.order;

import com.inventory.order.controller.UserManagementController;
import com.inventory.order.dto.RegisterRequest;
import com.inventory.order.model.UserProfile;
import com.inventory.order.repository.UserProfileRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Optional;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserManagementController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserManagementControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JdbcUserDetailsManager userDetailsManager;
    @MockBean
    private PasswordEncoder passwordEncoder;
    @MockBean
    private UserProfileRepository userProfileRepository;
    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    @DisplayName("Register new user - success")
    void registerNewUser_success() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("testuser");
        req.setPassword("password");
        req.setEmail("test@example.com");
        req.setFirstName("Test");
        req.setLastName("User");
        req.setAddress("123 Main St");

        Mockito.when(userDetailsManager.userExists("testuser")).thenReturn(false);
        Mockito.when(passwordEncoder.encode(Mockito.anyString())).thenReturn("encoded");

        mockMvc.perform(MockMvcRequestBuilders.post("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{" +
                        "\"username\":\"testuser\"," +
                        "\"password\":\"password\"," +
                        "\"email\":\"test@example.com\"," +
                        "\"firstName\":\"Test\"," +
                        "\"lastName\":\"User\"," +
                        "\"address\":\"123 Main St\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User registered successfully"));
    }

    @Test
    @DisplayName("Register new user - user exists")
    void registerNewUser_userExists() throws Exception {
        Mockito.when(userDetailsManager.userExists("testuser")).thenReturn(true);
        mockMvc.perform(MockMvcRequestBuilders.post("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{" +
                        "\"username\":\"testuser\"," +
                        "\"password\":\"password\"," +
                        "\"email\":\"test@example.com\"," +
                        "\"firstName\":\"Test\"," +
                        "\"lastName\":\"User\"," +
                        "\"address\":\"123 Main St\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("User already exists"));
    }

    // Add more tests for /profile, /update, /change-password as needed
}
