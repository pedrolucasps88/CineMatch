package br.com.cinematch.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.cinematch.model.MediaType;
import br.com.cinematch.model.Movie;

public interface MovieRepository extends JpaRepository<Movie,Long>{
    Optional<Movie> findByTmdbId(Long tmdbId);
    Optional<Movie> findByTmdbIdAndType(Long tmdbId, MediaType type);
    boolean existsByTmdbId(Long tmdbId);
    List<Movie> findByTitleContainingIgnoreCase(String title);
}
