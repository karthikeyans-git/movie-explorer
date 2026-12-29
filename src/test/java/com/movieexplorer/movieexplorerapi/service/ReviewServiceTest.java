package com.movieexplorer.movieexplorerapi.service;

import com.movieexplorer.movieexplorerapi.dto.ReviewRequestDTO;
import com.movieexplorer.movieexplorerapi.dto.ReviewResponseDTO;
import com.movieexplorer.movieexplorerapi.entity.MovieReview;
import com.movieexplorer.movieexplorerapi.entity.User;
import com.movieexplorer.movieexplorerapi.repository.MovieReviewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private MovieReviewRepository reviewRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void saveOrUpdateUpdatesExistingReview() {
        User user = new User("karthik", "karthik@example.com", "hashed", "USER");
        user.setId(1L);
        MovieReview existing = new MovieReview(user, 27205L, "Inception", 7, "Old review");
        existing.setId(12L);

        ReviewRequestDTO request = new ReviewRequestDTO(27205L, "Inception", 9, "Masterpiece on rewatch");

        when(authService.getUserByUsername("karthik")).thenReturn(user);
        when(reviewRepository.findByUserIdAndTmdbId(1L, 27205L)).thenReturn(Optional.of(existing));
        when(reviewRepository.save(any(MovieReview.class))).thenAnswer(inv -> inv.getArgument(0));

        ReviewResponseDTO result = reviewService.saveOrUpdateReview("karthik", request);

        assertEquals(12L, result.getId());
        assertEquals(9, result.getRating());
        assertEquals("Masterpiece on rewatch", result.getComment());
    }

    @Test
    void deletingAnotherUsersReviewThrowsForbidden() {
        User currentUser = new User("karthik", "karthik@example.com", "hashed", "USER");
        currentUser.setId(1L);
        User otherUser = new User("alex", "alex@example.com", "hashed", "USER");
        otherUser.setId(2L);
        MovieReview review = new MovieReview(otherUser, 27205L, "Inception", 8, "Great movie");
        review.setId(99L);

        when(authService.getUserByUsername("karthik")).thenReturn(currentUser);
        when(reviewRepository.findById(99L)).thenReturn(Optional.of(review));

        assertThrows(ResponseStatusException.class, () -> reviewService.deleteReview("karthik", 99L));
    }
}
