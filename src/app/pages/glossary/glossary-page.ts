import { Component, computed, effect, inject, resource, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterLink } from '@angular/router';
import { ContentService } from '../../content/content.service';
import { UI_TEXT } from '../../core/ui-text';

/** Text split at `backticks`: odd parts are code. */
const segments = (text: string) => text.split('`').map((part, i) => ({ code: i % 2 === 1, part }));
/** First letter for grouping; terms starting with a symbol (e.g. "@defer") go by their first letter. */
const letterOf = (term: string) => (term.replace(/^[^\p{L}]+/u, '')[0] ?? '#').toLocaleUpperCase();
const normalize = (text: string) => text.toLocaleLowerCase().normalize('NFD').replace(/\p{M}/gu, '');

/** Key terms in alphabetical order, with a filter and links to the lessons that explain them. */
@Component({
  selector: 'app-glossary-page',
  imports: [RouterLink],
  templateUrl: './glossary-page.html',
  styleUrl: './glossary-page.scss',
})
export default class GlossaryPage {
  private readonly content = inject(ContentService);

  protected readonly text = UI_TEXT;
  protected readonly query = signal('');

  private readonly glossary = resource({ loader: () => this.content.get('glossary') });

  private readonly entries = computed(() => {
    const lessons = new Map(this.content.allLessons().map((lesson) => [lesson.id, lesson]));
    return (this.glossary.value() ?? []).map((entry) => {
      const { term, text } = entry;
      return {
        id: entry.id,
        term,
        letter: letterOf(term),
        text: segments(text),
        search: normalize(`${term} ${text}`),
        lessons: entry.lessons.map((id) => lessons.get(id)).filter((lesson) => lesson !== undefined),
      };
    }).sort((a, b) => a.letter.localeCompare(b.letter, 'en') || a.term.localeCompare(b.term, 'en', { sensitivity: 'base' }));
  });

  protected readonly filtered = computed(() => {
    const words = normalize(this.query()).split(/\s+/).filter(Boolean);
    return this.entries().filter((entry) => words.every((word) => entry.search.includes(word)));
  });

  /** Entries grouped by first letter. */
  protected readonly groups = computed(() => {
    const groups: { letter: string; entries: ReturnType<GlossaryPage['filtered']> }[] = [];
    for (const entry of this.filtered()) {
      const last = groups.at(-1);
      if (last?.letter === entry.letter) last.entries.push(entry);
      else groups.push({ letter: entry.letter, entries: [entry] });
    }
    return groups;
  });

  constructor() {
    const title = inject(Title);
    effect(() => title.setTitle(`${this.text.glossary} – ${this.text.appName}`));
  }
}
