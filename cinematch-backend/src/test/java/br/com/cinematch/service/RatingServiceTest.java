
package br.com.cinematch.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RatingServiceTest {

    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        ratingService = new RatingService(
            null, null, null, null
        );
    }

    @Test
    void shouldReturnEmptyListWhenUserIdIsNull() {

        List<?> ratings = ratingService.getUserRatings(null);

        assertTrue(ratings.isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenMovieIdIsNull() {

        List<?> ratings = ratingService.getMovieRatings(null);

        assertTrue(ratings.isEmpty());
    }

    @Test
    void shouldReturnNullWhenUserIdIsNull() {

        assertNull(
            ratingService.getUserRatingForMovie(null, 1L)
        );
    }

    @Test
    void shouldReturnNullWhenMovieIdIsNull() {

        assertNull(
            ratingService.getUserRatingForMovie(1L, null)
        );
    }

    @Test
    void shouldReturnFalseWhenDeletingWithNullIds() {

        assertFalse(ratingService.deleteRating(null, 1L));

        assertFalse(ratingService.deleteRating(1L, null));
    }

}
