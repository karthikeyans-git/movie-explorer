package com.movieexplorer.movieexplorerapi.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReviewRequestDTO {
    @NotNull(message = "Movie ID is required")
    @Min(value = 1, message = "Movie ID must be positive")
    private Long tmdbId;

    @NotBlank(message = "Movie title is required")
    private String movieTitle;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 10, message = "Rating must be at most 10")
    private Integer rating;

    @NotBlank(message = "Review comment is required")
    @Size(min = 3, max = 1000, message = "Review comment must be between 3 and 1000 characters")
    private String comment;

    public ReviewRequestDTO() {
    }

    public ReviewRequestDTO(Long tmdbId, String movieTitle, Integer rating, String comment) {
        this.tmdbId = tmdbId;
        this.movieTitle = movieTitle;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getTmdbId() {
        return tmdbId;
    }

    public void setTmdbId(Long tmdbId) {
        this.tmdbId = tmdbId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
