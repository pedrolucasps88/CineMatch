
package br.com.cinematch.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.cinematch.dto.MovieResponseDTO;
import br.com.cinematch.model.Movie;
import br.com.cinematch.service.MovieService;
import br.com.cinematch.model.MediaType;
import br.com.cinematch.service.TmdbService;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService service;
    private final TmdbService tmdbService;

    public MovieController(MovieService service, TmdbService tmdbService) {
        this.service = service;
        this.tmdbService = tmdbService;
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

    @GetMapping
    public ResponseEntity<List<MovieResponseDTO>> getAllMovies() {
        return ResponseEntity.ok(service.getAllMovies().stream()
        .map(r-> convertToResponse(r)).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> getMovieById(@PathVariable Long id) {

        Movie movie = service.getMovieById(id);

        if (movie == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertToResponse(movie));
    }

    @GetMapping("/tmdb/{tmdbId}")
    public ResponseEntity<MovieResponseDTO> getMovieByTmdbId(
            @PathVariable Long tmdbId) {

        Movie movie = service.getMovieByTmdbId(tmdbId);

        if (movie == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertToResponse(movie));
    }

    @GetMapping("catalog/search")
    public ResponseEntity<List<MovieResponseDTO>> searchMovies(
            @RequestParam String title) {

        return ResponseEntity.ok(service.searchMoviesByTitle(title).stream()
        .map(m-> convertToResponse(m)).toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {

        boolean deleted = service.deleteMovie(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tmdb/{tmdbId}/trailer")
    public ResponseEntity<String> getTrailer(
            @PathVariable Long tmdbId,
            @RequestParam MediaType type) {

        String trailerKey = tmdbService.getTrailerKey(type, tmdbId);

        if (trailerKey == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(trailerKey);
    }
}
