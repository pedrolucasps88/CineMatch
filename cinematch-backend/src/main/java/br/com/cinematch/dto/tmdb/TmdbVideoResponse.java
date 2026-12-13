package br.com.cinematch.dto.tmdb;

import java.util.List;

public record TmdbVideoResponse(
    List<TmdbVideo> results
) {}