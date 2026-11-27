import { RenderMode, ServerRoute } from '@angular/ssr';
import { LEVELS } from './content/content.model';
import { curriculum } from './content/generated/curriculum';

const STATIC_PAGES = ['', 'imprint', 'privacy', 'cheatsheet', 'certificate', 'notes', 'glossary', 'account', 'admin', 'review', 'placement'];

export const serverRoutes: ServerRoute[] = [
  ...STATIC_PAGES.map((path): ServerRoute => ({ path, renderMode: RenderMode.Prerender })),
  {
    path: ':level',
    renderMode: RenderMode.Prerender,
    getPrerenderParams: async () => LEVELS.map((level) => ({ level })),
  },
  {
    path: ':level/:chapter/:lesson',
    renderMode: RenderMode.Prerender,
    getPrerenderParams: async () =>
      curriculum.flatMap((level) =>
        level.chapters.flatMap((chapter) =>
          chapter.lessons.map((lesson) => ({ level: level.slug, chapter: chapter.slug, lesson: lesson.slug })),
        ),
      ),
  },
  { path: '**', renderMode: RenderMode.Client },
];
