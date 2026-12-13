package br.com.cinematch.dto.tmdb;

public record TmdbVideo(
    String key,
    String site,
    String type,
    Boolean official
) {}