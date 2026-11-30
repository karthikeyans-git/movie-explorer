package com.movieexplorer.movieexplorerapi.service;

import com.movieexplorer.movieexplorerapi.dto.CastDTO;
import com.movieexplorer.movieexplorerapi.dto.GenreDTO;
import com.movieexplorer.movieexplorerapi.dto.MovieDTO;
import com.movieexplorer.movieexplorerapi.dto.MovieDetailDTO;
import com.movieexplorer.movieexplorerapi.dto.MoviePageResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

@Service
public class TmdbService {
    private final RestClient tmdbRestClient;
    private final String apiKey;

    public TmdbService(
            RestClient tmdbRestClient,
            @Value("${tmdb.api-key:${TMDB_API_KEY:}}") String apiKey) {
        this.tmdbRestClient = tmdbRestClient;
        this.apiKey = apiKey;
    }

    public MovieDTO convertToMovieDTO(JsonNode movie) {
        long id = movie.path("id").asLong();
        String title = movie.path("title").asString("");
        String overview = movie.path("overview").asString("");
        String releaseDate = movie.path("release_date").asString("");
        String posterPath = movie.path("poster_path").asString("");
        String backdropPath = movie.path("backdrop_path").asString("");
        Double rating = movie.path("vote_average").asDouble(0.0);
        String language = movie.path("original_language").asString("");

        return new MovieDTO(id, title, overview, posterPath, backdropPath, releaseDate, rating, language);
    }

    public MoviePageResponseDTO convertToMoviePageResponseDTO(JsonNode movie) {
        if (movie == null) {
            return new MoviePageResponseDTO(1, 0, 0, new ArrayList<>());
        }

        List<MovieDTO> listMovies = new ArrayList<>();
        long page = movie.path("page").asLong(1);
        long totalPages = movie.path("total_pages").asLong(0);
        long totalResults = movie.path("total_results").asLong(0);
        JsonNode res = movie.path("results");

        if (res.isArray()) {
            for (JsonNode i : res) {
                MovieDTO movieDTO = convertToMovieDTO(i);
                listMovies.add(movieDTO);
            }
        }

        return new MoviePageResponseDTO(page, totalPages, totalResults, listMovies);
    }

    @Cacheable("trending")
    public MoviePageResponseDTO getTrendingMovies(long page) {
        ensureApiKeyConfigured();
        JsonNode js = tmdbRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/trending/movie/week")
                        .queryParam("page", page)
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .body(JsonNode.class);

        return convertToMoviePageResponseDTO(js);
    }

    @Cacheable("topRated")
    public MoviePageResponseDTO getTopRatedMovies(long page) {
        ensureApiKeyConfigured();
        JsonNode js = tmdbRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/top_rated")
                        .queryParam("page", page)
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .body(JsonNode.class);

        return convertToMoviePageResponseDTO(js);
    }

    @Cacheable("popular")
    public MoviePageResponseDTO getPopularMovies(long page) {
        ensureApiKeyConfigured();
        JsonNode js = tmdbRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/popular")
                        .queryParam("page", page)
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .body(JsonNode.class);

        return convertToMoviePageResponseDTO(js);
    }

    public MoviePageResponseDTO searchMovie(String query, long page) {
        ensureApiKeyConfigured();
        JsonNode js = tmdbRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search/movie")
                        .queryParam("query", query)
                        .queryParam("page", page)
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .body(JsonNode.class);

        return convertToMoviePageResponseDTO(js);
    }

    @Cacheable("genres")
    public List<GenreDTO> getGenres() {
        ensureApiKeyConfigured();
        JsonNode js = tmdbRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/genre/movie/list")
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .body(JsonNode.class);

        List<GenreDTO> genres = new ArrayList<>();
        if (js != null && js.path("genres").isArray()) {
            for (JsonNode g : js.path("genres")) {
                genres.add(new GenreDTO(g.path("id").asLong(), g.path("name").asString("")));
            }
        }

        return genres;
    }

    public MoviePageResponseDTO discoverByGenre(long genreId, long page) {
        ensureApiKeyConfigured();
        JsonNode js = tmdbRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/discover/movie")
                        .queryParam("with_genres", genreId)
                        .queryParam("sort_by", "popularity.desc")
                        .queryParam("page", page)
                        .queryParam("api_key", apiKey)
                        .build())
                .retrieve()
                .body(JsonNode.class);

        return convertToMoviePageResponseDTO(js);
    }

    @Cacheable("movieDetails")
    public MovieDetailDTO getMovieDetails(long movieId) {
        ensureApiKeyConfigured();
        JsonNode js = tmdbRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/{id}")
                        .queryParam("append_to_response", "videos,credits")
                        .queryParam("api_key", apiKey)
                        .build(movieId))
                .retrieve()
                .body(JsonNode.class);

        if (js == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie details not found");
        }

        List<GenreDTO> genres = new ArrayList<>();
        if (js.path("genres").isArray()) {
            for (JsonNode g : js.path("genres")) {
                genres.add(new GenreDTO(g.path("id").asLong(), g.path("name").asString("")));
            }
        }

        List<CastDTO> cast = new ArrayList<>();
        JsonNode castArray = js.path("credits").path("cast");
        if (castArray.isArray()) {
            int limit = 8;
            for (JsonNode c : castArray) {
                if (cast.size() >= limit) {
                    break;
                }
                cast.add(new CastDTO(
                        c.path("id").asLong(),
                        c.path("name").asString(""),
                        c.path("character").asString(""),
                        c.path("profile_path").asString("")
                ));
            }
        }

        String trailerKey = extractTrailerKey(js.path("videos").path("results"));

        return new MovieDetailDTO(
                js.path("id").asLong(),
                js.path("title").asString(""),
                js.path("tagline").asString(""),
                js.path("overview").asString(""),
                js.path("poster_path").asString(""),
                js.path("backdrop_path").asString(""),
                js.path("release_date").asString(""),
                js.path("vote_average").asDouble(0.0),
                js.path("vote_count").asLong(0),
                js.path("runtime").asInt(0),
                js.path("original_language").asString(""),
                js.path("status").asString(""),
                genres,
                cast,
                trailerKey
        );
    }

    private String extractTrailerKey(JsonNode videos) {
        if (!videos.isArray()) {
            return "";
        }

        String fallbackKey = "";
        for (JsonNode video : videos) {
            String site = video.path("site").asString("");
            String type = video.path("type").asString("");
            String key = video.path("key").asString("");
            if ("YouTube".equalsIgnoreCase(site) && !key.isBlank()) {
                if ("Trailer".equalsIgnoreCase(type)) {
                    return key;
                }
                if (fallbackKey.isEmpty()) {
                    fallbackKey = key;
                }
            }
        }

        return fallbackKey;
    }

    private void ensureApiKeyConfigured() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "TMDB API key is not configured. Set the TMDB_API_KEY environment variable."
            );
        }
    }
}
