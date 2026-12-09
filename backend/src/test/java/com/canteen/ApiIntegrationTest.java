package com.canteen;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.path("data").path("token").asText();
    }

    @Test
    @DisplayName("Full Student & Admin Security, Order Token, and Complaint Integration Flow")
    void testEndToEndAuthOrderTokenAndComplaints() throws Exception {
        // 1. Health & public menu should work without auth
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(6))));

        // 2. Public registration ignores ADMIN role and forces STUDENT
        String registerPayload = """
                {
                  "name": "Test Student",
                  "email": "integration.student@college.edu",
                  "password": "password123",
                  "role": "ADMIN"
                }
                """;
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.user.role").value("STUDENT"))
                .andExpect(jsonPath("$.data.user.password").doesNotExist())
                .andReturn();

        String newStudentToken = objectMapper.readTree(regRes.getResponse().getContentAsString())
                .path("data").path("token").asText();

        // 3. Student cannot access admin orders or admin complaints (403 Forbidden)
        mockMvc.perform(get("/api/admin/orders")
                        .header("Authorization", "Bearer " + newStudentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/complaints")
                        .header("Authorization", "Bearer " + newStudentToken))
                .andExpect(status().isForbidden());

        // 4. Student places order -> backend computes total & generates unique token
        String orderBody = """
                {
                  "items": [
                    {"menuItemId": 1, "quantity": 2},
                    {"menuItemId": 5, "quantity": 1}
                  ]
                }
                """;
        MvcResult orderRes = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + newStudentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.tokenNumber", startsWith("TKN-")))
                .andExpect(jsonPath("$.data.totalAmount").value(140.0))
                .andExpect(jsonPath("$.data.status").value("PLACED"))
                .andReturn();

        long orderId = objectMapper.readTree(orderRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 5. Default seeded student cannot view/cancel newStudent's order
        String seededStudentToken = loginAndGetToken("student@canteen.com", "student123");
        mockMvc.perform(get("/api/orders/" + orderId)
                        .header("Authorization", "Bearer " + seededStudentToken))
                .andExpect(status().isUnauthorized());

        // 6. Admin advances order PLACED -> ACCEPTED -> PREPARING -> READY -> COMPLETED
        String adminToken = loginAndGetToken("admin@canteen.com", "admin123");
        for (String nextStatus : new String[]{"ACCEPTED", "PREPARING", "READY", "COMPLETED"}) {
            mockMvc.perform(put("/api/admin/orders/" + orderId + "/status")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\":\"" + nextStatus + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.status").value(nextStatus));
        }

        // 7. Student submits a complaint with optional PNG photo
        byte[] pngBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        MockMultipartFile photo = new MockMultipartFile("photo", "plate.png", "image/png", pngBytes);

        MvcResult complaintRes = mockMvc.perform(multipart("/api/complaints")
                        .file(photo)
                        .param("category", "FOOD_QUALITY")
                        .param("description", "Dosa was lukewarm when served.")
                        .header("Authorization", "Bearer " + newStudentToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.hasPhoto").value(true))
                .andReturn();

        long complaintId = objectMapper.readTree(complaintRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Seeded student only sees their own complaints (not newStudent's complaint)
        mockMvc.perform(get("/api/complaints/my")
                        .header("Authorization", "Bearer " + seededStudentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));

        // Admin views complaints, fetches photo, and updates status to RESOLVED
        mockMvc.perform(get("/api/admin/complaints")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(complaintId));

        mockMvc.perform(get("/api/complaints/" + complaintId + "/photo")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        mockMvc.perform(put("/api/admin/complaints/" + complaintId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"adminResponse\":\"Fresh batch prepared.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RESOLVED"))
                .andExpect(jsonPath("$.data.adminResponse").value("Fresh batch prepared."));
    }
}
