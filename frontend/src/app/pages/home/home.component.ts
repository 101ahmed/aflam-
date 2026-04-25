import { CommonModule, ViewportScroller } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { ActivatedRoute, ParamMap, Router } from '@angular/router';
import { combineLatest, map, switchMap, tap } from 'rxjs';
import { MovieCardComponent } from '../../components/movie-card/movie-card.component';
import type { MovieListItem } from '../../models/movie.model';
import type { TmdbListResponse } from '../../models/movie.model';
import { TranslatePipe } from '../../pipes/translate.pipe';
import { I18nService } from '../../services/i18n.service';
import { MovieService } from '../../services/movie.service';

export const SORT_ORDER = [
  'default',
  'title_asc',
  'title_desc',
  'date_desc',
  'date_asc',
  'rating_desc',
  'rating_asc',
] as const;

export type ListMode = 'popular' | 'now' | 'top';

@Component({
  selector: 'app-home',
  imports: [CommonModule, FormsModule, MovieCardComponent, TranslatePipe],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css',
})
export class HomeComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly movieService = inject(MovieService);
  private readonly i18n = inject(I18nService);
  private readonly viewport = inject(ViewportScroller);
  private readonly lang$ = toObservable(this.i18n.lang);
  private readonly destroyRef = inject(DestroyRef);

  readonly state = signal<'loading' | 'ok' | 'err'>('loading');
  readonly movies = signal<MovieListItem[]>([]);
  readonly errMsg = signal('');
  readonly searchQuery = signal('');
  /** Browse tab when not searching. */
  readonly listMode = signal<ListMode>('popular');
  readonly page = signal(1);
  readonly totalPages = signal(0);
  readonly totalResults = signal(0);
  readonly sort = signal('default');
  readonly sortOrder = SORT_ORDER;

  readonly browseModes: { id: ListMode; labelKey: string }[] = [
    { id: 'popular', labelKey: 'home.tabPopular' },
    { id: 'now', labelKey: 'home.tabNow' },
    { id: 'top', labelKey: 'home.tabTop' },
  ];

  ngOnInit(): void {
    combineLatest([this.route.queryParamMap, this.lang$])
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        map(([m]) => this.parseListParams(m)),
        tap(() => {
          this.state.set('loading');
        }),
        switchMap((p) =>
          this.loadMovies(p).pipe(
            map((res) => ({
              q: p.q,
              page: p.page,
              sort: p.sort,
              listMode: p.listMode,
              res,
            })),
          ),
        ),
      )
      .subscribe({
        next: (x) => this.applySuccess(x),
        error: (e) => this.applyError(e as HttpErrorResponse),
      });
  }

  onSortValue(value: string): void {
    this.navigateList({ page: 1, sort: value });
  }

  setBrowseMode(mode: ListMode): void {
    this.navigateList({ listMode: mode, page: 1 });
  }

  goPage(delta: number): void {
    const next = this.page() + delta;
    const max = this.totalPages();
    if (next < 1 || (max > 0 && next > max)) {
      return;
    }
    this.navigateList({ page: next });
  }

  retry(): void {
    this.state.set('loading');
    this.errMsg.set('');
    const p = this.parseListParams(this.route.snapshot.queryParamMap);
    this.loadMovies(p).subscribe({
      next: (res) =>
        this.applySuccess({
          q: p.q,
          page: p.page,
          sort: p.sort,
          listMode: p.listMode,
          res,
        }),
      error: (e) => this.applyError(e as HttpErrorResponse),
    });
  }

  private loadMovies(p: {
    q: string;
    page: number;
    sort: string;
    listMode: ListMode;
  }) {
    if (p.q) {
      return this.movieService.search(p.q, p.page, p.sort);
    }
    return p.listMode === 'now'
      ? this.movieService.nowPlaying(p.page, p.sort)
      : p.listMode === 'top'
        ? this.movieService.topRated(p.page, p.sort)
        : this.movieService.popular(p.page, p.sort);
  }

  private applySuccess(x: {
    q: string;
    page: number;
    sort: string;
    listMode: ListMode;
    res: TmdbListResponse;
  }): void {
    this.searchQuery.set(x.q);
    this.listMode.set(x.listMode);
    this.movies.set(x.res.results);
    this.page.set(x.res.page);
    this.totalPages.set(x.res.total_pages);
    this.totalResults.set(x.res.total_results);
    this.sort.set(x.sort);
    this.state.set('ok');
    this.viewport.scrollToPosition([0, 0]);
  }

  private applyError(e: HttpErrorResponse): void {
    this.state.set('err');
    this.errMsg.set(
      e.status === 503
        ? (e.error as { message?: string })?.message ?? this.i18n.t('errors.tmdbKey')
        : (e.error as { message?: string })?.message ??
            e.message ??
            this.i18n.t('errors.loadMovies'),
    );
  }

  private navigateList(updates: {
    page?: number;
    sort?: string;
    listMode?: ListMode;
  }): void {
    const m = this.route.snapshot.queryParamMap;
    const p = this.parseListParams(m);
    const nextPage = updates.page !== undefined ? updates.page : p.page;
    const nextSort = updates.sort !== undefined ? updates.sort : p.sort;
    const nextList = updates.listMode !== undefined ? updates.listMode : p.listMode;
    void this.router.navigate(['/'], {
      queryParams: {
        q: p.q && p.q.length > 0 ? p.q : null,
        page: nextPage > 1 ? String(nextPage) : null,
        sort: nextSort !== 'default' ? nextSort : null,
        list: nextList !== 'popular' ? nextList : null,
      },
    });
  }

  private parseListParams(m: ParamMap) {
    const q = m.get('q')?.trim() ?? '';
    const pageRaw = m.get('page');
    const page = Math.max(1, Math.floor(Number(pageRaw) || 1));
    const sort = m.get('sort')?.trim() || 'default';
    const listRaw = m.get('list')?.trim() ?? '';
    const listMode: ListMode =
      listRaw === 'now' ? 'now' : listRaw === 'top' ? 'top' : 'popular';
    return { q, page, sort, listMode };
  }
}
