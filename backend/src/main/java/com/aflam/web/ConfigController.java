package com.aflam.web;

import com.aflam.demo.ImdbExportCsvSource;
import com.aflam.tmdb.TmdbService;
import java.util.HashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ConfigController {

  private final TmdbService tmdbService;
  private final ImdbExportCsvSource imdbExportCsvSource;

  public ConfigController(
      TmdbService tmdbService,
      ImdbExportCsvSource imdbExportCsvSource) {
    this.tmdbService = tmdbService;
    this.imdbExportCsvSource = imdbExportCsvSource;
  }

  /** بيانات للواجهة: TMDB، الوضع التجريبي، وملف IMDb CSV إن وُجد. */
  @GetMapping("/config")
  public Map<String, Object> config() {
    var m = new HashMap<String, Object>();
    m.put("tmdbConfigured", tmdbService.isConfigured());
    m.put("demoMode", tmdbService.isDemoMode());
    m.put("imdbCsvResource", imdbExportCsvSource.getLoadedFrom());
    m.put("imdbCsvTitles", imdbExportCsvSource.getMovies().size());
    m.put("sortOptions", "default,title_asc,title_desc,date_asc,date_desc,rating_asc,rating_desc");
    return m;
  }
}
