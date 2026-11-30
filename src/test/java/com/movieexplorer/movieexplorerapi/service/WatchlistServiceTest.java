package com.movieexplorer.movieexplorerapi.service;

import com.movieexplorer.movieexplorerapi.dto.WatchlistItemDTO;
import com.movieexplorer.movieexplorerapi.dto.WatchlistRequestDTO;
import com.movieexplorer.movieexplorerapi.entity.User;
import com.movieexplorer.movieexplorerapi.entity.WatchlistItem;
import com.movieexplorer.movieexplorerapi.repository.WatchlistRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WatchlistServiceTest {

    @Mock
    private WatchlistRepository watchlistRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private WatchlistService watchlistService;

    @Test
    void addToWatchlistSavesNewMovie() {
        User user = new User("karthik", "karthik@example.com", "hashed", "USER");
        user.setId(1L);

        WatchlistRequestDTO request = new WatchlistRequestDTO(
                550L,
                "Fight Club",
                "Insomniac office worker",
                "/poster.jpg",
                "/backdrop.jpg",
                "1999-10-15",
                8.4,
                "en",
                false
        );

        WatchlistItem saved = new WatchlistItem(
                user,
                550L,
                "Fight Club",
                "Insomniac office worker",
                "/poster.jpg",
                "/backdrop.jpg",
                "1999-10-15",
                8.4,
                "en",
                false
        );
        saved.setId(10L);

        when(authService.getUserByUsername("karthik")).thenReturn(user);
        when(watchlistRepository.findByUserIdAndTmdbId(1L, 550L)).thenReturn(Optional.empty());
        when(watchlistRepository.save(any(WatchlistItem.class))).thenReturn(saved);

        WatchlistItemDTO result = watchlistService.addToWatchlist("karthik", request);

        assertEquals(10L, result.getId());
        assertEquals(550L, result.getTmdbId());
        assertEquals("Fight Club", result.getTitle());
    }

    @Test
    void updateWatchedStatusPersistsChange() {
        User user = new User("karthik", "karthik@example.com", "hashed", "USER");
        user.setId(1L);
        WatchlistItem item = new WatchlistItem(user, 550L, "Fight Club", "", "", "", "", 8.4, "en", false);
        item.setId(10L);

        when(authService.getUserByUsername("karthik")).thenReturn(user);
        when(watchlistRepository.findByUserIdAndTmdbId(1L, 550L)).thenReturn(Optional.of(item));
        when(watchlistRepository.save(any(WatchlistItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        WatchlistItemDTO result = watchlistService.updateWatchedStatus("karthik", 550L, true);

        assertTrue(result.isWatched());
        verify(watchlistRepository).save(item);
    }

    @Test
    void removeMissingMovieThrowsNotFound() {
        User user = new User("karthik", "karthik@example.com", "hashed", "USER");
        user.setId(1L);

        when(authService.getUserByUsername("karthik")).thenReturn(user);
        when(watchlistRepository.existsByUserIdAndTmdbId(1L, 999L)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> watchlistService.removeFromWatchlist("karthik", 999L));
    }
}
