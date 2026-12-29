package com.movieexplorer.movieexplorerapi.controller;

import com.movieexplorer.movieexplorerapi.dto.GenreDTO;
import com.movieexplorer.movieexplorerapi.dto.MovieComparisonDTO;
import com.movieexplorer.movieexplorerapi.dto.MovieDetailDTO;
import com.movieexplorer.movieexplorerapi.dto.MoviePageResponseDTO;
import com.movieexplorer.movieexplorerapi.service.CompareService;
import com.movieexplorer.movieexplorerapi.service.TmdbService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    private final TmdbService tmdbService;
    private final CompareService compareService;

    public MovieController(TmdbService tmdbService, CompareService compareService) {
        this.tmdbService = tmdbService;
        this.compareService = compareService;
    }

    @GetMapping("/trending")
    public MoviePageResponseDTO trendingMovies(@RequestParam(value = "page", defaultValue = "1") long page) {
        validatePage(page);
        return tmdbService.getTrendingMovies(page);
    }

    @GetMapping("/top-rated")
    public MoviePageResponseDTO topRatedMovies(@RequestParam(value = "page", defaultValue = "1") long page) {
        validatePage(page);
        return tmdbService.getTopRatedMovies(page);
    }

    @GetMapping("/popular")
    public MoviePageResponseDTO popularMovies(@RequestParam(value = "page", defaultValue = "1") long page) {
        validatePage(page);
        return tmdbService.getPopularMovies(page);
    }

    @GetMapping("/search")
    public MoviePageResponseDTO searchMovie(
            @RequestParam(value = "query", required = true) String query,
            @RequestParam(value = "page", defaultValue = "1") long page) {
        if (query.isBlank() || page <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid query parameters or page number");
        }

        return tmdbService.searchMovie(query.trim(), page);
    }

    @GetMapping("/genres")
    public List<GenreDTO> movieGenres() {
        return tmdbService.getGenres();
    }

    @GetMapping("/discover")
    public MoviePageResponseDTO discoverByGenre(
            @RequestParam("genreId") long genreId,
            @RequestParam(value = "page", defaultValue = "1") long page) {
        if (genreId <= 0 || page <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid genre ID or page number");
        }

        return tmdbService.discoverByGenre(genreId, page);
    }

    @GetMapping("/compare")
    public MovieComparisonDTO compareMovies(
            @RequestParam("firstId") long firstId,
            @RequestParam("secondId") long secondId) {
        if (firstId <= 0 || secondId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Movie IDs must be greater than zero");
        }
        if (firstId == secondId) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please select two different movies to compare");
        }

        return compareService.compareMovies(firstId, secondId);
    }

    @GetMapping("/{id}")
    public MovieDetailDTO movieDetails(@PathVariable("id") long id) {
        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid movie ID");
        }

        return tmdbService.getMovieDetails(id);
    }

    private void validatePage(long page) {
        if (page <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page number must be greater than zero");
        }
    }
}
