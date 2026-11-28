package br.com.cinematch.dto;

public record UpdatePreferenceRequest(
    Integer tmdbGenreId,
    Integer preferenceWeight
) {}
