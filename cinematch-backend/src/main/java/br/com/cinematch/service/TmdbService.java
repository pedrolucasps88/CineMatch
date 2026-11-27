
package br.com.cinematch.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import br.com.cinematch.dto.tmdb.TmdbGenreResponse;
import br.com.cinematch.dto.tmdb.TmdbMovieDetails;
import br.com.cinematch.dto.tmdb.TmdbSearchResponse;
import br.com.cinematch.model.MediaType;

@Service
public class TmdbService {

    private final RestClient tmdbRestClient;

    public TmdbService(RestClient tmdbRestClient) {
        this.tmdbRestClient = tmdbRestClient;
    }

    // Search movies by title
    public TmdbSearchResponse searchMovies(String query, int page) {

        return tmdbRestClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/search/movie")
                    .queryParam("query", query)
                    .queryParam("page", page)
                    .queryParam("language", "pt-BR")
                    .build())
                .retrieve()
                .body(TmdbSearchResponse.class);
    }

    // Search series by title
    public TmdbSearchResponse searchSeries(String query, int page) {

        return tmdbRestClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/search/tv")
                    .queryParam("query", query)
                    .queryParam("page", page)
                    .queryParam("language", "pt-BR")
                    .build())
                .retrieve()
                .body(TmdbSearchResponse.class);
    }

    // Discover movies using genre IDs
    public TmdbSearchResponse discoverMovies(
            List<Long> genreIds, int page) {

        String genres = buildGenreFilter(genreIds);

        return tmdbRestClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                        .path("/discover/movie")
                        .queryParam("page", page)
                        .queryParam("language", "pt-BR")
                        .queryParam("sort_by", "popularity.desc")
                        .queryParam("include_adult", false);

                    if (!genres.isEmpty()) {
                        builder.queryParam("with_genres", genres);
                    }

                    return builder.build();
                })
                .retrieve()
                .body(TmdbSearchResponse.class);
    }

    // Discover series using genre IDs
    public TmdbSearchResponse discoverSeries(
            List<Long> genreIds, int page) {

        String genres = buildGenreFilter(genreIds);

        return tmdbRestClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                        .path("/discover/tv")
                        .queryParam("page", page)
                        .queryParam("language", "pt-BR")
                        .queryParam("sort_by", "popularity.desc");

                    if (!genres.isEmpty()) {
                        builder.queryParam("with_genres", genres);
                    }

                    return builder.build();
                })
                .retrieve()
                .body(TmdbSearchResponse.class);
    }

    // Get details of a movie or series
    public TmdbMovieDetails getDetails(
            MediaType type, Long tmdbId) {

        String endpoint = type == MediaType.MOVIE
                ? "/movie/{id}"
                : "/tv/{id}";

        return tmdbRestClient.get()
                .uri(endpoint, tmdbId)
                .retrieve()
                .body(TmdbMovieDetails.class);
    }

    // Get available genres for movies or series
    public TmdbGenreResponse getGenres(MediaType type) {

        String endpoint = type == MediaType.MOVIE
                ? "/genre/movie/list"
                : "/genre/tv/list";

        return tmdbRestClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path(endpoint)
                    .queryParam("language", "pt-BR")
                    .build())
                .retrieve()
                .body(TmdbGenreResponse.class);
    }

    // Convert genre IDs into the format expected by TMDB
    private String buildGenreFilter(List<Long> genreIds) {

        if (genreIds == null || genreIds.isEmpty()) {
            return "";
        }

        return genreIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining("|"));
    }
}
