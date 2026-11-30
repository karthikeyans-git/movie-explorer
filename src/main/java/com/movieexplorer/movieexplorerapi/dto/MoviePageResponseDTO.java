package com.movieexplorer.movieexplorerapi.dto;

import java.util.List;

public class MoviePageResponseDTO {
    private long page;
    private long totalPages;
    private long totalResults;
    private List<MovieDTO> results;

    public MoviePageResponseDTO(long page, long totalPages, long totalResults, List<MovieDTO> results) {
        this.page = page;
        this.totalPages = totalPages;
        this.totalResults = totalResults;
        this.results = results;
    }

    public MoviePageResponseDTO() {
    }

    public void setPage(long page) {
        this.page = page;
    }

    public void setTotalPages(long totalPages) {
        this.totalPages = totalPages;
    }

    public void setTotalResults(long totalResults) {
        this.totalResults = totalResults;
    }

    public void setResults(List<MovieDTO> results) {
        this.results = results;
    }

    public long getPage() {
        return page;
    }

    public long getTotalPages() {
        return totalPages;
    }

    public long getTotalResults() {
        return totalResults;
    }

    public List<MovieDTO> getResults() {
        return results;
    }
}
