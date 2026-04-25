import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    data: { pageTitleKey: 'pageTitle.home' },
    loadComponent: () =>
      import('./pages/home/home.component').then((m) => m.HomeComponent),
  },
  {
    path: 'favorites',
    data: { pageTitleKey: 'pageTitle.favorites' },
    loadComponent: () =>
      import('./pages/favorites/favorites.component').then(
        (m) => m.FavoritesComponent,
      ),
  },
  {
    path: 'movie/:id',
    data: { pageTitleKey: 'pageTitle.movie' },
    loadComponent: () =>
      import('./pages/movie-detail/movie-detail.component').then(
        (m) => m.MovieDetailComponent,
      ),
  },
  { path: '**', redirectTo: '', pathMatch: 'full' },
];
