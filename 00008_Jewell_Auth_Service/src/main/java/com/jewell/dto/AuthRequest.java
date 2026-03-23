package com.jewell.dto;

import java.util.Set;

import lombok.Data;

@Data
public class AuthRequest {
    private String name;
    private String email;
    private String password;
    private Set<String> roles;
}