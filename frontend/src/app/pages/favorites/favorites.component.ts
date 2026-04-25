import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, effect, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, map, of } from 'rxjs';
import { MovieCardComponent } from '../../components/movie-card/movie-card.component';
import type { MovieDetails, MovieListItem } from '../../models/movie.model';
import { FavoritesService } from '../../services/favorites.service';
import { MovieService } from '../../services/movie.service';
import { I18nService } from '../../services/i18n.service';
import { TranslatePipe } from '../../pipes/translate.pipe';

function toListItem(m: MovieDetails): MovieListItem {
  return {
    id: m.id,
    title: m.title,
    overview: m.overview,
    poster_path: m.poster_path,
    backdrop_path: m.backdrop_path,
    release_date: m.release_date,
    vote_average: m.vote_average,
  };
}

@Component({
  selector: 'app-favorites',
  imports: [CommonModule, RouterLink, MovieCardComponent, TranslatePipe],
  templateUrl: './favorites.component.html',
  styleUrl: './favorites.component.css',
})
export class FavoritesComponent {
  private readonly favorites = inject(FavoritesService);
  private readonly movieService = inject(MovieService);
  private readonly i18n = inject(I18nService);

  readonly state = signal<'loading' | 'ok' | 'err' | 'empty'>('empty');
  readonly movies = signal<MovieListItem[]>([]);
  readonly errMsg = signal('');

  constructor() {
    effect(
      (onCleanup) => {
        this.i18n.lang();
        const ids = this.favorites.ids();
        if (ids.length === 0) {
          this.movies.set([]);
          this.state.set('empty');
          return;
        }
        this.state.set('loading');
        const sub = forkJoin(
          ids.map((id) =>
            this.movieService.byId(id).pipe(
              catchError(() => of(null as MovieDetails | null)),
            ),
          ),
        )
          .pipe(
            map((list) =>
              list.filter((m): m is MovieDetails => m !== null).map(toListItem),
            ),
          )
          .subscribe({
            next: (rows) => {
              this.movies.set(rows);
              this.state.set('ok');
            },
            error: (e: HttpErrorResponse) => {
              this.state.set('err');
              this.errMsg.set(
                e.status === 503
                  ? (e.error as { message?: string })?.message ?? this.i18n.t('errors.favServer')
                  : e.message || this.i18n.t('errors.favLoad'),
              );
            },
          });
        onCleanup(() => sub.unsubscribe());
      },
      { allowSignalWrites: true },
    );
  }
}
