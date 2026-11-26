package br.com.cinematch.dto;

import java.time.LocalDateTime;

public record WatchlistItemResponseDTO(
    Long id,
    Long movieId,
    String movieTitle,
    String imdbId,
    LocalDateTime addedAt,
    boolean watched
) {}
