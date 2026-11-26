
package br.com.cinematch.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.cinematch.dto.PreferenceRequest;
import br.com.cinematch.dto.PreferenceResponseDTO;
import br.com.cinematch.model.UserPreference;
import br.com.cinematch.service.UserPreferenceService;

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
            preference.getGenre(),
            preference.getPreferenceWeight()
        );
    }

    @PostMapping
    public ResponseEntity<Void> addPreference(
            @RequestBody PreferenceRequest request) {

        boolean success = service.addPreference(
            request.userId(),
            request.genre(),
            request.weight()
        );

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

    @PutMapping("/{userId}")
    public ResponseEntity<Void> updatePreferenceWeight(
            @PathVariable Long userId,
            @RequestBody PreferenceRequest request) {

        boolean success = service.updatePreferenceWeight(
            userId,
            request.genre(),
            request.weight()
        );

        if (!success) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/{genre}")
    public ResponseEntity<Void> deletePreference(
            @PathVariable Long userId,
            @PathVariable String genre) {

        boolean deleted = service.deletePreference(userId, genre);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
