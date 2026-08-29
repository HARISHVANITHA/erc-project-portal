package com.x10think.erc.service;

import com.x10think.erc.dto.request.LoginRequestDTO;
import com.x10think.erc.dto.request.RefreshRequestDTO;
import com.x10think.erc.dto.response.LoginResponseDTO;
import com.x10think.erc.entity.EmployeeRole;
import com.x10think.erc.security.JwtService;
import com.x10think.erc.support.TestFixtures;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AuthServiceTest {

    @Autowired private AuthService authService;
    @Autowired private TestFixtures fixtures;
    @Autowired private JwtService jwtService;

    @Test
    void logsInWithCorrectCredentials() {
        fixtures.employee("BD001", EmployeeRole.BUSINESS_DEVELOPMENT);

        LoginResponseDTO response = authService.login(new LoginRequestDTO("BD001", "ChangeMe123!"));

        assertNotNull(response.accessToken());
        assertNotNull(response.refreshToken());
        assertEquals("BD001", response.employeeCode());
        assertEquals("BUSINESS_DEVELOPMENT", response.role());
    }

    @Test
    void rejectsAWrongPassword() {
        fixtures.employee("BD002", EmployeeRole.BUSINESS_DEVELOPMENT);

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequestDTO("BD002", "wrong-password")));
    }

    @Test
    void rejectsAnUnknownEmployeeId() {
        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequestDTO("NOBODY", "whatever")));
    }

    // Spec section 4: same error for both cases, so the login endpoint can't
    // be used to enumerate which employee IDs exist.
    @Test
    void givesTheSameErrorForWrongPasswordAndUnknownEmployee() {
        fixtures.employee("BD003", EmployeeRole.BUSINESS_DEVELOPMENT);

        BadCredentialsException wrongPassword = assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequestDTO("BD003", "wrong-password")));
        BadCredentialsException unknownEmployee = assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequestDTO("NOBODY", "whatever")));

        assertEquals(wrongPassword.getMessage(), unknownEmployee.getMessage());
    }

    @Test
    void rejectsAnInactiveEmployeeEvenWithTheCorrectPassword() {
        fixtures.inactiveEmployee("BD004", EmployeeRole.BUSINESS_DEVELOPMENT);

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequestDTO("BD004", "ChangeMe123!")));
    }

    @Test
    void refreshTokenIssuesANewValidAccessToken() {
        fixtures.employee("BD005", EmployeeRole.BUSINESS_DEVELOPMENT);
        LoginResponseDTO initial = authService.login(new LoginRequestDTO("BD005", "ChangeMe123!"));

        LoginResponseDTO refreshed = authService.refresh(new RefreshRequestDTO(initial.refreshToken()));

        assertNotNull(refreshed.accessToken());
        assertTrue(jwtService.parseClaims(refreshed.accessToken()).isPresent());
        assertTrue(jwtService.isAccessToken(jwtService.parseClaims(refreshed.accessToken()).get()));
    }

    @Test
    void rejectsAnAccessTokenPresentedAsARefreshToken() {
        fixtures.employee("BD006", EmployeeRole.BUSINESS_DEVELOPMENT);
        LoginResponseDTO login = authService.login(new LoginRequestDTO("BD006", "ChangeMe123!"));

        // login.accessToken() is type=access, not type=refresh - must be rejected here
        assertThrows(BadCredentialsException.class,
                () -> authService.refresh(new RefreshRequestDTO(login.accessToken())));
    }
}
