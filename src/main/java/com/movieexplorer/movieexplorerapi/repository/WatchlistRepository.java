package com.movieexplorer.movieexplorerapi.repository;

import com.movieexplorer.movieexplorerapi.entity.WatchlistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WatchlistRepository extends JpaRepository<WatchlistItem, Long> {
    List<WatchlistItem> findByUserIdOrderByAddedAtDesc(long userId);

    Optional<WatchlistItem> findByUserIdAndTmdbId(long userId, long tmdbId);

    boolean existsByUserIdAndTmdbId(long userId, long tmdbId);

    void deleteByUserIdAndTmdbId(long userId, long tmdbId);
}
