package br.com.cinematch.dto;

public record UserResponseDTO(
    Long id,
    String name,
    String email,
    String bio,
    String pictureUrl) {
}
