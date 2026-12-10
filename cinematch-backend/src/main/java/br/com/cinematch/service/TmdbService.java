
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

    public TmdbSearchResponse discoverMovies(
            List<Integer> genreIds, int page) {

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

    public TmdbSearchResponse discoverSeries(
            List<Integer> genreIds, int page) {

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

    public TmdbMovieDetails getDetails(
        MediaType type, Long tmdbId) {

        String endpoint = type == MediaType.MOVIE? "/movie/{id}": "/tv/{id}";

        return tmdbRestClient.get()
            .uri(endpoint + "?language=pt-BR", tmdbId)
            .retrieve()
            .body(TmdbMovieDetails.class);
    }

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

    private String buildGenreFilter(List<Integer> genreIds) {

        if (genreIds == null || genreIds.isEmpty()) {
            return "";
        }

        return genreIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining("|"));
    }
}
