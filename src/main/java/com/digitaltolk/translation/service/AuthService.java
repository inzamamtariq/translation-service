package com.digitaltolk.translation.service;

import com.digitaltolk.translation.dto.AuthRequest;
import com.digitaltolk.translation.dto.AuthResponse;

public interface AuthService {
    AuthResponse login(AuthRequest request);
}
