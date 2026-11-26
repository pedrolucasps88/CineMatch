package br.com.cinematch.dto;

public record PreferenceRequest(
    Long userId,
    String genre,
    int weight
) {}
