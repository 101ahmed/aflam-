import { effect, inject, Injectable, signal } from '@angular/core';
import { MESSAGES } from '../i18n/messages';
import type { Lang } from '../i18n/lang';

const LS_KEY = 'aflam-lang';

@Injectable({ providedIn: 'root' })
export class I18nService {
  private readonly _lang = signal<Lang>(this.readStoredLang());
  /** Current UI language; drives templates when used with the `t` pipe. */
  readonly lang = this._lang.asReadonly();

  constructor() {
    this.applyDom(this._lang());
    effect(() => {
      const l = this._lang();
      this.applyDom(l);
      if (typeof localStorage !== 'undefined') {
        localStorage.setItem(LS_KEY, l);
      }
    });
  }

  setLang(l: Lang): void {
    this._lang.set(l);
  }

  t(key: string, params?: Record<string, string | number>): string {
    if (!key) {
      return '';
    }
    const l = this._lang();
    const table = MESSAGES[l] ?? MESSAGES.ar;
    let s = table[key] ?? MESSAGES.ar[key] ?? key;
    if (params) {
      for (const [k, v] of Object.entries(params)) {
        s = s.split(`{${k}}`).join(String(v));
      }
    }
    return s;
  }

  private readStoredLang(): Lang {
    if (typeof localStorage === 'undefined') {
      return 'ar';
    }
    const s = localStorage.getItem(LS_KEY);
    if (s === 'en' || s === 'ar' || s === 'fr') {
      return s;
    }
    return 'ar';
  }

  private applyDom(l: Lang): void {
    if (typeof document === 'undefined') {
      return;
    }
    document.documentElement.lang = l;
    document.documentElement.dir = l === 'ar' ? 'rtl' : 'ltr';
  }
}
