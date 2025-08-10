package com.digitaltolk.translation.service;

import com.digitaltolk.translation.config.JwtUtil;
import com.digitaltolk.translation.dto.AuthRequest;
import com.digitaltolk.translation.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Test
    void login_returnsToken() {
        AuthenticationManager am = mock(AuthenticationManager.class);
        JwtUtil jwt = mock(JwtUtil.class);

        when(jwt.generateToken("admin")).thenReturn("token-123");

        var svc = new AuthServiceImpl(am, jwt);

        var req = new AuthRequest();
        req.setUsername("admin");
        req.setPassword("admin123");

        var res = svc.login(req);

        verify(am).authenticate(any(UsernamePasswordAuthenticationToken.class));
        assertThat(res.getToken()).isEqualTo("token-123");
    }
}
