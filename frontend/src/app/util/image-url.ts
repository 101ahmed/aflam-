const TMDB_IMAGE = 'https://image.tmdb.org/t/p';

export function posterUrl(
  path: string | null,
  size: 'w342' | 'w500' = 'w500',
): string | null {
  if (!path) return null;
  return `${TMDB_IMAGE}/${size}${path}`;
}

export function backdropUrl(
  path: string | null,
  size: 'w780' | 'w1280' = 'w1280',
): string | null {
  if (!path) return null;
  return `${TMDB_IMAGE}/${size}${path}`;
}
