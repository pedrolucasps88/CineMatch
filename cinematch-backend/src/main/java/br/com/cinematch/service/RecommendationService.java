package br.com.cinematch.service;

import java.util.Comparator;
import java.util.List;

import br.com.cinematch.dto.RecommendationResponseDTO;
import br.com.cinematch.dto.tmdb.TmdbMovieResult;
import br.com.cinematch.dto.tmdb.TmdbSearchResponse;
import br.com.cinematch.model.MediaType;
import br.com.cinematch.model.UserPreference;

import org.springframework.stereotype.Service;

@Service
public class RecommendationService {

    private final TmdbService tmdbService;
    private final UserPreferenceService userPreferenceService;

    private RecommendationResponseDTO convertToRecommendation(TmdbMovieResult movie
        ,MediaType mediaType) {
        return new RecommendationResponseDTO(movie.id(),movie.title(),movie.overview(),	
        movie.posterPath(),movie.releaseDate(),	movie.genreIds(),movie.voteAverage(),
        mediaType,0.0);
    }

    private RecommendationResponseDTO updateScore(
        RecommendationResponseDTO movie, Double score) {

    return new RecommendationResponseDTO(
        movie.tmdbId(),
        movie.title(),
        movie.overview(),
        movie.posterUrl(),
        movie.releaseDate(),
        movie.genreIds(),
        movie.voteAverage(),
        movie.mediaType(),
        score
    );
}

    public RecommendationService(TmdbService tmdbService,
                                UserPreferenceService userPreferenceService,
                                MovieService movieService){
        this.tmdbService = tmdbService;
        this.userPreferenceService = userPreferenceService;
    }

    public List<RecommendationResponseDTO> getRecommendations(List<RecommendationResponseDTO> movies,Long userId ){
        List<UserPreference> preferences = userPreferenceService.getUserPreferences(userId);
        return movies.stream()
        .map(m -> updateScore(m, calculateScore(m, preferences)))
        .sorted(Comparator
        .comparingDouble(RecommendationResponseDTO::recommendationScore)
        .reversed())
        .toList();

    }
    public List<RecommendationResponseDTO>getCandidateMovies(Long userId){
        List<UserPreference> preferences = userPreferenceService.getUserPreferences(userId);
        List<Integer> genreIds = preferences.stream().filter(p -> p.getPreferenceWeight() > 0).map(p->p.getTmdbGenreId()).toList();
        TmdbSearchResponse search = tmdbService.discoverMovies(genreIds, 1);
        List<TmdbMovieResult> movies = search.results();

        return movies.stream().map(m->convertToRecommendation(m, MediaType.MOVIE)).toList();
    }
    public Double calculateScore(RecommendationResponseDTO movie,List<UserPreference> preferences){
        Double totalWeightPreferencesScore = preferences.stream().filter(p->movie.genreIds().contains(p.getTmdbGenreId()))
        .mapToDouble(p->p.getPreferenceWeight()).average().orElse(0.0);

        Double ratingScore = movie.voteAverage() == null
        ? 0.0
        : movie.voteAverage() * 10;
        
        return 0.8*totalWeightPreferencesScore+0.2*ratingScore;


    }
    //public List<movieResponseDTO>rankRecommendations(){}
    //public List<movieResponseDTO>filterWatchedOrRated(){}
}
