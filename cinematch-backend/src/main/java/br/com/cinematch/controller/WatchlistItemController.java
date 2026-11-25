
package br.com.cinematch.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.cinematch.model.WatchlistItem;
import br.com.cinematch.service.WatchlistItemService;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistItemController {

    private final WatchlistItemService service;

    public WatchlistItemController(WatchlistItemService service) {
        this.service = service;
    }

    public record WatchlistRequest(Long userId, Long movieId) {}

    @PostMapping
    public ResponseEntity<Void> addToWatchlist(
            @RequestBody WatchlistRequest request) {

        boolean success = service.addToWatchlist(
            request.userId(),
            request.movieId()
        );

        if (!success) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.status(201).build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<WatchlistItem>> getUserWatchlist(
            @PathVariable Long userId) {

        return ResponseEntity.ok(service.getUserWatchlist(userId));
    }

    @PutMapping("/{userId}/{movieId}/watched")
    public ResponseEntity<Void> markAsWatched(
            @PathVariable Long userId,
            @PathVariable Long movieId) {

        boolean success = service.markAsWatched(userId, movieId);

        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/{movieId}")
    public ResponseEntity<Void> removeFromWatchlist(
            @PathVariable Long userId,
            @PathVariable Long movieId) {

        boolean deleted = service.removeFromWatchlist(userId, movieId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
