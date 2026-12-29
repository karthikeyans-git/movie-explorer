package com.movieexplorer.movieexplorerapi.service;

import com.movieexplorer.movieexplorerapi.dto.CastDTO;
import com.movieexplorer.movieexplorerapi.dto.GenreDTO;
import com.movieexplorer.movieexplorerapi.dto.MovieComparisonDTO;
import com.movieexplorer.movieexplorerapi.dto.MovieDetailDTO;
import com.movieexplorer.movieexplorerapi.entity.MovieReview;
import com.movieexplorer.movieexplorerapi.entity.User;
import com.movieexplorer.movieexplorerapi.repository.MovieReviewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompareServiceTest {

    @Mock
    private TmdbService tmdbService;

    @Mock
    private MovieReviewRepository reviewRepository;

    @InjectMocks
    private CompareService compareService;

    @Test
    void compareMoviesCalculatesSharedGenresCastAndCommunityRatings() {
        GenreDTO sciFi = new GenreDTO(878L, "Science Fiction");
        GenreDTO action = new GenreDTO(28L, "Action");
        GenreDTO drama = new GenreDTO(18L, "Drama");

        CastDTO dicaprio = new CastDTO(6193L, "Leonardo DiCaprio", "Cobb", "/leo.jpg");
        CastDTO hardy = new CastDTO(2524L, "Tom Hardy", "Eames", "/tom.jpg");
        CastDTO mcconaughey = new CastDTO(10297L, "Matthew McConaughey", "Cooper", "/mat.jpg");

        MovieDetailDTO inception = new MovieDetailDTO(
                27205L, "Inception", "Your mind is the scene of the crime", "Dream heist",
                "/inc.jpg", "/inc_bg.jpg", "2010-07-16", 8.4, 35000, 148, "en", "Released",
                List.of(sciFi, action), List.of(dicaprio, hardy), "Yo8"
        );
        MovieDetailDTO revenant = new MovieDetailDTO(
                281957L, "The Revenant", "Blood lost", "Survival story",
                "/rev.jpg", "/rev_bg.jpg", "2015-12-25", 7.6, 17000, 156, "en", "Released",
                List.of(action, drama), List.of(dicaprio, mcconaughey), "LoR"
        );

        User user = new User("karthik", "karthik@example.com", "hashed", "USER");
        MovieReview r1 = new MovieReview(user, 27205L, "Inception", 9, "Great");
        MovieReview r2 = new MovieReview(user, 27205L, "Inception", 8, "Mind-bending");

        when(tmdbService.getMovieDetails(27205L)).thenReturn(inception);
        when(tmdbService.getMovieDetails(281957L)).thenReturn(revenant);
        when(reviewRepository.findByTmdbIdOrderByCreatedAtDesc(27205L)).thenReturn(List.of(r1, r2));
        when(reviewRepository.findByTmdbIdOrderByCreatedAtDesc(281957L)).thenReturn(List.of());

        MovieComparisonDTO result = compareService.compareMovies(27205L, 281957L);

        assertEquals(List.of("Action"), result.getSharedGenres());
        assertEquals(1, result.getSharedCast().size());
        assertEquals("Leonardo DiCaprio", result.getSharedCast().get(0).getName());
        assertEquals(8.5, result.getFirstCommunityRating());
        assertEquals(2L, result.getFirstReviewCount());
        assertNull(result.getSecondCommunityRating());
        assertEquals("Inception", result.getHigherRatedTitle());
        assertEquals("The Revenant", result.getLongerMovieTitle());
        assertEquals(8, result.getRuntimeDifferenceMinutes());
        assertEquals("The Revenant", result.getNewerMovieTitle());
        assertTrue(result.getCompatibilityScore() > 0);
    }
}
