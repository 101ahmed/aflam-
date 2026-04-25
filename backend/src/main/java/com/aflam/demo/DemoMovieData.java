package com.aflam.demo;

import com.aflam.tmdb.dto.GenreItem;
import com.aflam.tmdb.dto.MovieDetails;
import com.aflam.tmdb.dto.MovieListItem;
import com.aflam.tmdb.dto.TmdbListResponse;
import com.aflam.tmdb.dto.TmdbVideosResponse;
import com.aflam.tmdb.dto.VideoItem;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * بيانات ثابتة عند عدم إتاحة مفتاح TMDB (لا يلزم تسجيل).
 * صور TMDB علنية على CDN بدون مفتاح للقراءة.
 */
@Component
public class DemoMovieData {

  private static final int PAGE_SIZE = 12;
  /**
   * Big Buck Bunny — فيديو علني (CC) مضمون التشغيل كـ "فيديو توضيحي" في وضع التجربة.
   */
  private static final String YT_DEMO_TRAILER_KEY = "ysz5S6PUM-U";
  private final List<MovieDetails> all;

  public DemoMovieData(ImdbExportCsvSource imdb) {
    List<MovieDetails> fromCsv = imdb.getMovies();
    this.all = fromCsv.isEmpty() ? build() : fromCsv;
  }

  public TmdbListResponse popular(int page) {
    if (page < 1) {
      page = 1;
    }
    int from = (page - 1) * PAGE_SIZE;
    if (from >= all.size()) {
      return new TmdbListResponse(page, List.of(), 0, all.size());
    }
    int to = Math.min(from + PAGE_SIZE, all.size());
    List<MovieListItem> slice = all.subList(from, to).stream()
        .map(DemoMovieData::toListItem)
        .toList();
    int totalPages = (int) Math.ceil((double) all.size() / PAGE_SIZE);
    return new TmdbListResponse(page, slice, totalPages, all.size());
  }

  /** أحدث إصدارات أولاً (لتمييز يعرض الآن عن الرائج في وضع التجربة). */
  public TmdbListResponse nowPlaying(int page) {
    Comparator<MovieDetails> byDate =
        Comparator.comparing(MovieDetails::releaseDate, Comparator.nullsLast(Comparator.naturalOrder()))
            .reversed();
    return pagedBy(page, byDate);
  }

  public TmdbListResponse topRated(int page) {
    return pagedBy(
        page,
        Comparator.comparing(MovieDetails::voteAverage, Comparator.nullsLast(Comparator.reverseOrder())));
  }

  /** فيديو توضيحي (YouTube) لأي فيلم موجود في القائمة التجريبية. */
  public TmdbVideosResponse videosFor(int movieId) {
    if (getById(movieId) == null) {
      return new TmdbVideosResponse(List.of());
    }
    return new TmdbVideosResponse(
        List.of(new VideoItem(
            YT_DEMO_TRAILER_KEY,
            "YouTube",
            "Trailer (demo) / فيديو توضيحي — Big Buck Bunny (CC)",
            "Trailer")));
  }

  /**
   * توصيات تقريبية: باقي العناوين عدا الفيلم الحالي.
   */
  public TmdbListResponse recommendationsExcluding(int movieId, int page) {
    if (page < 1) {
      page = 1;
    }
    List<MovieDetails> others = all.stream()
        .filter(m -> m.id() != movieId)
        .toList();
    if (others.isEmpty()) {
      return new TmdbListResponse(1, List.of(), 0, 0);
    }
    int from = (page - 1) * PAGE_SIZE;
    if (from >= others.size()) {
      return new TmdbListResponse(page, List.of(), 0, others.size());
    }
    int to = Math.min(from + PAGE_SIZE, others.size());
    List<MovieListItem> slice = others.subList(from, to).stream()
        .map(DemoMovieData::toListItem)
        .toList();
    int totalPages = (int) Math.ceil((double) others.size() / PAGE_SIZE);
    return new TmdbListResponse(page, slice, totalPages, others.size());
  }

  private TmdbListResponse pagedBy(int page, Comparator<MovieDetails> order) {
    if (page < 1) {
      page = 1;
    }
    List<MovieDetails> ordered = all.stream().sorted(order).toList();
    int from = (page - 1) * PAGE_SIZE;
    if (from >= ordered.size()) {
      return new TmdbListResponse(page, List.of(), 0, ordered.size());
    }
    int to = Math.min(from + PAGE_SIZE, ordered.size());
    List<MovieListItem> slice = ordered.subList(from, to).stream()
        .map(DemoMovieData::toListItem)
        .toList();
    int totalPages = (int) Math.ceil((double) ordered.size() / PAGE_SIZE);
    return new TmdbListResponse(page, slice, totalPages, ordered.size());
  }

  public TmdbListResponse search(String query, int page) {
    if (query == null || query.isBlank()) {
      return new TmdbListResponse(1, List.of(), 0, 0);
    }
    String q = query.toLowerCase(Locale.ROOT);
    List<MovieDetails> found = all.stream()
        .filter(m -> contains(m, q))
        .toList();
    if (found.isEmpty()) {
      return new TmdbListResponse(1, List.of(), 0, 0);
    }
    if (page < 1) {
      page = 1;
    }
    int from = (page - 1) * PAGE_SIZE;
    if (from >= found.size()) {
      return new TmdbListResponse(page, List.of(), 0, found.size());
    }
    int to = Math.min(from + PAGE_SIZE, found.size());
    List<MovieListItem> slice = found.subList(from, to).stream()
        .map(DemoMovieData::toListItem)
        .toList();
    int totalPages = (int) Math.ceil((double) found.size() / PAGE_SIZE);
    return new TmdbListResponse(page, slice, totalPages, found.size());
  }

  public MovieDetails getById(int id) {
    return all.stream()
        .filter(m -> m.id() == id)
        .findFirst()
        .orElse(null);
  }

  private static boolean contains(MovieDetails m, String q) {
    if (m.title() != null && m.title().toLowerCase(Locale.ROOT).contains(q)) {
      return true;
    }
    if (m.overview() != null && m.overview().toLowerCase(Locale.ROOT).contains(q)) {
      return true;
    }
    if (m.tagline() != null && m.tagline().toLowerCase(Locale.ROOT).contains(q)) {
      return true;
    }
    return m.genres().stream().anyMatch(
        g -> g.name() != null && g.name().toLowerCase(Locale.ROOT).contains(q)
    );
  }

  private static MovieListItem toListItem(MovieDetails d) {
    return new MovieListItem(
        d.id(),
        d.title(),
        d.overview(),
        d.posterPath(),
        d.backdropPath(),
        d.releaseDate(),
        d.voteAverage()
    );
  }

  private static List<MovieDetails> build() {
    return List.of(
        m(
            157336,
            "Interstellar",
            "وضع تجريبي: رائد فضاء يقود مهمة لإنقاذ البشرية عبر ثقب دودي. (بدون مفتاح TMDB)",
            "/gEU2QnUmtRgVBB2Sv4CByRTYGkd.jpg",
            "/nMKdUUepR0iKOR11WbxJZoApPRo.jpg",
            "2014-11-05",
            8.4,
            169,
            "الإنسانية ولدت على الأرض، لن تموت هنا",
            g("خيال علمي", "مغامرة", "دراما")
        ),
        m(
            155,
            "The Dark Knight",
            "وضع تجريبي: باتمان يواجه الجوكر في غوثام. (بيانات محلية فقط)",
            "/qJ2tW6WM9zczMAH3VOZYdJWe9vK.jpg",
            "/hkBaZqBfPDFzHzvxqZpqbbfR6ikk.jpg",
            "2008-07-16",
            8.5,
            152,
            "هذا المساء أنا... أنا باتمان",
            g("أكشن", "جريمة", "دراما")
        ),
        m(
            27205,
            "Inception",
            "وضع تجريبي: سارق أحلام في مهمة داخل عقل عميل. (وضع بدون مفتاح)",
            "/oRvmaJNtdkpGkZhEythE1zpYI6L.jpg",
            "/s3TBrR1ZGCyCbx8JBsCyeWKUXBRJ.jpg",
            "2010-07-15",
            8.4,
            148,
            "حلمك، يخبرني عنك",
            g("أكشن", "خيال علمي", "مغامرة")
        ),
        m(
            550,
            "Fight Club",
            "وضع تجريبي: موظف أرق يلتقي بصانع صابون غريب. (تجريبي)",
            "/pB8BM7dSp3B6EhG896t4dBrrrqk.jpg",
            "/87hT85t2lEcBxND1dOwg9p3dl8i.jpg",
            "1999-10-15",
            8.4,
            139,
            "مذبحة. كابوس. مأساة. حب.",
            g("دراما")
        ),
        m(
            680,
            "Pulp Fiction",
            "وضع تجريبي: حكايات لصوص مرتبطة في لوس أنجلوس. (تجريبي)",
            "/d5iIlFn5s0ImszYzBPb8JPIfbXD.jpg",
            "/suaEOtk1N1sgg2MTM7aoNBsEEVH.jpg",
            "1994-09-10",
            8.5,
            154,
            "لقاء كاشف العظيم. قصة خماسي العظائم. قصة شريط خاسر.",
            g("جريمة", "دراما")
        ),
        m(
            603,
            "The Matrix",
            "وضع تجريبي: نيو يلتقي مورفيس ويختار حبة حمراء. (تجريبي)",
            "/f89U3ADr1oiB1e9Ehbz4pUqQQdr.jpg",
            "/ncE67vedzW04rZ4I82D0eiOP45.jpg",
            "1999-03-30",
            8.2,
            136,
            "مرحباً بك في عالم ماتریکس",
            g("أكشن", "خيال علمي")
        ),
        m(
            13,
            "Forrest Gump",
            "وضع تجريبي: رجل بساطة يعيش تاريخ الولايات المتحدة. (تجريبي)",
            "/arw2zbsF2qutUh2n5pOO7XjaD2f.jpg",
            "/7wzhtf5u65DpGiFNd1cEeCsWSn0.jpg",
            "1994-06-22",
            8.5,
            142,
            "الحياة مثل علبة شوكولاتة. لا تعرف ماذا ستحصل عليها",
            g("رومانسية", "دراما")
        ),
        m(
            19995,
            "Avatar",
            "وضع تجريبي: جندي يندمج في عالم باندورا. (تجريبي)",
            "/jRXYjXNq0CS2JTYd2c4ys46LoKV.jpg",
            "/8Fbp8sAnv6AXJSa7hpj0fk9EmsM.jpg",
            "2009-12-15",
            7.5,
            162,
            "الدخول لعالم جديد",
            g("مغامرة", "فانتازيا", "خيال علمي")
        )
    );
  }

  private static List<GenreItem> g(String... names) {
    return java.util.stream.IntStream.range(0, names.length)
        .mapToObj(i -> new GenreItem(1000 + i, names[i]))
        .toList();
  }

  private static MovieDetails m(
      int id,
      String title,
      String overview,
      String poster,
      String backdrop,
      String date,
      double vote,
      int runtime,
      String tagline,
      List<GenreItem> genres
  ) {
    return new MovieDetails(
        id,
        title,
        overview,
        poster,
        backdrop,
        date,
        vote,
        runtime,
        tagline,
        genres
    );
  }
}
