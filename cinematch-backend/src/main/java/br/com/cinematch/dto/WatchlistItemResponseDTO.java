package br.com.cinematch.dto;

import java.time.LocalDateTime;

public record WatchlistItemResponseDTO(
    Long id,
    Long movieId,
    String movieTitle,
    Long tmdbId,
    LocalDateTime addedAt,
    boolean watched
) {}
