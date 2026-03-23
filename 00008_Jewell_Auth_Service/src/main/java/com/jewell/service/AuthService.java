package com.jewell.service;

import com.jewell.dto.AuthRequest;
import com.jewell.dto.AuthResponse;

public interface AuthService 
{
    AuthResponse login(AuthRequest request);
    String register(AuthRequest request);
}