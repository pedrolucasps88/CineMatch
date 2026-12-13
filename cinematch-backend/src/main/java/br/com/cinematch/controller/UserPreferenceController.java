
package br.com.cinematch.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.cinematch.dto.PreferenceRequest;
import br.com.cinematch.dto.PreferenceResponseDTO;
import br.com.cinematch.dto.UpdatePreferenceRequest;
import br.com.cinematch.model.UserPreference;
import br.com.cinematch.service.UserPreferenceService;
import br.com.cinematch.dto.BulkPreferenceRequest;

@RestController
@RequestMapping("/api/preferences")
public class UserPreferenceController {

    private final UserPreferenceService service;

    public UserPreferenceController(UserPreferenceService service) {
        this.service = service;
    }

    private PreferenceResponseDTO convertToResponse(UserPreference preference) {
        return new PreferenceResponseDTO(
            preference.getId(),
            preference.getUser().getId(),
            preference.getTmdbGenreId(),
            preference.getGenre(),
            preference.getInitialWeight(),
            preference.getPreferenceWeight()
        );
    }

    @PostMapping
    public ResponseEntity<Void> addPreference(
            @RequestBody PreferenceRequest request) {

        boolean success = service.addPreference(
            request.userId(),
            request.tmdbGenreId(),
            request.genre(),
            request.initialWeight()
        );

        if (!success) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.status(201).build();
    }

    @PostMapping("/bulk")
    public ResponseEntity<Void> addPreferences(
            @RequestBody BulkPreferenceRequest request) {

        boolean success = service.addPreferences(request);

        if (!success) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.status(201).build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<PreferenceResponseDTO>> getUserPreferences(
            @PathVariable Long userId) {

        return ResponseEntity.ok(service.getUserPreferences(userId).stream()
        .map(p-> convertToResponse(p)).toList());
    }

    @GetMapping("/{userId}/exists")
    public ResponseEntity<Boolean> hasPreferences(
            @PathVariable Long userId) {

        return ResponseEntity.ok(service.hasPreferences(userId));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<Void> updatePreferenceWeight(
            @PathVariable Long userId,
            @RequestBody UpdatePreferenceRequest request) {

        boolean success = service.updatePreferenceWeight(
            userId,
            request.tmdbGenreId(),
            request.preferenceWeight());

        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/{tmdbGenreId}")
    public ResponseEntity<Void> deletePreference(
            @PathVariable Long userId,
            @PathVariable Integer tmdbGenreId) {

        boolean deleted = service.deletePreference(userId, tmdbGenreId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
