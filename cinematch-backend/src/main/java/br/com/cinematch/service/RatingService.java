package br.com.cinematch.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.cinematch.dto.RecommendationResponseDTO;
import br.com.cinematch.model.Movie;
import br.com.cinematch.model.Rating;
import br.com.cinematch.model.RatingType;
import br.com.cinematch.model.User;
import br.com.cinematch.repository.RatingRepository;
import br.com.cinematch.repository.UserRepository;

@Service 
public class RatingService {
    private final RatingRepository repository;
    private final UserRepository userRepository;
    private final MovieService movieService;
    private final WatchlistItemService watchlistItemService;

    public RatingService(
            RatingRepository repository,
            UserRepository userRepository,
            MovieService movieService,
            WatchlistItemService watchlistItemService) {

        this.repository = repository;
        this.userRepository = userRepository;
        this.movieService = movieService;
        this.watchlistItemService = watchlistItemService;
    }

    public boolean rateContent(
            Long userId,
            RecommendationResponseDTO content,
            RatingType type) {

        if (userId == null || content == null || type == null) {
            return false;
        }

        Optional<User> user = userRepository.findById(userId);

        if (user.isEmpty()) {
            return false;
        }

        // Find the content in the database or save it.
        Movie movie = movieService.getOrCreateMovie(content);

        if (movie == null) {
            return false;
        }

        // Check whether this user has already rated this content.
        Optional<Rating> rating =
                repository.findByUserIdAndMovieId(userId, movie.getId());

        if (rating.isPresent()) {
            Rating existingRating = rating.get();
            existingRating.setType(type);
            existingRating.setCreatedAt(LocalDateTime.now());
            repository.save(existingRating);
        } else {
            Rating newRating = new Rating(
                    user.get(),
                    movie,
                    type
            );

            repository.save(newRating);
            if (type == RatingType.LIKE) {
                watchlistItemService.addToWatchlist(userId, content);
            }
        }

        return true;
    }

    public List<Rating> getUserRatings(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }

        return repository.findByUserId(userId);
    }

    public List<Rating> getMovieRatings(Long movieId) {
        if (movieId == null) {
            return new ArrayList<>();
        }

        return repository.findByMovieId(movieId);
    }

    public Rating getUserRatingForMovie(Long userId, Long movieId) {
        if (userId == null || movieId == null) {
            return null;
        }

        Optional<Rating> rating =
                repository.findByUserIdAndMovieId(userId, movieId);

        if (rating.isPresent()) {
            return rating.get();
        }

        return null;
    }

    public boolean deleteRating(Long userId, Long movieId) {
        if (userId == null || movieId == null) {
            return false;
        }

        Optional<Rating> rating =
                repository.findByUserIdAndMovieId(userId, movieId);

        if (rating.isPresent()) {
            repository.delete(rating.get());
            return true;
        }

        return false;
    }
    
}
