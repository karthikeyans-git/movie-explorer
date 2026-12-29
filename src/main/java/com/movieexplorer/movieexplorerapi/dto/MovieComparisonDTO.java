package com.movieexplorer.movieexplorerapi.dto;

import java.util.List;

public class MovieComparisonDTO {
    private MovieDetailDTO firstMovie;
    private MovieDetailDTO secondMovie;
    private Double firstCommunityRating;
    private long firstReviewCount;
    private Double secondCommunityRating;
    private long secondReviewCount;
    private List<String> sharedGenres;
    private List<CastDTO> sharedCast;
    private int compatibilityScore;
    private String higherRatedTitle;
    private String longerMovieTitle;
    private int runtimeDifferenceMinutes;
    private String newerMovieTitle;
    private String comparisonSummary;

    public MovieComparisonDTO() {
    }

    public MovieComparisonDTO(MovieDetailDTO firstMovie, MovieDetailDTO secondMovie,
                              Double firstCommunityRating, long firstReviewCount,
                              Double secondCommunityRating, long secondReviewCount,
                              List<String> sharedGenres, List<CastDTO> sharedCast,
                              int compatibilityScore, String higherRatedTitle,
                              String longerMovieTitle, int runtimeDifferenceMinutes,
                              String newerMovieTitle, String comparisonSummary) {
        this.firstMovie = firstMovie;
        this.secondMovie = secondMovie;
        this.firstCommunityRating = firstCommunityRating;
        this.firstReviewCount = firstReviewCount;
        this.secondCommunityRating = secondCommunityRating;
        this.secondReviewCount = secondReviewCount;
        this.sharedGenres = sharedGenres;
        this.sharedCast = sharedCast;
        this.compatibilityScore = compatibilityScore;
        this.higherRatedTitle = higherRatedTitle;
        this.longerMovieTitle = longerMovieTitle;
        this.runtimeDifferenceMinutes = runtimeDifferenceMinutes;
        this.newerMovieTitle = newerMovieTitle;
        this.comparisonSummary = comparisonSummary;
    }

    public MovieDetailDTO getFirstMovie() {
        return firstMovie;
    }

    public void setFirstMovie(MovieDetailDTO firstMovie) {
        this.firstMovie = firstMovie;
    }

    public MovieDetailDTO getSecondMovie() {
        return secondMovie;
    }

    public void setSecondMovie(MovieDetailDTO secondMovie) {
        this.secondMovie = secondMovie;
    }

    public Double getFirstCommunityRating() {
        return firstCommunityRating;
    }

    public void setFirstCommunityRating(Double firstCommunityRating) {
        this.firstCommunityRating = firstCommunityRating;
    }

    public long getFirstReviewCount() {
        return firstReviewCount;
    }

    public void setFirstReviewCount(long firstReviewCount) {
        this.firstReviewCount = firstReviewCount;
    }

    public Double getSecondCommunityRating() {
        return secondCommunityRating;
    }

    public void setSecondCommunityRating(Double secondCommunityRating) {
        this.secondCommunityRating = secondCommunityRating;
    }

    public long getSecondReviewCount() {
        return secondReviewCount;
    }

    public void setSecondReviewCount(long secondReviewCount) {
        this.secondReviewCount = secondReviewCount;
    }

    public List<String> getSharedGenres() {
        return sharedGenres;
    }

    public void setSharedGenres(List<String> sharedGenres) {
        this.sharedGenres = sharedGenres;
    }

    public List<CastDTO> getSharedCast() {
        return sharedCast;
    }

    public void setSharedCast(List<CastDTO> sharedCast) {
        this.sharedCast = sharedCast;
    }

    public int getCompatibilityScore() {
        return compatibilityScore;
    }

    public void setCompatibilityScore(int compatibilityScore) {
        this.compatibilityScore = compatibilityScore;
    }

    public String getHigherRatedTitle() {
        return higherRatedTitle;
    }

    public void setHigherRatedTitle(String higherRatedTitle) {
        this.higherRatedTitle = higherRatedTitle;
    }

    public String getLongerMovieTitle() {
        return longerMovieTitle;
    }

    public void setLongerMovieTitle(String longerMovieTitle) {
        this.longerMovieTitle = longerMovieTitle;
    }

    public int getRuntimeDifferenceMinutes() {
        return runtimeDifferenceMinutes;
    }

    public void setRuntimeDifferenceMinutes(int runtimeDifferenceMinutes) {
        this.runtimeDifferenceMinutes = runtimeDifferenceMinutes;
    }

    public String getNewerMovieTitle() {
        return newerMovieTitle;
    }

    public void setNewerMovieTitle(String newerMovieTitle) {
        this.newerMovieTitle = newerMovieTitle;
    }

    public String getComparisonSummary() {
        return comparisonSummary;
    }

    public void setComparisonSummary(String comparisonSummary) {
        this.comparisonSummary = comparisonSummary;
    }
}
