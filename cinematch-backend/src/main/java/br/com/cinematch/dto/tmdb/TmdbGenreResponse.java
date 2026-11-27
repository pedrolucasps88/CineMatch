package br.com.cinematch.dto.tmdb;
import java.util.List;

public record TmdbGenreResponse(
    List<TmdbGenre> genres
) {}
