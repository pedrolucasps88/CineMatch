package br.com.cinematch.dto;

public record PreferenceResponseDTO(
    Long id,
    Long userId,
    Integer tmdbGenreId,
    String genre,
    Integer initialWeight,
    Integer preferenceWeight
) {}
