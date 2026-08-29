package com.x10think.erc.integration;

import com.x10think.erc.entity.Employee;
import com.x10think.erc.entity.EmployeeRole;
import com.x10think.erc.security.JwtService;
import com.x10think.erc.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end proof that the security config actually enforces spec section
 * 27/28 through the real filter chain (JwtAuthFilter + @PreAuthorize) -
 * not a unit test of the annotations, an actual HTTP request through Spring
 * Security. This is what would catch a missing @PreAuthorize that a code
 * review might miss.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RoleAuthorizationIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtService jwtService;
    @Autowired private TestFixtures fixtures;

    private String tokenFor(String code, EmployeeRole role) {
        Employee employee = fixtures.employee(code, role);
        return jwtService.generateAccessToken(employee);
    }

    @Test
    void anonymousRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/projects/following"))
                .andExpect(status().isUnauthorized());
    }

    // Phase 13: previously, an unauthenticated request never reached
    // GlobalExceptionHandler at all (rejected earlier in the security
    // filter chain), so it could return whatever Spring Security's default
    // happened to produce - not necessarily this API's documented ApiError
    // shape, and not necessarily even a stable status code across versions.
    // This test locks in the explicit authenticationEntryPoint added in
    // SecurityConfig: same JSON shape as every other error in the app.
    @Test
    void anonymousRequestsGetTheStandardApiErrorShapeNotASecurityDefault() throws Exception {
        mockMvc.perform(get("/api/projects/following"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void businessDevelopmentCannotReachAccountsOnlyEndpoints() throws Exception {
        String token = tokenFor("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);

        mockMvc.perform(get("/api/projects/accounts/incoming")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void technicalCannotChangePaymentStatus() throws Exception {
        String token = tokenFor("TECH" + System.nanoTime() % 100000, EmployeeRole.TECHNICAL);

        mockMvc.perform(put("/api/projects/1/payment-status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("{\"status\":\"COMPLETE\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void accountsCannotReachTechnicalOnlyEndpoints() throws Exception {
        String token = tokenFor("ACC" + System.nanoTime() % 100000, EmployeeRole.ACCOUNTS);

        mockMvc.perform(get("/api/technical/projects")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void businessDevelopmentCanReachItsOwnEndpoints() throws Exception {
        String token = tokenFor("BD" + System.nanoTime() % 100000, EmployeeRole.BUSINESS_DEVELOPMENT);

        mockMvc.perform(get("/api/projects/following")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void anExpiredOrGarbageTokenIsRejectedJustLikeNoToken() throws Exception {
        mockMvc.perform(get("/api/projects/following")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }
}
