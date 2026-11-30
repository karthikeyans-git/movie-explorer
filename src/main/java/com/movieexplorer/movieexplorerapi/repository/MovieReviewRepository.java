package com.movieexplorer.movieexplorerapi.repository;

import com.movieexplorer.movieexplorerapi.entity.MovieReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MovieReviewRepository extends JpaRepository<MovieReview, Long> {
    List<MovieReview> findByTmdbIdOrderByCreatedAtDesc(long tmdbId);

    List<MovieReview> findByUserIdOrderByCreatedAtDesc(long userId);

    Optional<MovieReview> findByUserIdAndTmdbId(long userId, long tmdbId);
}
