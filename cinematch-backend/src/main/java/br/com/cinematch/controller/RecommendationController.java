package br.com.cinematch.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.cinematch.dto.RecommendationResponseDTO;
import br.com.cinematch.service.RecommendationService;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }


    @GetMapping("/movies/{userId}")
    public ResponseEntity<List<RecommendationResponseDTO>> getMoviesRecommendation(
        @PathVariable Long userId, @RequestParam(defaultValue = "1") int page){

        return ResponseEntity.ok(recommendationService.getRecommendations(recommendationService.getCandidateMovies(userId,page), userId));
    }

    @GetMapping("/series/{userId}")
    public ResponseEntity<List<RecommendationResponseDTO>> getSeriesRecommendation(
        @PathVariable Long userId,@RequestParam(defaultValue = "1") int page){

        return ResponseEntity.ok(recommendationService.getRecommendations(recommendationService.getCandidateSeries(userId,page), userId));
    }

}