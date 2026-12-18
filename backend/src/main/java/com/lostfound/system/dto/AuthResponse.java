package com.lostfound.system.dto;

public record AuthResponse(String token, String tokenType, String email, String role) {}
