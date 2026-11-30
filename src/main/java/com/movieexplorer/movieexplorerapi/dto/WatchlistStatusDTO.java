package com.movieexplorer.movieexplorerapi.dto;

public class WatchlistStatusDTO {
    private boolean saved;
    private boolean watched;

    public WatchlistStatusDTO() {
    }

    public WatchlistStatusDTO(boolean saved, boolean watched) {
        this.saved = saved;
        this.watched = watched;
    }

    public boolean isSaved() {
        return saved;
    }

    public void setSaved(boolean saved) {
        this.saved = saved;
    }

    public boolean isWatched() {
        return watched;
    }

    public void setWatched(boolean watched) {
        this.watched = watched;
    }
}
