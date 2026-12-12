package br.com.cinematch.dto;

public record LoginUserRequest(
    String email,
    String password
) {}
