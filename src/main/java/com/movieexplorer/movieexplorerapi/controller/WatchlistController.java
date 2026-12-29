package com.movieexplorer.movieexplorerapi.controller;

import com.movieexplorer.movieexplorerapi.dto.WatchlistItemDTO;
import com.movieexplorer.movieexplorerapi.dto.WatchlistRequestDTO;
import com.movieexplorer.movieexplorerapi.dto.WatchlistStatusDTO;
import com.movieexplorer.movieexplorerapi.service.WatchlistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {
    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @GetMapping
    public List<WatchlistItemDTO> getWatchlist(Principal principal) {
        return watchlistService.getWatchlist(principal.getName());
    }

    @GetMapping("/check/{tmdbId}")
    public WatchlistStatusDTO checkWatchlist(Principal principal, @PathVariable("tmdbId") long tmdbId) {
        return watchlistService.getStatus(principal.getName(), tmdbId);
    }

    @PostMapping
    public ResponseEntity<WatchlistItemDTO> addToWatchlist(
            Principal principal,
            @Valid @RequestBody WatchlistRequestDTO request) {
        WatchlistItemDTO item = watchlistService.addToWatchlist(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    @PatchMapping("/{tmdbId}")
    public WatchlistItemDTO updateWatchedStatus(
            Principal principal,
            @PathVariable("tmdbId") long tmdbId,
            @RequestParam("watched") boolean watched) {
        return watchlistService.updateWatchedStatus(principal.getName(), tmdbId, watched);
    }

    @DeleteMapping("/{tmdbId}")
    public ResponseEntity<Void> removeFromWatchlist(Principal principal, @PathVariable("tmdbId") long tmdbId) {
        watchlistService.removeFromWatchlist(principal.getName(), tmdbId);
        return ResponseEntity.noContent().build();
    }
}
