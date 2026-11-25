
package br.com.cinematch.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.cinematch.model.Rating;
import br.com.cinematch.model.RatingType;
import br.com.cinematch.service.RatingService;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService service;

    public RatingController(RatingService service) {
        this.service = service;
    }

    public record RatingRequest(
        Long userId,
        Long movieId,
        RatingType type
    ) {}

    @PostMapping
    public ResponseEntity<Void> rateMovie(
            @RequestBody RatingRequest request) {

        boolean success = service.rateMovie(
            request.userId(),
            request.movieId(),
            request.type()
        );

        if (!success) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Rating>> getUserRatings(
            @PathVariable Long userId) {

        return ResponseEntity.ok(service.getUserRatings(userId));
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<Rating>> getMovieRatings(
            @PathVariable Long movieId) {

        return ResponseEntity.ok(service.getMovieRatings(movieId));
    }

    @GetMapping("/user/{userId}/movie/{movieId}")
    public ResponseEntity<Rating> getUserRatingForMovie(
            @PathVariable Long userId,
            @PathVariable Long movieId) {

        Rating rating = service.getUserRatingForMovie(userId, movieId);

        if (rating == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(rating);
    }

    @DeleteMapping("/user/{userId}/movie/{movieId}")
    public ResponseEntity<Void> deleteRating(
            @PathVariable Long userId,
            @PathVariable Long movieId) {

        boolean deleted = service.deleteRating(userId, movieId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}