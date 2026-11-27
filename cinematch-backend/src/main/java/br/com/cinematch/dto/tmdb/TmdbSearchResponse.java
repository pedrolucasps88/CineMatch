package br.com.cinematch.dto.tmdb;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TmdbSearchResponse(
    int page,
    List<TmdbMovieResult> results,

    @JsonProperty("total_pages")
    int totalPages,

    @JsonProperty("total_results")
    int totalResults
) {}