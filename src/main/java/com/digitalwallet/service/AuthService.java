package com.digitalwallet.service;

import com.digitalwallet.dto.request.LoginRequest;
import com.digitalwallet.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse login(LoginRequest request);
}
