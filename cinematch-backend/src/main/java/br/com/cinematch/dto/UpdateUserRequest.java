package br.com.cinematch.dto;

public record UpdateUserRequest(
        String name,
        String bio,
        String pictureUrl) {
}
