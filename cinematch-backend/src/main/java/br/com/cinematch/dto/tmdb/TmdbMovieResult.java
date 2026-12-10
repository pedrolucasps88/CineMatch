
package br.com.cinematch.dto.tmdb;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TmdbMovieResult(
    Long id,
    String title,
    String name,
    String overview,

    @JsonProperty("poster_path")
    String posterPath,

    @JsonProperty("release_date")
    String releaseDate,

    @JsonProperty("first_air_date")
    String firstAirDate,

    @JsonProperty("genre_ids")
    List<Integer> genreIds,

    @JsonProperty("vote_average")
    Double voteAverage
) {}
