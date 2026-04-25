import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { DomSanitizer, SafeResourceUrl, Title } from '@angular/platform-browser';
import { RouterLink, ActivatedRoute } from '@angular/router';
import {
  catchError,
  combineLatest,
  forkJoin,
  map,
  of,
  switchMap,
  throwError,
} from 'rxjs';
import { MovieCardComponent } from '../../components/movie-card/movie-card.component';
import { TranslatePipe } from '../../pipes/translate.pipe';
import { AppConfigService } from '../../services/app-config.service';
import { FavoritesService } from '../../services/favorites.service';
import { I18nService } from '../../services/i18n.service';
import { MovieService } from '../../services/movie.service';
import type { MovieDetails, MovieListItem, TmdbListResponse, TmdbVideosResponse, VideoItem } from '../../models/movie.model';
import { posterUrl, backdropUrl } from '../../util/image-url';

function pickYoutubeTrailerKey(videos: VideoItem[]): string | null {
  const yt = videos.filter(
    (v) => (v.site || '').toLowerCase() === 'youtube' && v.key,
  );
  const tr = yt.find((v) => (v.type || '') === 'Trailer');
  if (tr?.key) {
    return tr.key;
  }
  const te = yt.find((v) => (v.type || '') === 'Teaser');
  if (te?.key) {
    return te.key;
  }
  return yt[0]?.key ?? null;
}

@Component({
  selector: 'app-movie-detail',
  imports: [CommonModule, RouterLink, TranslatePipe, MovieCardComponent],
  templateUrl: './movie-detail.component.html',
  styleUrl: './movie-detail.component.css',
})
export class MovieDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly movieService = inject(MovieService);
  private readonly i18n = inject(I18nService);
  private readonly title = inject(Title);
  private readonly sanitizer = inject(DomSanitizer);
  private readonly lang$ = toObservable(this.i18n.lang);
  private readonly destroyRef = inject(DestroyRef);
  readonly favorites = inject(FavoritesService);
  readonly config = inject(AppConfigService);

  readonly state = signal<'loading' | 'ok' | 'err'>('loading');
  readonly movie = signal<MovieDetails | null>(null);
  readonly similar = signal<MovieListItem[]>([]);
  /** رابط YouTube مؤمّن لعرضه في iframe */
  readonly trailerEmbed = signal<SafeResourceUrl | null>(null);
  readonly errMsg = signal('');

  ngOnInit(): void {
    combineLatest([this.route.paramMap, this.lang$])
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        map(([p]) => p.get('id')),
        switchMap((id) => {
          this.state.set('loading');
          this.similar.set([]);
          this.trailerEmbed.set(null);
          const n = id ? Number(id) : NaN;
          if (Number.isNaN(n)) {
            return throwError(() => new Error('BAD_ID'));
          }
          return forkJoin({
            m: this.movieService.byId(n),
            rec: this.movieService.recommendations(n, 1, 'default').pipe(
              catchError(
                () =>
                  of({
                    page: 1,
                    results: [] as MovieListItem[],
                    total_pages: 0,
                    total_results: 0,
                  } as TmdbListResponse),
              ),
            ),
            vids: this.movieService.videos(n).pipe(
              catchError(
                () => of({ results: [] as VideoItem[] } as TmdbVideosResponse),
              ),
            ),
          }).pipe(
            map(({ m, rec, vids }) => {
              const k = pickYoutubeTrailerKey(vids.results);
              const embed = k
                ? this.sanitizer.bypassSecurityTrustResourceUrl(
                    `https://www.youtube.com/embed/${encodeURIComponent(k)}?rel=0`,
                  )
                : null;
              return {
                m,
                similar: rec.results.filter((x) => x.id !== m.id),
                embed,
              };
            }),
          );
        }),
      )
      .subscribe({
        next: ({ m, similar, embed }) => {
          this.movie.set(m);
          this.similar.set(similar);
          this.trailerEmbed.set(embed);
          this.state.set('ok');
          this.title.setTitle(
            this.i18n.t('pageTitle.withName', { name: m.title }),
          );
        },
        error: (e: unknown) => {
          this.state.set('err');
          this.trailerEmbed.set(null);
          this.title.setTitle(this.i18n.t('pageTitle.movie'));
          if (e instanceof Error && e.message === 'BAD_ID') {
            this.errMsg.set(this.i18n.t('errors.badId'));
            return;
          }
          if (e instanceof HttpErrorResponse) {
            this.errMsg.set(
              e.status === 404
                ? this.i18n.t('errors.notFound')
                : e.status === 503
                  ? (e.error as { message?: string })?.message ??
                    this.i18n.t('errors.tmdbKeyServer')
                  : (e.error as { message?: string })?.message ??
                    e.message ??
                    this.i18n.t('errors.generic'),
            );
          } else if (e instanceof Error) {
            this.errMsg.set(e.message);
          } else {
            this.errMsg.set(this.i18n.t('errors.generic'));
          }
        },
      });
  }

  bg(): string | null {
    const m = this.movie();
    return m ? backdropUrl(m.backdrop_path, 'w1280') : null;
  }

  post(): string | null {
    const m = this.movie();
    return m ? posterUrl(m.poster_path, 'w500') : null;
  }

  year(): string {
    this.i18n.lang();
    const m = this.movie();
    return m?.release_date?.slice(0, 4) ?? this.i18n.t('common.dash');
  }

  runtimeLabel(): string {
    this.i18n.lang();
    const m = this.movie();
    if (!m || m.runtime <= 0) {
      return this.i18n.t('common.dash');
    }
    const h = Math.floor(m.runtime / 60);
    const minutes = m.runtime % 60;
    return this.i18n.t('movie.runtimeFormat', { h, m: minutes });
  }

  genresLine(): string {
    return (this.movie()?.genres ?? []).map((g) => g.name).join(' · ');
  }

  tmdbPageUrl(id: number): string {
    return `https://www.themoviedb.org/movie/${id}`;
  }
}
