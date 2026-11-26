package br.com.cinematch.dto;

import br.com.cinematch.model.MediaType;

public record MovieResponseDTO(
    Long id,
    String imdbId,
    String title,
    String year,
    MediaType type,
    String genre,
    String plot,
    String posterUrl,
    String imdbRating
) {}
