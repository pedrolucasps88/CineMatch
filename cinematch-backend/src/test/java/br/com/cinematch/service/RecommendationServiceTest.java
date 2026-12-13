
package br.com.cinematch.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.cinematch.dto.RecommendationResponseDTO;
import br.com.cinematch.model.MediaType;
import br.com.cinematch.model.UserPreference;

class RecommendationServiceTest {

    private RecommendationService recommendationService;

    private TmdbService tmdbService;
    private UserPreferenceService userPreferenceService;
    private RatingService ratingService;
    private WatchlistItemService watchlistItemService;

    @BeforeEach
    void setUp() {

        tmdbService = mock(TmdbService.class);
        userPreferenceService = mock(UserPreferenceService.class);
        ratingService = mock(RatingService.class);
        watchlistItemService = mock(WatchlistItemService.class);

        recommendationService = new RecommendationService(
            tmdbService,
            userPreferenceService,
            ratingService,
            watchlistItemService
        );
    }

    private UserPreference createPreference(
            Integer genreId, int weight) {

        UserPreference preference = new UserPreference();
        preference.setTmdbGenreId(genreId);
        preference.setPreferenceWeight(weight);

        return preference;
    }

    private RecommendationResponseDTO createMovie(
            Long id, String title,
            List<Integer> genreIds, Double voteAverage) {

        return new RecommendationResponseDTO(
            id,
            title,
            "Movie description",
            null,
            "2025-01-01",
            genreIds,
            voteAverage,
            MediaType.MOVIE,
            0.0
        );
    }

    @Test
    void shouldCalculateHighScoreForPreferredGenres() {

        List<UserPreference> preferences = List.of(
            createPreference(28, 80),
            createPreference(12, 100)
        );

        RecommendationResponseDTO movie =
            createMovie(1L, "Test Movie", List.of(28, 12), 8.0);

        Double score = recommendationService.calculateScore(
            movie, preferences
        );

        assertEquals(88.0, score, 0.001);
    }

    @Test
    void shouldCalculateLowScoreForLessPreferredGenres() {

        List<UserPreference> preferences = List.of(
            createPreference(28, 20),
            createPreference(12, 40)
        );

        RecommendationResponseDTO movie =
            createMovie(1L, "Test Movie", List.of(28, 12), 8.0);

        Double score = recommendationService.calculateScore(
            movie, preferences
        );

        assertEquals(40.0, score, 0.001);
    }

    @Test
    void shouldConsiderZeroWhenMovieHasNoRating() {

        List<UserPreference> preferences = List.of(
            createPreference(28, 100)
        );

        RecommendationResponseDTO movie =
            createMovie(1L, "Test Movie", List.of(28), null);

        Double score = recommendationService.calculateScore(
            movie, preferences
        );

        assertEquals(80.0, score, 0.001);
    }

    @Test
    void shouldConsiderZeroPreferenceWhenGenreDoesNotMatch() {

        List<UserPreference> preferences = List.of(
            createPreference(28, 100)
        );

        RecommendationResponseDTO movie =
            createMovie(1L, "Test Movie", List.of(35), 8.0);

        Double score = recommendationService.calculateScore(
            movie, preferences
        );

        assertEquals(16.0, score, 0.001);
    }

    @Test
    void shouldSortRecommendationsByHighestScore() {

        Long userId = 1L;

        List<UserPreference> preferences = List.of(
            createPreference(28, 100),
            createPreference(35, 20)
        );

        when(userPreferenceService.getUserPreferences(userId))
            .thenReturn(preferences);

        when(ratingService.getUserRatings(userId))
            .thenReturn(List.of());

        when(watchlistItemService.getUserWatchlist(userId))
            .thenReturn(List.of());

        RecommendationResponseDTO lowScoreMovie =
            createMovie(1L, "Low Score", List.of(35), 5.0);

        RecommendationResponseDTO highScoreMovie =
            createMovie(2L, "High Score", List.of(28), 9.0);

        List<RecommendationResponseDTO> result =
            recommendationService.getRecommendations(
                List.of(lowScoreMovie, highScoreMovie),
                userId
            );

        assertEquals(2, result.size());
        assertEquals("High Score", result.get(0).title());
        assertEquals("Low Score", result.get(1).title());
    }
}
