import { Injectable, signal, computed } from '@angular/core';

const STORAGE = 'aflam-favorites';

function read(): number[] {
  try {
    const raw = localStorage.getItem(STORAGE);
    if (!raw) return [];
    const parsed: unknown = JSON.parse(raw);
    if (!Array.isArray(parsed)) return [];
    return parsed.filter((n): n is number => typeof n === 'number');
  } catch {
    return [];
  }
}

@Injectable({ providedIn: 'root' })
export class FavoritesService {
  private readonly _ids = signal<number[]>(read());
  readonly ids = this._ids.asReadonly();

  has(id: number): boolean {
    return this._ids().includes(id);
  }

  count = computed(() => this._ids().length);

  toggle(id: number): void {
    this._ids.update((prev) => {
      const next = prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id];
      localStorage.setItem(STORAGE, JSON.stringify(next));
      return next;
    });
  }
}
