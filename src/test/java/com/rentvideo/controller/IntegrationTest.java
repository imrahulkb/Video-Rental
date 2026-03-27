package com.rentvideo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentvideo.dto.AuthRequest;
import com.rentvideo.dto.RegisterRequest;
import com.rentvideo.dto.VideoRequest;
import com.rentvideo.entity.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(scripts = {"/schema.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class IntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String customerToken;
    private String adminToken;

    private static int testCounter = 0;

    @BeforeEach
    void setUp() throws Exception {
        // Clean data before each test
        cleanDatabase();
        testCounter++;
        
        // Register and login as admin
        RegisterRequest adminRegister = new RegisterRequest(
                "integrationtest_admin_" + testCounter + "@example.com",
                "password123",
                "Admin",
                "Test",
                UserRole.ADMIN
        );

        MvcResult adminRegResult = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(adminRegister)))
                .andReturn();

        int adminStatus = adminRegResult.getResponse().getStatus();
        String adminResponseBody = adminRegResult.getResponse().getContentAsString();
        
        if (adminStatus != 201) {
            String errorMsg = String.format("Admin registration failed with status: %d, Response: %s, Exception: %s",
                    adminStatus, adminResponseBody, 
                    adminRegResult.getResolvedException() != null ? adminRegResult.getResolvedException().getMessage() : "No exception");
            throw new RuntimeException(errorMsg);
        }

        var adminJsonNode =objectMapper.readTree(adminResponseBody);
        if (adminJsonNode.get("token") == null) {
            throw new RuntimeException("Admin registration failed - no token in response: " + adminResponseBody);
        }
        adminToken = adminJsonNode.get("token").asText();

        // Register and login as customer
        RegisterRequest customerRegister = new RegisterRequest(
                "integrationtest_customer_" + testCounter + "@example.com",
                "password123",
                "Customer",
                "Test",
                UserRole.CUSTOMER
        );

        MvcResult customerRegResult = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customerRegister)))
                .andReturn();

        int customerStatus = customerRegResult.getResponse().getStatus();
        String customerResponseBody = customerRegResult.getResponse().getContentAsString();
        
        if (customerStatus != 201) {
            String errorMsg = String.format("Customer registration failed with status: %d, Response: %s, Exception: %s",
                    customerStatus, customerResponseBody, 
                    customerRegResult.getResolvedException() != null ? customerRegResult.getResolvedException().getMessage() : "No exception");
            throw new RuntimeException(errorMsg);
        }

        var customerJsonNode = objectMapper.readTree(customerResponseBody);
        if (customerJsonNode.get("token") == null) {
            throw new RuntimeException("Customer registration failed - no token in response: " + customerResponseBody);
        }
        customerToken = customerJsonNode.get("token").asText();
    }

    private void cleanDatabase() throws Exception {
    }

    @Test
    void testRegisterAndLogin() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "newuser@example.com",
                "password123",
                "New",
                "User",
                UserRole.CUSTOMER
        );

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("newuser@example.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void testLoginUser() throws Exception {
        // First, register a new user
        RegisterRequest register = new RegisterRequest(
                "logintest_" + testCounter + "@example.com",
                "password123",
                "Test",
                "User",
                UserRole.CUSTOMER
        );

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated());

        // Now login with those credentials
        AuthRequest request = new AuthRequest(
                "logintest_" + testCounter + "@example.com",
                "password123"
        );

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("logintest_" + testCounter + "@example.com"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void testCreateVideoAsAdmin() throws Exception {
        VideoRequest request = new VideoRequest(
                "Integration Test Movie",
                "Test Director",
                "Test Genre"
        );

        mockMvc.perform(post("/api/admin/videos/create")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + adminToken)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Integration Test Movie"))
                .andExpect(jsonPath("$.availableForRent").value(true));
    }

    @Test
    void testGetAllVideos() throws Exception {
        // Create a video first
        VideoRequest videoRequest = new VideoRequest(
                "Video for Listing",
                "Director",
                "Genre"
        );

        mockMvc.perform(post("/api/admin/videos/create")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + adminToken)
                .content(objectMapper.writeValueAsString(videoRequest)))
                .andExpect(status().isCreated());

        // Get all videos
        mockMvc.perform(get("/api/videos")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void testRentVideo() throws Exception {
        // Create a video
        VideoRequest videoRequest = new VideoRequest(
                "Video to Rent",
                "Director",
                "Genre"
        );

        MvcResult result = mockMvc.perform(post("/api/admin/videos/create")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + adminToken)
                .content(objectMapper.writeValueAsString(videoRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String videoResponse = result.getResponse().getContentAsString();
        Long videoId = objectMapper.readTree(videoResponse).get("id").asLong();

        // Rent the video
        mockMvc.perform(post("/api/videos/" + videoId + "/rent")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.videoId").value(videoId.intValue()));
    }

    @Test
    void testReturnVideo() throws Exception {
        // Create a video
        VideoRequest videoRequest = new VideoRequest(
                "Video to Return",
                "Director",
                "Genre"
        );

        MvcResult videoResult = mockMvc.perform(post("/api/admin/videos/create")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + adminToken)
                .content(objectMapper.writeValueAsString(videoRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String videoResponse = videoResult.getResponse().getContentAsString();
        Long videoId = objectMapper.readTree(videoResponse).get("id").asLong();

        // Rent the video
        MvcResult rentalResult = mockMvc.perform(post("/api/videos/" + videoId + "/rent")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isCreated())
                .andReturn();

        String rentalResponse = rentalResult.getResponse().getContentAsString();
        Long rentalId = objectMapper.readTree(rentalResponse).get("id").asLong();

        // Return the video
        mockMvc.perform(post("/api/rentals/" + rentalId + "/return")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(false))
                .andExpect(jsonPath("$.returnDate").isNotEmpty());
    }

    @Test
    void testUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/videos"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testForbiddenAccessForCustomer() throws Exception {
        VideoRequest request = new VideoRequest(
                "Admin Only Movie",
                "Director",
                "Genre"
        );

        mockMvc.perform(post("/api/admin/videos/create")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + customerToken)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testRentalLimit() throws Exception {
        // Create 3 videos
        VideoRequest videoRequest1 = new VideoRequest("Movie 1", "Director", "Genre");
        VideoRequest videoRequest2 = new VideoRequest("Movie 2", "Director", "Genre");
        VideoRequest videoRequest3 = new VideoRequest("Movie 3", "Director", "Genre");

        MvcResult result1 = mockMvc.perform(post("/api/admin/videos/create")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + adminToken)
                .content(objectMapper.writeValueAsString(videoRequest1)))
                .andExpect(status().isCreated()).andReturn();
        Long videoId1 = objectMapper.readTree(result1.getResponse().getContentAsString()).get("id").asLong();

        MvcResult result2 = mockMvc.perform(post("/api/admin/videos/create")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + adminToken)
                .content(objectMapper.writeValueAsString(videoRequest2)))
                .andExpect(status().isCreated()).andReturn();
        Long videoId2 = objectMapper.readTree(result2.getResponse().getContentAsString()).get("id").asLong();

        MvcResult result3 = mockMvc.perform(post("/api/admin/videos/create")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + adminToken)
                .content(objectMapper.writeValueAsString(videoRequest3)))
                .andExpect(status().isCreated()).andReturn();
        Long videoId3 = objectMapper.readTree(result3.getResponse().getContentAsString()).get("id").asLong();

        // Rent 2 videos
        mockMvc.perform(post("/api/videos/" + videoId1 + "/rent")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/videos/" + videoId2 + "/rent")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isCreated());

        // Try to rent 3rd video - should fail
        mockMvc.perform(post("/api/videos/" + videoId3 + "/rent")
                .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isBadRequest());
    }
}
