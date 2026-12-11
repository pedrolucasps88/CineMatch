
package br.com.cinematch.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.cinematch.dto.RatingRequest;
import br.com.cinematch.dto.RatingResponseDTO;
import br.com.cinematch.model.Rating;
import br.com.cinematch.service.RatingService;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService service;

    public RatingController(RatingService service) {
        this.service = service;
    }

    private RatingResponseDTO convertToResponse(Rating rating) {
        return new RatingResponseDTO(
            rating.getId(),
            rating.getUser().getId(),
            rating.getMovie().getId(),
            rating.getMovie().getTitle(),
            rating.getType(),
            rating.getCreatedAt()

        );
    }

    @PostMapping
    public ResponseEntity<Void> rateMovie(
            @RequestBody RatingRequest request) {

        boolean success = service.rateContent(
                request.userId(),
                request.content(),
                request.type()
                );

        if (!success) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RatingResponseDTO>> getUserRatings(
            @PathVariable Long userId) {

        return ResponseEntity.ok(service.getUserRatings(userId).stream()
        .map(r-> convertToResponse(r)).toList());
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<RatingResponseDTO>> getMovieRatings(
            @PathVariable Long movieId) {

        return ResponseEntity.ok(service.getMovieRatings(movieId).stream()
        .map(r-> convertToResponse(r)).toList());
    }

    @GetMapping("/user/{userId}/movie/{movieId}")
    public ResponseEntity<RatingResponseDTO> getUserRatingForMovie(
            @PathVariable Long userId,
            @PathVariable Long movieId) {

        Rating rating = service.getUserRatingForMovie(userId, movieId);

        if (rating == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertToResponse(rating));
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