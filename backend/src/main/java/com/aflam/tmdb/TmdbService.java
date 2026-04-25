package com.aflam.tmdb;

import com.aflam.demo.DemoMovieData;
import com.aflam.tmdb.dto.MovieDetails;
import com.aflam.tmdb.dto.TmdbListResponse;
import com.aflam.tmdb.dto.TmdbVideosResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class TmdbService {

  private final RestClient tmdbRestClient;
  private final TmdbProperties properties;
  private final DemoMovieData demoMovieData;

  public TmdbService(
      RestClient tmdbRestClient,
      TmdbProperties properties,
      DemoMovieData demoMovieData) {
    this.tmdbRestClient = tmdbRestClient;
    this.properties = properties;
    this.demoMovieData = demoMovieData;
  }

  public boolean isConfigured() {
    String k = properties.getApiKey();
    return k != null && !k.isBlank();
  }

  public boolean isDemoMode() {
    return !isConfigured();
  }

  /** Maps UI code (ar / en / fr) to a TMDB {@code language} value. */
  public static String tmdbLanguageForRequest(String uiLang) {
    if (uiLang == null || uiLang.isBlank()) {
      return "ar";
    }
    return switch (uiLang.trim().toLowerCase()) {
      case "en" -> "en-US";
      case "fr" -> "fr-FR";
      case "ar" -> "ar";
      default -> "ar";
    };
  }

  public TmdbListResponse popular(int page, String sort, String uiLang) {
    TmdbListResponse raw;
    if (isDemoMode()) {
      raw = demoMovieData.popular(page);
    } else {
      String lang = tmdbLanguageForRequest(uiLang);
      String uri = UriComponentsBuilder
          .fromPath("/movie/popular")
          .queryParam("api_key", properties.getApiKey())
          .queryParam("language", lang)
          .queryParam("page", page)
          .build()
          .toUriString();
      raw = tmdbRestClient
          .get()
          .uri(uri)
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(TmdbListResponse.class);
    }
    return MovieResultSorter.apply(raw, sort);
  }

  public TmdbListResponse nowPlaying(int page, String sort, String uiLang) {
    TmdbListResponse raw;
    if (isDemoMode()) {
      raw = demoMovieData.nowPlaying(page);
    } else {
      String lang = tmdbLanguageForRequest(uiLang);
      String uri = UriComponentsBuilder
          .fromPath("/movie/now_playing")
          .queryParam("api_key", properties.getApiKey())
          .queryParam("language", lang)
          .queryParam("page", page)
          .build()
          .toUriString();
      raw = tmdbRestClient
          .get()
          .uri(uri)
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(TmdbListResponse.class);
    }
    return MovieResultSorter.apply(raw, sort);
  }

  public TmdbListResponse topRated(int page, String sort, String uiLang) {
    TmdbListResponse raw;
    if (isDemoMode()) {
      raw = demoMovieData.topRated(page);
    } else {
      String lang = tmdbLanguageForRequest(uiLang);
      String uri = UriComponentsBuilder
          .fromPath("/movie/top_rated")
          .queryParam("api_key", properties.getApiKey())
          .queryParam("language", lang)
          .queryParam("page", page)
          .build()
          .toUriString();
      raw = tmdbRestClient
          .get()
          .uri(uri)
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(TmdbListResponse.class);
    }
    return MovieResultSorter.apply(raw, sort);
  }

  public TmdbListResponse recommendations(int movieId, int page, String sort, String uiLang) {
    TmdbListResponse raw;
    if (isDemoMode()) {
      raw = demoMovieData.recommendationsExcluding(movieId, page);
    } else {
      String lang = tmdbLanguageForRequest(uiLang);
      String uri = UriComponentsBuilder
          .fromPath("/movie/{id}/recommendations")
          .queryParam("api_key", properties.getApiKey())
          .queryParam("language", lang)
          .queryParam("page", page)
          .buildAndExpand(movieId)
          .toUriString();
      raw = tmdbRestClient
          .get()
          .uri(uri)
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(TmdbListResponse.class);
    }
    return MovieResultSorter.apply(raw, sort);
  }

  public TmdbListResponse search(String query, int page, String sort, String uiLang) {
    TmdbListResponse raw;
    if (isDemoMode()) {
      raw = demoMovieData.search(query, page);
    } else {
      if (query == null || query.isBlank()) {
        raw = new TmdbListResponse(1, java.util.List.of(), 0, 0);
      } else {
        String lang = tmdbLanguageForRequest(uiLang);
        String uri = UriComponentsBuilder
            .fromPath("/search/movie")
            .queryParam("api_key", properties.getApiKey())
            .queryParam("language", lang)
            .queryParam("query", query)
            .queryParam("include_adult", "false")
            .queryParam("page", page)
            .build()
            .toUriString();
        raw = tmdbRestClient
            .get()
            .uri(uri)
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body(TmdbListResponse.class);
      }
    }
    return MovieResultSorter.apply(raw, sort);
  }

  /**
   * TMDB: {@code GET /movie/{id}/videos} — عروض، لقطات، إلخ.
   */
  public TmdbVideosResponse movieVideos(int id) {
    if (isDemoMode()) {
      return demoMovieData.videosFor(id);
    }
    String uri = UriComponentsBuilder
        .fromPath("/movie/{id}/videos")
        .queryParam("api_key", properties.getApiKey())
        .buildAndExpand(id)
        .toUriString();
    try {
      TmdbVideosResponse res = tmdbRestClient
          .get()
          .uri(uri)
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(TmdbVideosResponse.class);
      return res != null ? res : new TmdbVideosResponse(List.of());
    } catch (RestClientResponseException e) {
      if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
        return new TmdbVideosResponse(List.of());
      }
      throw e;
    }
  }

  public MovieDetails movieById(int id, String uiLang) {
    if (isDemoMode()) {
      return demoMovieData.getById(id);
    }
    String lang = tmdbLanguageForRequest(uiLang);
    String uri = UriComponentsBuilder
        .fromPath("/movie/{id}")
        .queryParam("api_key", properties.getApiKey())
        .queryParam("language", lang)
        .buildAndExpand(id)
        .toUriString();
    try {
      return tmdbRestClient
          .get()
          .uri(uri)
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .body(MovieDetails.class);
    } catch (RestClientResponseException e) {
      if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
        return null;
      }
      throw e;
    }
  }
}
