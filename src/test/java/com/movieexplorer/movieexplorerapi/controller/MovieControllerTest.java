package com.movieexplorer.movieexplorerapi.controller;

import com.movieexplorer.movieexplorerapi.dto.MovieComparisonDTO;
import com.movieexplorer.movieexplorerapi.dto.MovieDTO;
import com.movieexplorer.movieexplorerapi.dto.MovieDetailDTO;
import com.movieexplorer.movieexplorerapi.dto.MoviePageResponseDTO;
import com.movieexplorer.movieexplorerapi.exception.GlobalExceptionHandler;
import com.movieexplorer.movieexplorerapi.service.CompareService;
import com.movieexplorer.movieexplorerapi.service.TmdbService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MovieControllerTest {

    @Mock
    private TmdbService tmdbService;

    @Mock
    private CompareService compareService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MovieController controller = new MovieController(tmdbService, compareService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void trendingMoviesReturnsOk() throws Exception {
        MovieDTO movie = new MovieDTO(1L, "Dune", "Sci-fi", "/p.jpg", "/b.jpg", "2021-10-22", 8.0, "en");
        MoviePageResponseDTO pageResponse = new MoviePageResponseDTO(1, 5, 100, List.of(movie));
        when(tmdbService.getTrendingMovies(1)).thenReturn(pageResponse);

        mockMvc.perform(get("/api/movies/trending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.results[0].title").value("Dune"));
    }

    @Test
    void searchWithBlankQueryReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/movies/search").param("query", "   ").param("page", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void movieDetailsWithInvalidIdReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/movies/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void compareWithSameMovieIdReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/movies/compare").param("firstId", "10").param("secondId", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void compareMoviesReturnsOk() throws Exception {
        MovieDetailDTO first = new MovieDetailDTO(10L, "Inception", "", "", "", "", "2010-07-16",
                8.4, 30000, 148, "en", "Released", List.of(), List.of(), "");
        MovieDetailDTO second = new MovieDetailDTO(20L, "Interstellar", "", "", "", "", "2014-11-05",
                8.6, 32000, 169, "en", "Released", List.of(), List.of(), "");
        MovieComparisonDTO comparison = new MovieComparisonDTO(
                first, second, 9.0, 2, null, 0,
                List.of("Sci-Fi"), List.of(), 78, "Interstellar", "Interstellar", 21, "Interstellar",
                "Summary"
        );
        when(compareService.compareMovies(10L, 20L)).thenReturn(comparison);

        mockMvc.perform(get("/api/movies/compare").param("firstId", "10").param("secondId", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compatibilityScore").value(78))
                .andExpect(jsonPath("$.higherRatedTitle").value("Interstellar"));
    }
}
