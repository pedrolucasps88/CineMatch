package br.com.cinematch.dto;

public record PreferenceRequest(
    Long userId,
    Integer tmdbGenreId,
    String genre,
    Integer initialWeight
) {}
