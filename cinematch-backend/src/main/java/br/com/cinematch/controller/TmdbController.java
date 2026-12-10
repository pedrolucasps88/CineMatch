package br.com.cinematch.controller;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.cinematch.dto.MovieResponseDTO;
import br.com.cinematch.service.MovieImportService;
import br.com.cinematch.dto.tmdb.TmdbSearchResponse;
import br.com.cinematch.dto.tmdb.TmdbGenreResponse;
import br.com.cinematch.dto.tmdb.TmdbMovieDetails;
import br.com.cinematch.model.MediaType;
import br.com.cinematch.model.Movie;
import br.com.cinematch.service.TmdbService;

@RestController
@RequestMapping("/api/tmdb")
public class TmdbController {

    private final TmdbService service;
    private final MovieImportService importService;

    public TmdbController(
        TmdbService service,
        MovieImportService importService) {

        this.service = service;
        this.importService = importService;
    }


    private MovieResponseDTO convertToResponse(Movie movie) {
        return new MovieResponseDTO(
                movie.getId(),
                movie.getTmdbId(),
                movie.getTitle(),
                movie.getYear(),
                movie.getType(),
                movie.getGenre(),
                movie.getPlot(),
                movie.getPosterUrl(),
                movie.getVoteAverage()
        );
    }

    @PostMapping("/import/movies/{tmdbId}")
    public ResponseEntity<MovieResponseDTO> importMovie(
        @PathVariable Long tmdbId) {

        Movie movie = importService.importTitle(
            MediaType.MOVIE, tmdbId);

        if (movie == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(convertToResponse(movie));
    }

    @PostMapping("/import/series/{tmdbId}")
    public ResponseEntity<MovieResponseDTO> importSeries(
        @PathVariable Long tmdbId) {

        Movie movie = importService.importTitle(
                MediaType.SERIES, tmdbId);

        if (movie == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(convertToResponse(movie));
    }


    @GetMapping("/search/movies")
    public ResponseEntity<TmdbSearchResponse> searchMovies(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page) {

        if (query == null || query.isBlank() || page < 1) {
            return ResponseEntity.badRequest().build();
        }

        TmdbSearchResponse response = service.searchMovies(query, page);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search/series")
    public ResponseEntity<TmdbSearchResponse> searchSeries(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page) {

        if (query == null || query.isBlank() || page < 1) {
            return ResponseEntity.badRequest().build();
        }

        TmdbSearchResponse response = service.searchSeries(query, page);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/genres/movies")
    public ResponseEntity<TmdbGenreResponse> getMovieGenres() {

        TmdbGenreResponse response = service.getGenres(MediaType.MOVIE);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/genres/series")
    public ResponseEntity<TmdbGenreResponse> getSeriesGenres() {

        TmdbGenreResponse response = service.getGenres(MediaType.SERIES);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/discover/movies")
    public ResponseEntity<TmdbSearchResponse> discoverMovies(
            @RequestParam(required = false) List<Integer> genres,
            @RequestParam(defaultValue = "1") int page) {

        if (page < 1) {
            return ResponseEntity.badRequest().build();
        }

        TmdbSearchResponse response = service.discoverMovies(genres, page);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/discover/series")
    public ResponseEntity<TmdbSearchResponse> discoverSeries(
            @RequestParam(required = false) List<Integer> genres,
            @RequestParam(defaultValue = "1") int page) {

        if (page < 1) {
            return ResponseEntity.badRequest().build();
        }

        TmdbSearchResponse response = service.discoverSeries(genres, page);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/movies/{tmdbId}")
    public ResponseEntity<TmdbMovieDetails> getMovieDetails(
            @PathVariable Long tmdbId) {

        if (tmdbId == null || tmdbId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        TmdbMovieDetails response = service.getDetails(MediaType.MOVIE, tmdbId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/series/{tmdbId}")
    public ResponseEntity<TmdbMovieDetails> getSeriesDetails(
            @PathVariable Long tmdbId) {

        if (tmdbId == null || tmdbId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        TmdbMovieDetails response = service.getDetails(MediaType.SERIES, tmdbId);

        return ResponseEntity.ok(response);
    }
}
