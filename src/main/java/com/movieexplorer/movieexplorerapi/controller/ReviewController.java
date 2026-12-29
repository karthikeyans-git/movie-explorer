package com.movieexplorer.movieexplorerapi.controller;

import com.movieexplorer.movieexplorerapi.dto.ReviewRequestDTO;
import com.movieexplorer.movieexplorerapi.dto.ReviewResponseDTO;
import com.movieexplorer.movieexplorerapi.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/movie/{tmdbId}")
    public List<ReviewResponseDTO> getMovieReviews(@PathVariable("tmdbId") long tmdbId) {
        return reviewService.getReviewsForMovie(tmdbId);
    }

    @GetMapping("/my")
    public List<ReviewResponseDTO> getMyReviews(Principal principal) {
        return reviewService.getMyReviews(principal.getName());
    }

    @PostMapping
    public ReviewResponseDTO saveOrUpdateReview(
            Principal principal,
            @Valid @RequestBody ReviewRequestDTO request) {
        return reviewService.saveOrUpdateReview(principal.getName(), request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(Principal principal, @PathVariable("id") long id) {
        reviewService.deleteReview(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
