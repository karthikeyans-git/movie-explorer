package com.movieexplorer.movieexplorerapi.service;

import com.movieexplorer.movieexplorerapi.dto.CastDTO;
import com.movieexplorer.movieexplorerapi.dto.GenreDTO;
import com.movieexplorer.movieexplorerapi.dto.MovieComparisonDTO;
import com.movieexplorer.movieexplorerapi.dto.MovieDetailDTO;
import com.movieexplorer.movieexplorerapi.entity.MovieReview;
import com.movieexplorer.movieexplorerapi.repository.MovieReviewRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CompareService {
    private final TmdbService tmdbService;
    private final MovieReviewRepository reviewRepository;

    public CompareService(TmdbService tmdbService, MovieReviewRepository reviewRepository) {
        this.tmdbService = tmdbService;
        this.reviewRepository = reviewRepository;
    }

    public MovieComparisonDTO compareMovies(long firstId, long secondId) {
        MovieDetailDTO first = tmdbService.getMovieDetails(firstId);
        MovieDetailDTO second = tmdbService.getMovieDetails(secondId);

        List<MovieReview> firstReviews = reviewRepository.findByTmdbIdOrderByCreatedAtDesc(firstId);
        List<MovieReview> secondReviews = reviewRepository.findByTmdbIdOrderByCreatedAtDesc(secondId);

        Double firstCommunityRating = calculateAverageRating(firstReviews);
        Double secondCommunityRating = calculateAverageRating(secondReviews);

        List<String> sharedGenres = findSharedGenres(first.getGenres(), second.getGenres());
        List<CastDTO> sharedCast = findSharedCast(first.getCast(), second.getCast());

        int compatibilityScore = calculateCompatibilityScore(first, second, sharedGenres, sharedCast);
        String higherRatedTitle = resolveHigherRatedTitle(first, second);
        String longerMovieTitle = resolveLongerMovieTitle(first, second);
        int runtimeDifference = Math.abs(first.getRuntime() - second.getRuntime());
        String newerMovieTitle = resolveNewerMovieTitle(first, second);
        String summary = buildSummary(
                first,
                second,
                higherRatedTitle,
                longerMovieTitle,
                runtimeDifference,
                sharedGenres,
                compatibilityScore
        );

        return new MovieComparisonDTO(
                first,
                second,
                firstCommunityRating,
                firstReviews.size(),
                secondCommunityRating,
                secondReviews.size(),
                sharedGenres,
                sharedCast,
                compatibilityScore,
                higherRatedTitle,
                longerMovieTitle,
                runtimeDifference,
                newerMovieTitle,
                summary
        );
    }

    private Double calculateAverageRating(List<MovieReview> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return null;
        }

        double total = 0.0;
        for (MovieReview review : reviews) {
            total += review.getRating();
        }

        double avg = total / reviews.size();
        return Math.round(avg * 10.0) / 10.0;
    }

    private List<String> findSharedGenres(List<GenreDTO> firstGenres, List<GenreDTO> secondGenres) {
        List<String> shared = new ArrayList<>();
        if (firstGenres == null || secondGenres == null) {
            return shared;
        }

        Set<Long> secondIds = new HashSet<>();
        for (GenreDTO genre : secondGenres) {
            secondIds.add(genre.getId());
        }

        for (GenreDTO genre : firstGenres) {
            if (secondIds.contains(genre.getId())) {
                shared.add(genre.getName());
            }
        }

        return shared;
    }

    private List<CastDTO> findSharedCast(List<CastDTO> firstCast, List<CastDTO> secondCast) {
        List<CastDTO> shared = new ArrayList<>();
        if (firstCast == null || secondCast == null) {
            return shared;
        }

        Set<Long> secondActorIds = new HashSet<>();
        for (CastDTO actor : secondCast) {
            secondActorIds.add(actor.getId());
        }

        for (CastDTO actor : firstCast) {
            if (secondActorIds.contains(actor.getId())) {
                shared.add(actor);
            }
        }

        return shared;
    }

    private int calculateCompatibilityScore(
            MovieDetailDTO first,
            MovieDetailDTO second,
            List<String> sharedGenres,
            List<CastDTO> sharedCast) {
        int score = 0;

        int firstGenreCount = first.getGenres() != null ? first.getGenres().size() : 0;
        int secondGenreCount = second.getGenres() != null ? second.getGenres().size() : 0;
        int unionGenres = firstGenreCount + secondGenreCount - sharedGenres.size();
        if (unionGenres > 0) {
            score += (int) Math.round(((double) sharedGenres.size() / unionGenres) * 60.0);
        }

        double firstRating = first.getRating() != null ? first.getRating() : 0.0;
        double secondRating = second.getRating() != null ? second.getRating() : 0.0;
        double ratingDiff = Math.abs(firstRating - secondRating);
        score += (int) Math.max(0.0, Math.round(20.0 - (ratingDiff * 4.0)));

        if (first.getLanguage() != null && first.getLanguage().equalsIgnoreCase(second.getLanguage())) {
            score += 10;
        }

        if (!sharedCast.isEmpty()) {
            score += Math.min(10, sharedCast.size() * 5);
        }

        return Math.min(100, score);
    }

    private String resolveHigherRatedTitle(MovieDetailDTO first, MovieDetailDTO second) {
        double firstRating = first.getRating() != null ? first.getRating() : 0.0;
        double secondRating = second.getRating() != null ? second.getRating() : 0.0;

        if (Math.abs(firstRating - secondRating) < 0.05) {
            return "Tie";
        }
        if (firstRating > secondRating) {
            return first.getTitle();
        }
        return second.getTitle();
    }

    private String resolveLongerMovieTitle(MovieDetailDTO first, MovieDetailDTO second) {
        if (first.getRuntime() == second.getRuntime()) {
            return "Tie";
        }
        if (first.getRuntime() > second.getRuntime()) {
            return first.getTitle();
        }
        return second.getTitle();
    }

    private String resolveNewerMovieTitle(MovieDetailDTO first, MovieDetailDTO second) {
        String firstDate = first.getReleaseDate() != null ? first.getReleaseDate() : "";
        String secondDate = second.getReleaseDate() != null ? second.getReleaseDate() : "";

        if (firstDate.isBlank() || secondDate.isBlank()) {
            return "N/A";
        }
        int cmp = firstDate.compareTo(secondDate);
        if (cmp == 0) {
            return "Same Year";
        }
        if (cmp > 0) {
            return first.getTitle();
        }
        return second.getTitle();
    }

    private String buildSummary(
            MovieDetailDTO first,
            MovieDetailDTO second,
            String higherRatedTitle,
            String longerMovieTitle,
            int runtimeDiff,
            List<String> sharedGenres,
            int compatibilityScore) {
        String ratingPart;
        if ("Tie".equals(higherRatedTitle)) {
            ratingPart = first.getTitle() + " and " + second.getTitle() + " are tied on TMDB rating";
        } else {
            ratingPart = higherRatedTitle + " leads on TMDB rating";
        }

        String runtimePart;
        if ("Tie".equals(longerMovieTitle) || runtimeDiff == 0) {
            runtimePart = "both have the same runtime";
        } else {
            runtimePart = longerMovieTitle + " runs " + runtimeDiff + " min longer";
        }

        String genrePart;
        if (sharedGenres.isEmpty()) {
            genrePart = "they span different genres";
        } else {
            genrePart = "they share " + sharedGenres.size() + " genre(s): " + String.join(", ", sharedGenres);
        }

        return ratingPart + ", " + runtimePart + ", and " + genrePart + " (" + compatibilityScore + "% match).";
    }
}
