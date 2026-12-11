
package br.com.cinematch.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.cinematch.dto.MovieResponseDTO;
import br.com.cinematch.model.Movie;
import br.com.cinematch.service.MovieService;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService service;

    public MovieController(MovieService service) {
        this.service = service;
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
            @PathVariable Long imdbId) {

        Movie movie = service.getMovieByTmdbId(imdbId);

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
   /*  @PostMapping("/recommendation")
    public ResponseEntity<MovieResponseDTO> saveRecommendation(
            @RequestBody RecommendationResponseDTO content) {

        Movie movie = service.getOrCreateMovie(content);

        if (movie == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(convertToResponse(movie));
    } */
}
