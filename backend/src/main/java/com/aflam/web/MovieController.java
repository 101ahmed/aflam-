package com.aflam.web;

import com.aflam.tmdb.TmdbService;
import com.aflam.tmdb.dto.MovieDetails;
import com.aflam.tmdb.dto.TmdbListResponse;
import com.aflam.tmdb.dto.TmdbVideosResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class MovieController {

  private static final String HDR_DEMO = "X-Aflam-Demo";

  private final TmdbService tmdbService;

  public MovieController(TmdbService tmdbService) {
    this.tmdbService = tmdbService;
  }

  @GetMapping("/movies/popular")
  public ResponseEntity<TmdbListResponse> popular(
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "sort", defaultValue = "default") String sort,
      @RequestParam(name = "lang", defaultValue = "ar") String uiLang) {
    return ResponseEntity.ok()
        .header(HDR_DEMO, tmdbService.isDemoMode() ? "1" : "0")
        .body(tmdbService.popular(page, sort, uiLang));
  }

  @GetMapping("/movies/now-playing")
  public ResponseEntity<TmdbListResponse> nowPlaying(
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "sort", defaultValue = "default") String sort,
      @RequestParam(name = "lang", defaultValue = "ar") String uiLang) {
    return ResponseEntity.ok()
        .header(HDR_DEMO, tmdbService.isDemoMode() ? "1" : "0")
        .body(tmdbService.nowPlaying(page, sort, uiLang));
  }

  @GetMapping("/movies/top-rated")
  public ResponseEntity<TmdbListResponse> topRated(
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "sort", defaultValue = "default") String sort,
      @RequestParam(name = "lang", defaultValue = "ar") String uiLang) {
    return ResponseEntity.ok()
        .header(HDR_DEMO, tmdbService.isDemoMode() ? "1" : "0")
        .body(tmdbService.topRated(page, sort, uiLang));
  }

  @GetMapping("/movies/search")
  public ResponseEntity<TmdbListResponse> search(
      @RequestParam(name = "q", defaultValue = "") String q,
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "sort", defaultValue = "default") String sort,
      @RequestParam(name = "lang", defaultValue = "ar") String uiLang) {
    return ResponseEntity.ok()
        .header(HDR_DEMO, tmdbService.isDemoMode() ? "1" : "0")
        .body(tmdbService.search(q, page, sort, uiLang));
  }

  @GetMapping("/movies/{id:[0-9]+}/videos")
  public ResponseEntity<TmdbVideosResponse> videos(@PathVariable("id") int id) {
    return ResponseEntity.ok()
        .header(HDR_DEMO, tmdbService.isDemoMode() ? "1" : "0")
        .body(tmdbService.movieVideos(id));
  }

  @GetMapping("/movies/{id:[0-9]+}/recommendations")
  public ResponseEntity<TmdbListResponse> recommendations(
      @PathVariable("id") int id,
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "sort", defaultValue = "default") String sort,
      @RequestParam(name = "lang", defaultValue = "ar") String uiLang) {
    return ResponseEntity.ok()
        .header(HDR_DEMO, tmdbService.isDemoMode() ? "1" : "0")
        .body(tmdbService.recommendations(id, page, sort, uiLang));
  }

  /**
   * Restrict to digits only so paths like {@code /movies/now-playing} are not
   * mistaken for a movie id (which would break type conversion and return 400).
   */
  @GetMapping("/movies/{id:[0-9]+}")
  public ResponseEntity<MovieDetails> byId(
      @PathVariable("id") int id,
      @RequestParam(name = "lang", defaultValue = "ar") String uiLang) {
    MovieDetails m = tmdbService.movieById(id, uiLang);
    if (m == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "الفيلم غير موجود.");
    }
    return ResponseEntity.ok()
        .header(HDR_DEMO, tmdbService.isDemoMode() ? "1" : "0")
        .body(m);
  }
}
