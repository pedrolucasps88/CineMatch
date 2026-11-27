package br.com.cinematch.dto;

import br.com.cinematch.model.MediaType;

public record MovieResponseDTO(
    Long id,
    Long tmdbId,
    String title,
    String year,
    MediaType type,
    String genre,
    String plot,
    String posterUrl,
    Double voteAverage
) {}
