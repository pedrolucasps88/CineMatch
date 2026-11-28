
package br.com.cinematch.service;

import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.com.cinematch.dto.tmdb.TmdbMovieDetails;
import br.com.cinematch.model.MediaType;
import br.com.cinematch.model.Movie;

@Service
public class MovieImportService {

    private static final String POSTER_BASE_URL =
            "https://image.tmdb.org/t/p/w500";

    private final TmdbService tmdbService;
    private final MovieService movieService;

    public MovieImportService(
            TmdbService tmdbService,
            MovieService movieService) {

        this.tmdbService = tmdbService;
        this.movieService = movieService;
    }

    public Movie importTitle(MediaType type, Long tmdbId) {

        if (type == null || tmdbId == null || tmdbId <= 0) {
            return null;
        }

        Movie existingMovie = movieService.getMovieByTmdbId(tmdbId);

        if (existingMovie != null) {
            return existingMovie;
        }

        TmdbMovieDetails details =
                tmdbService.getDetails(type, tmdbId);

        if (details == null) {
            return null;
        }

        Movie movie = new Movie();

        movie.setTmdbId(details.id());

        String title = type == MediaType.MOVIE
                ? details.title()
                : details.name();

        movie.setTitle(title);

        String releaseDate = type == MediaType.MOVIE
                ? details.releaseDate()
                : details.firstAirDate();

        if (releaseDate != null && releaseDate.length() >= 4) {
            movie.setYear(releaseDate.substring(0, 4));
        }

        movie.setType(type);
        movie.setPlot(details.overview());
        movie.setVoteAverage(details.voteAverage());

        if (details.genres() != null) {
            String genres = details.genres().stream()
                    .map(genre -> genre.name())
                    .collect(Collectors.joining(", "));

            movie.setGenre(genres);
        }

        if (details.posterPath() != null) {
            movie.setPosterUrl(
                    POSTER_BASE_URL + details.posterPath());
        }

        return movieService.saveMovie(movie);
    }
}
