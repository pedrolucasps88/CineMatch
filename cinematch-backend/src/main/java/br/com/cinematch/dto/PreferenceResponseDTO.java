package br.com.cinematch.dto;

public record PreferenceResponseDTO(
    Long id,
    Long userId,
    String genre,
    int weight
) {}
