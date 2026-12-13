package br.com.cinematch.service;

import java.util.Comparator;
import java.util.List;

import br.com.cinematch.dto.RecommendationResponseDTO;
import br.com.cinematch.dto.tmdb.TmdbGenreResponse;
import br.com.cinematch.dto.tmdb.TmdbMovieResult;
import br.com.cinematch.dto.tmdb.TmdbSearchResponse;
import br.com.cinematch.model.MediaType;
import br.com.cinematch.model.Rating;
import br.com.cinematch.model.UserPreference;
import br.com.cinematch.model.WatchlistItem;

import org.springframework.stereotype.Service;

@Service
public class RecommendationService {

    private final TmdbService tmdbService;
    private final UserPreferenceService userPreferenceService;
    private final RatingService ratingService;
    private final WatchlistItemService watchlistItemService;


    
    private RecommendationResponseDTO convertToRecommendation(
            TmdbMovieResult content, MediaType mediaType) {

        String title = mediaType == MediaType.MOVIE
                ? content.title()
                : content.name();

        String releaseDate = mediaType == MediaType.MOVIE
                ? content.releaseDate()
                : content.firstAirDate();

        String posterUrl = content.posterPath() != null
        ? "https://image.tmdb.org/t/p/w500" + content.posterPath()
        : null;

        return new RecommendationResponseDTO(
                content.id(),
                title,
                content.overview(),
                posterUrl,
                releaseDate,
                content.genreIds(),
                content.voteAverage(),
                mediaType,
                0.0
        );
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
                                RatingService ratingService, WatchlistItemService watchlistItemService){
        this.tmdbService = tmdbService;
        this.userPreferenceService = userPreferenceService;
        this.ratingService = ratingService;
        this.watchlistItemService = watchlistItemService;
    }

    public List<RecommendationResponseDTO> getRecommendations(List<RecommendationResponseDTO> movies,Long userId ){
        List<RecommendationResponseDTO> filteredMovies = filterWatchedOrRated(movies, userId);
        List<UserPreference> preferences = userPreferenceService.getUserPreferences(userId);
        return filteredMovies.stream()
        .map(m -> updateScore(m, calculateScore(m, preferences)))
        .sorted(Comparator
        .comparingDouble(RecommendationResponseDTO::recommendationScore)
        .reversed())
        .toList();

    }
    public List<RecommendationResponseDTO>getCandidateMovies(Long userId,int page){
        List<UserPreference> preferences = userPreferenceService.getUserPreferences(userId);
        TmdbGenreResponse movieGenres = tmdbService.getGenres(MediaType.MOVIE);

        List<Integer> userGenreIds = preferences.stream()
            .filter(p -> p.getPreferenceWeight() > 0)
            .map(p->p.getTmdbGenreId())
            .toList();

        List<Integer> genreIds = movieGenres.genres().stream()
            .filter(genre -> userGenreIds.contains(genre.id()))
            .map(genre -> genre.id())
            .toList();

        TmdbSearchResponse search = tmdbService.discoverMovies(genreIds, page);
        List<TmdbMovieResult> movies = search.results();

        return movies.stream().map(m->convertToRecommendation(m, MediaType.MOVIE)).toList();
    }
    
    public List<RecommendationResponseDTO> getCandidateSeries(Long userId,int page) {

        List<UserPreference> preferences = userPreferenceService.getUserPreferences(userId);
        TmdbGenreResponse tvGenres = tmdbService.getGenres(MediaType.SERIES);

        List<Integer> userGenreIds = preferences.stream()
            .filter(p -> p.getPreferenceWeight() > 0)
            .map(p->p.getTmdbGenreId())
            .toList();

        List<Integer> genreIds = tvGenres.genres().stream()
            .filter(genre -> userGenreIds.contains(genre.id()))
            .map(genre -> genre.id())
            .toList();

        TmdbSearchResponse search = tmdbService.discoverSeries(genreIds, page);

        List<TmdbMovieResult> series = search.results();

        return series.stream().map(s -> convertToRecommendation(s, MediaType.SERIES)).toList();
    }

    public Double calculateScore(RecommendationResponseDTO movie,List<UserPreference> preferences){
        Double totalWeightPreferencesScore = preferences.stream().filter(p->movie.genreIds().contains(p.getTmdbGenreId()))
        .mapToDouble(p->p.getPreferenceWeight()).average().orElse(0.0);

        Double ratingScore = movie.voteAverage() == null
        ? 0.0
        : movie.voteAverage() * 10;
        
        return 0.8*totalWeightPreferencesScore+0.2*ratingScore;


    }

    public List<RecommendationResponseDTO> filterWatchedOrRated(
        List<RecommendationResponseDTO> candidates, Long userId) {

    List<Rating> ratings = ratingService.getUserRatings(userId);

    List<WatchlistItem> watchlist = watchlistItemService.getUserWatchlist(userId);

    return candidates.stream()
            .filter(candidate -> {

                boolean alreadyRated = ratings.stream()
                        .anyMatch(rating ->
                        candidate.tmdbId().equals(
                        rating.getMovie().getTmdbId())
                        && candidate.mediaType()
                        == rating.getMovie().getType());

                boolean alreadyWatched = watchlist.stream()
                        .anyMatch(item ->
                        item.isWatched()
                        && candidate.tmdbId().equals(
                        item.getMovie().getTmdbId())
                        && candidate.mediaType()
                        == item.getMovie().getType());

                return !alreadyRated && !alreadyWatched;
            })
            .toList();
    }
    //public List<movieResponseDTO>rankRecommendations(){}
    //public List<movieResponseDTO>filterWatchedOrRated(){}
}
