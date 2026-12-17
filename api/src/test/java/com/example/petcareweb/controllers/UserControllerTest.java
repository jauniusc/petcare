package com.example.petcareweb.controllers;

import com.example.petcareweb.model.Client;
import com.example.petcareweb.model.Company;
import com.example.petcareweb.model.Review;
import com.example.petcareweb.repos.ClientRepo;
import com.example.petcareweb.repos.ReviewRepo;
import com.example.petcareweb.repos.UserRepo;
import com.example.petcareweb.utils.SecurityConfig;
import com.example.petcareweb.utils.TokenStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserRepo userRepo;
    @MockitoBean
    private ReviewRepo reviewRepo;
    @MockitoBean
    private ClientRepo clientRepo;
    @MockitoBean
    private TokenStore tokenStore;

    private Client client(String password) {
        Client client = new Client();
        client.setId(7);
        client.setUsername("ona");
        client.setPassword(passwordEncoder.encode(password));
        client.setName("Ona");
        client.setSurname("Onaitė");
        return client;
    }

    private String login(String username, String password) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
    }

    @Test
    void clientWithCorrectPasswordGetsTokenAndNoPasswordHash() throws Exception {
        when(userRepo.findByUsername("ona")).thenReturn(client("demo123"));
        when(tokenStore.createToken(any())).thenReturn("test-token");

        mockMvc.perform(post("/api/validateUser").contentType(MediaType.APPLICATION_JSON).content(login("ona", "demo123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("test-token"))
                .andExpect(jsonPath("$.role").value("Client"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.username").doesNotExist());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        when(userRepo.findByUsername("ona")).thenReturn(client("demo123"));

        mockMvc.perform(post("/api/validateUser").contentType(MediaType.APPLICATION_JSON).content(login("ona", "wrong")))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    void blockedUserIsRejected() throws Exception {
        Client blocked = client("demo123");
        blocked.setBlocked(true);
        when(userRepo.findByUsername("ona")).thenReturn(blocked);

        mockMvc.perform(post("/api/validateUser").contentType(MediaType.APPLICATION_JSON).content(login("ona", "demo123")))
                .andExpect(content().string(""));
    }

    @Test
    void companyCannotLogInThroughMobileApi() throws Exception {
        Company company = new Company();
        company.setUsername("laimingos");
        company.setPassword(passwordEncoder.encode("demo123"));
        when(userRepo.findByUsername("laimingos")).thenReturn(company);

        mockMvc.perform(post("/api/validateUser").contentType(MediaType.APPLICATION_JSON).content(login("laimingos", "demo123")))
                .andExpect(content().string(""));
    }

    @Test
    void ratingIsAverageOfActiveReviewsRoundedToOneDecimal() throws Exception {
        when(reviewRepo.findByTargetUser_IdAndActiveTrue(6)).thenReturn(List.of(review(5), review(4), review(4)));

        mockMvc.perform(get("/api/users/6/rating"))
                .andExpect(status().isOk())
                .andExpect(content().string("4.3"));
    }

    @Test
    void ratingIsZeroWithoutReviews() throws Exception {
        when(reviewRepo.findByTargetUser_IdAndActiveTrue(6)).thenReturn(List.of());

        mockMvc.perform(get("/api/users/6/rating"))
                .andExpect(content().string("0.0"));
    }

    private Review review(int rating) {
        Review review = new Review();
        review.setRating(rating);
        return review;
    }
}
