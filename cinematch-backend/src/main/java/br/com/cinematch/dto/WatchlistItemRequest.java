package br.com.cinematch.dto;

public record WatchlistItemRequest(
        Long userId,
        RecommendationResponseDTO content
) {}
