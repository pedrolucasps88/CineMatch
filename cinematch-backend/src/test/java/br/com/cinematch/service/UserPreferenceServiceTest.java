
package br.com.cinematch.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.cinematch.repository.UserPreferenceRepository;
import br.com.cinematch.repository.UserRepository;

class UserPreferenceServiceTest {

    private UserPreferenceService userPreferenceService;

    private UserPreferenceRepository repository;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {

        repository = mock(UserPreferenceRepository.class);
        userRepository = mock(UserRepository.class);

        userPreferenceService = new UserPreferenceService(
            repository,
            userRepository
        );
    }

    @Test
    void shouldRejectPreferenceWithInvalidWeight() {

        assertFalse(
            userPreferenceService.addPreference(
                1L, 28, "Action", 150
            )
        );

        assertFalse(
            userPreferenceService.addPreference(
                1L, 28, "Action", -10
            )
        );

        verifyNoInteractions(repository, userRepository);
    }

    @Test
    void shouldRejectPreferenceWithInvalidGenreId() {

        assertFalse(
            userPreferenceService.addPreference(
                1L, 0, "Action", 80
            )
        );

        assertFalse(
            userPreferenceService.addPreference(
                1L, -1, "Action", 80
            )
        );

        verifyNoInteractions(repository, userRepository);
    }

    @Test
    void shouldReturnEmptyListWhenUserIdIsNull() {

        List<?> preferences =
            userPreferenceService.getUserPreferences(null);

        assertTrue(preferences.isEmpty());
    }

    @Test
    void shouldReturnFalseWhenUserDoesNotExist() {

        when(userRepository.existsById(1L))
            .thenReturn(false);

        assertFalse(
            userPreferenceService.hasPreferences(1L)
        );
    }

    @Test
    void shouldReturnFalseWhenUserIdIsNull() {

        assertFalse(
            userPreferenceService.hasPreferences(null)
        );
    }
}
