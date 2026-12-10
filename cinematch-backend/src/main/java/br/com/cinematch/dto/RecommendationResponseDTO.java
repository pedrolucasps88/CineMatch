package br.com.cinematch.dto;

import java.util.List;

import br.com.cinematch.model.MediaType;

public record RecommendationResponseDTO(
    Long tmdbId,	
    String title,
    String overview,	
    String posterUrl,	
    String releaseDate,	
    List<Integer> genreIds,		
    Double voteAverage,
    MediaType mediaType,
    Double recommendationScore
) {}
