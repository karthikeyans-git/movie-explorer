package com.movieexplorer.movieexplorerapi.service;

import com.movieexplorer.movieexplorerapi.dto.WatchlistItemDTO;
import com.movieexplorer.movieexplorerapi.dto.WatchlistRequestDTO;
import com.movieexplorer.movieexplorerapi.dto.WatchlistStatusDTO;
import com.movieexplorer.movieexplorerapi.entity.User;
import com.movieexplorer.movieexplorerapi.entity.WatchlistItem;
import com.movieexplorer.movieexplorerapi.repository.WatchlistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class WatchlistService {
    private final WatchlistRepository watchlistRepository;
    private final AuthService authService;

    public WatchlistService(WatchlistRepository watchlistRepository, AuthService authService) {
        this.watchlistRepository = watchlistRepository;
        this.authService = authService;
    }

    public WatchlistItemDTO convertToDTO(WatchlistItem item) {
        return new WatchlistItemDTO(
                item.getId(),
                item.getTmdbId(),
                item.getTitle(),
                item.getOverview(),
                item.getPosterPath(),
                item.getBackdropPath(),
                item.getReleaseDate(),
                item.getRating(),
                item.getLanguage(),
                item.isWatched(),
                item.getAddedAt()
        );
    }

    public List<WatchlistItemDTO> getWatchlist(String username) {
        User user = authService.getUserByUsername(username);
        List<WatchlistItem> items = watchlistRepository.findByUserIdOrderByAddedAtDesc(user.getId());
        List<WatchlistItemDTO> result = new ArrayList<>();

        for (WatchlistItem item : items) {
            result.add(convertToDTO(item));
        }

        return result;
    }

    public WatchlistStatusDTO getStatus(String username, long tmdbId) {
        User user = authService.getUserByUsername(username);
        Optional<WatchlistItem> item = watchlistRepository.findByUserIdAndTmdbId(user.getId(), tmdbId);
        if (item.isEmpty()) {
            return new WatchlistStatusDTO(false, false);
        }

        return new WatchlistStatusDTO(true, item.get().isWatched());
    }

    public WatchlistItemDTO addToWatchlist(String username, WatchlistRequestDTO request) {
        User user = authService.getUserByUsername(username);
        Optional<WatchlistItem> existing = watchlistRepository.findByUserIdAndTmdbId(user.getId(), request.getTmdbId());

        if (existing.isPresent()) {
            return convertToDTO(existing.get());
        }

        WatchlistItem item = new WatchlistItem(
                user,
                request.getTmdbId(),
                request.getTitle(),
                request.getOverview(),
                request.getPosterPath(),
                request.getBackdropPath(),
                request.getReleaseDate(),
                request.getRating(),
                request.getLanguage(),
                request.isWatched()
        );
        WatchlistItem saved = watchlistRepository.save(item);

        return convertToDTO(saved);
    }

    public WatchlistItemDTO updateWatchedStatus(String username, long tmdbId, boolean watched) {
        User user = authService.getUserByUsername(username);
        WatchlistItem item = watchlistRepository.findByUserIdAndTmdbId(user.getId(), tmdbId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie is not in your watchlist"));

        item.setWatched(watched);
        WatchlistItem updated = watchlistRepository.save(item);

        return convertToDTO(updated);
    }

    @Transactional
    public void removeFromWatchlist(String username, long tmdbId) {
        User user = authService.getUserByUsername(username);
        if (!watchlistRepository.existsByUserIdAndTmdbId(user.getId(), tmdbId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie is not in your watchlist");
        }

        watchlistRepository.deleteByUserIdAndTmdbId(user.getId(), tmdbId);
    }
}
