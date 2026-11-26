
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
            movie.getImdbId(),
            movie.getTitle(),
            movie.getYear(),
            movie.getType(),
            movie.getGenre(),
            movie.getPlot(),
            movie.getPosterUrl(),
            movie.getImdbRating()
        );
    }

    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(service.getAllMovies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponseDTO> getMovieById(@PathVariable Long id) {

        Movie movie = service.getMovieById(id);

        if (movie == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertToResponse(movie));
    }

    @GetMapping("/imdb/{imdbId}")
    public ResponseEntity<MovieResponseDTO> getMovieByImdbId(
            @PathVariable String imdbId) {

        Movie movie = service.getMovieByImdbId(imdbId);

        if (movie == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertToResponse(movie));
    }

    @GetMapping("/search")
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
}
