package br.com.cinematch.dto;
import java.time.LocalDateTime;
import br.com.cinematch.model.RatingType;
public record RatingResponseDTO(
    Long id,
    Long userId,
    Long movieId,
    String movieTitle,
    RatingType type,
    LocalDateTime createdAt
) {}
