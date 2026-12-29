package com.movieexplorer.movieexplorerapi.service;

import com.movieexplorer.movieexplorerapi.dto.MovieDTO;
import com.movieexplorer.movieexplorerapi.dto.MoviePageResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class TmdbServiceTest {

    private final JsonMapper jsonMapper = JsonMapper.shared();

    @Mock
    private RestClient restClient;

    @Test
    void convertToMovieDTOHandlesMissingOptionalFields() {
        TmdbService service = new TmdbService(restClient, "demo-key");
        String json = """
                {
                  "id": 27205,
                  "title": "Inception",
                  "overview": null,
                  "poster_path": null,
                  "vote_average": 8.4,
                  "original_language": "en"
                }
                """;
        JsonNode node = jsonMapper.readTree(json);

        MovieDTO dto = service.convertToMovieDTO(node);

        assertEquals(27205L, dto.getId());
        assertEquals("Inception", dto.getTitle());
        assertEquals("", dto.getOverview());
        assertEquals("", dto.getPosterPath());
        assertEquals("", dto.getReleaseDate());
        assertEquals(8.4, dto.getRating());
        assertEquals("en", dto.getLanguage());
    }

    @Test
    void convertToMoviePageResponseDTOMapsResults() {
        TmdbService service = new TmdbService(restClient, "demo-key");
        String json = """
                {
                  "page": 2,
                  "total_pages": 10,
                  "total_results": 200,
                  "results": [
                    {
                      "id": 157336,
                      "title": "Interstellar",
                      "overview": "Space exploration",
                      "release_date": "2014-11-05",
                      "poster_path": "/poster.jpg",
                      "backdrop_path": "/backdrop.jpg",
                      "vote_average": 8.6,
                      "original_language": "en"
                    }
                  ]
                }
                """;
        JsonNode node = jsonMapper.readTree(json);

        MoviePageResponseDTO response = service.convertToMoviePageResponseDTO(node);

        assertEquals(2L, response.getPage());
        assertEquals(10L, response.getTotalPages());
        assertEquals(200L, response.getTotalResults());
        assertEquals(1, response.getResults().size());
        assertEquals("Interstellar", response.getResults().get(0).getTitle());
    }

    @Test
    void missingApiKeyThrowsServiceUnavailable() {
        TmdbService service = new TmdbService(restClient, "");

        assertThrows(ResponseStatusException.class, () -> service.getTrendingMovies(1));
    }
}
