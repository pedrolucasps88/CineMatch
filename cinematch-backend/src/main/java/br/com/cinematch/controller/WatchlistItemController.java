
package br.com.cinematch.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.cinematch.dto.WatchlistItemResponseDTO;
import br.com.cinematch.dto.WatchlistItemRequest;
import br.com.cinematch.model.WatchlistItem;
import br.com.cinematch.service.WatchlistItemService;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistItemController {

    private final WatchlistItemService service;

    public WatchlistItemController(WatchlistItemService service) {
        this.service = service;
    }

    private WatchlistItemResponseDTO convertToResponse(WatchlistItem item) {
        return new WatchlistItemResponseDTO(
            item.getId(),
            item.getMovie().getId(),
            item.getMovie().getTitle(),
            item.getMovie().getTmdbId(),
            item.getMovie().getPosterUrl(),
            item.getMovie().getType().name(),
            item.getAddedAt(),
            item.isWatched()
        );
    }

    @PostMapping
    public ResponseEntity<Void> addToWatchlist(
            @RequestBody WatchlistItemRequest request) {

        boolean success = service.addToWatchlist(
            request.userId(),
            request.content()
            );

        if (!success) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.status(201).build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<WatchlistItemResponseDTO>> getUserWatchlist(
            @PathVariable Long userId) {

        return ResponseEntity.ok(service.getUserWatchlist(userId).stream()
        .map(w-> convertToResponse(w)).toList());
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
