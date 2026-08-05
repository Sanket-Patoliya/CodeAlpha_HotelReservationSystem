package com.staynest.service;

import com.staynest.dto.AuthRequest;
import com.staynest.dto.AuthResponse;
import com.staynest.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse authenticate(AuthRequest request);
}
