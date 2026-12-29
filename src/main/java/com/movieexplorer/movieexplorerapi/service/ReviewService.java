package com.movieexplorer.movieexplorerapi.service;

import com.movieexplorer.movieexplorerapi.dto.ReviewRequestDTO;
import com.movieexplorer.movieexplorerapi.dto.ReviewResponseDTO;
import com.movieexplorer.movieexplorerapi.entity.MovieReview;
import com.movieexplorer.movieexplorerapi.entity.User;
import com.movieexplorer.movieexplorerapi.repository.MovieReviewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {
    private final MovieReviewRepository reviewRepository;
    private final AuthService authService;

    public ReviewService(MovieReviewRepository reviewRepository, AuthService authService) {
        this.reviewRepository = reviewRepository;
        this.authService = authService;
    }

    public ReviewResponseDTO convertToDTO(MovieReview review) {
        return new ReviewResponseDTO(
                review.getId(),
                review.getTmdbId(),
                review.getMovieTitle(),
                review.getUser().getId(),
                review.getUser().getUsername(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }

    public List<ReviewResponseDTO> getReviewsForMovie(long tmdbId) {
        List<MovieReview> reviews = reviewRepository.findByTmdbIdOrderByCreatedAtDesc(tmdbId);
        List<ReviewResponseDTO> result = new ArrayList<>();

        for (MovieReview review : reviews) {
            result.add(convertToDTO(review));
        }

        return result;
    }

    public List<ReviewResponseDTO> getMyReviews(String username) {
        User user = authService.getUserByUsername(username);
        List<MovieReview> reviews = reviewRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        List<ReviewResponseDTO> result = new ArrayList<>();

        for (MovieReview review : reviews) {
            result.add(convertToDTO(review));
        }

        return result;
    }

    public ReviewResponseDTO saveOrUpdateReview(String username, ReviewRequestDTO request) {
        User user = authService.getUserByUsername(username);
        Optional<MovieReview> existing = reviewRepository.findByUserIdAndTmdbId(user.getId(), request.getTmdbId());

        MovieReview review;
        if (existing.isPresent()) {
            review = existing.get();
            review.setMovieTitle(request.getMovieTitle().trim());
            review.setRating(request.getRating());
            review.setComment(request.getComment().trim());
        } else {
            review = new MovieReview(
                    user,
                    request.getTmdbId(),
                    request.getMovieTitle().trim(),
                    request.getRating(),
                    request.getComment().trim()
            );
        }

        MovieReview saved = reviewRepository.save(review);

        return convertToDTO(saved);
    }

    public void deleteReview(String username, long reviewId) {
        User user = authService.getUserByUsername(username);
        MovieReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));

        if (review.getUser().getId() != user.getId()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own reviews");
        }

        reviewRepository.delete(review);
    }
}
