package br.com.cinematch.dto;

public record RegisterUserRequest(
    String name,
    String email,
    String password,
    String bio,
    String pictureUrl) {

}
