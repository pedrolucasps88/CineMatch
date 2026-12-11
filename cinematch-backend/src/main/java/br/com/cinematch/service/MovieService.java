package br.com.cinematch.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.cinematch.dto.RecommendationResponseDTO;
import br.com.cinematch.model.Movie;
import br.com.cinematch.repository.MovieRepository;

@Service
public class MovieService {
     private final MovieRepository repository;

    public MovieService(MovieRepository repository) {
        this.repository = repository;
    }

    public Movie getMovieById(Long id) {
        if (id == null) {
            return null;
        }

        Optional<Movie> movie = repository.findById(id);

        if (movie.isPresent()) {
            return movie.get();
        } else {
            System.out.println("Movie ID not found");
            return null;
        }
    }

    public Movie getMovieByTmdbId(Long tmdbId) {
        if (tmdbId == null) {
            return null;
        }

        Optional<Movie> movie = repository.findByTmdbId(tmdbId);

        if (movie.isPresent()) {
            return movie.get();
        } else {
            System.out.println("TMDB ID not found");
            return null;
        }
    }

    public List<Movie> getAllMovies() {
        return repository.findAll();
    }

    public List<Movie> searchMoviesByTitle(String title) {
        if (title == null || title.isBlank()) {
            return new ArrayList<>();
        }

        return repository.findByTitleContainingIgnoreCase(title.trim());
    }

    public Movie saveMovie(Movie movie) {
        if (movie == null) {
            return null;
        }

        return repository.save(movie);
    }

    public boolean deleteMovie(Long id) {
        if (id == null || !repository.existsById(id)) {
            System.out.println("Movie ID not found");
            return false;
        }

        repository.deleteById(id);
        System.out.println("Movie deleted");
        return true;
    }

    public Movie getOrCreateMovie(RecommendationResponseDTO content) {

        if (content == null || content.tmdbId() == null
                || content.mediaType() == null) {
            return null;
        }

        Optional<Movie> existingMovie = repository.findByTmdbIdAndType(
                content.tmdbId(),
                content.mediaType()
        );

        if (existingMovie.isPresent()) {
            return existingMovie.get();
        }

        Movie newMovie = new Movie();

        newMovie.setTmdbId(content.tmdbId());
        newMovie.setTitle(content.title());
        newMovie.setPlot(content.overview());
        newMovie.setPosterUrl(content.posterUrl());
        newMovie.setVoteAverage(content.voteAverage());
        newMovie.setType(content.mediaType());

        if (content.releaseDate() != null
                && content.releaseDate().length() >= 4) {
            newMovie.setYear(content.releaseDate().substring(0, 4));
        }

        return repository.save(newMovie);
    }

}
