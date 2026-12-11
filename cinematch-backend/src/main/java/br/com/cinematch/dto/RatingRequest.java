package br.com.cinematch.dto;
import br.com.cinematch.model.RatingType;

public record RatingRequest(
        Long userId,
        RecommendationResponseDTO content,
        RatingType type
) {}
