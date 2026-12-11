package br.com.cinematch.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.cinematch.dto.RecommendationResponseDTO;
import br.com.cinematch.model.Movie;
import br.com.cinematch.model.User;
import br.com.cinematch.model.WatchlistItem;
import br.com.cinematch.repository.MovieRepository;
import br.com.cinematch.repository.UserRepository;
import br.com.cinematch.repository.WatchlistItemRepository;

@Service 
public class WatchlistItemService {
    private final WatchlistItemRepository repository;
    private final UserRepository userRepository;
    private final MovieService movieService;

    public WatchlistItemService(
            WatchlistItemRepository repository,
            UserRepository userRepository,
            MovieService movieService) {

        this.repository = repository;
        this.userRepository = userRepository;
        this.movieService = movieService;
    }

    public boolean addToWatchlist(
            Long userId,
            RecommendationResponseDTO content) {

        if (userId == null || content == null) {
            return false;
        }

        Optional<User> user = userRepository.findById(userId);

        if (user.isEmpty()) {
            return false;
        }

        // Find the content or save it if it doesn't exist.
        Movie movie = movieService.getOrCreateMovie(content);

        if (movie == null) {
            return false;
        }

        // Avoid adding the same content twice.
        if (repository.existsByUserIdAndMovieId(
                userId, movie.getId())) {
            return false;
        }

        WatchlistItem item = new WatchlistItem();

        item.setUser(user.get());
        item.setMovie(movie);
        item.setAddedAt(LocalDateTime.now());
        item.setWatched(false);

        repository.save(item);

        return true;
    }
    
    public List<WatchlistItem> getUserWatchlist(Long userId) {

        if (userId == null) {
            return new ArrayList<>();
        }

        return repository.findByUserId(userId);
    }

    public boolean markAsWatched(Long userId, Long movieId) {

        if (userId == null || movieId == null) {
            return false;
        }

        Optional<WatchlistItem> item =
                repository.findByUserIdAndMovieId(userId, movieId);

        if (item.isPresent()) {
            WatchlistItem watchlistItem = item.get();

            watchlistItem.setWatched(true);

            repository.save(watchlistItem);

            return true;
        }

        System.out.println("Watchlist item not found");
        return false;
    }

    public boolean removeFromWatchlist(Long userId, Long movieId) {

        if (userId == null || movieId == null) {
            return false;
        }

        Optional<WatchlistItem> item =
                repository.findByUserIdAndMovieId(userId, movieId);

        if (item.isPresent()) {
            repository.delete(item.get());

            System.out.println("Movie removed from watchlist");
            return true;
        }

        System.out.println("Watchlist item not found");
        return false;
    }
}
