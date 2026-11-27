import { inject } from '@angular/core';
import { ResolveFn, Routes, UrlSegment } from '@angular/router';
import { isLevel, Lesson } from './content/content.model';
import { ContentService } from './content/content.service';

/**
 * Loads the lesson before the page is created. Loading it inside the page instead would render an
 * empty page first – during hydration that removes the prerendered lesson and then shows it again.
 */
const lessonResolver: ResolveFn<Lesson | undefined> = (route) =>
  inject(ContentService).loadLesson(`${route.params['level']}/${route.params['chapter']}/${route.params['lesson']}`);

/** Only "/basics/…" and "/intermediate/…" are course pages; anything else falls through to not-found. */
const levelMatch = (_route: unknown, segments: UrlSegment[]) => isLevel(segments[0]?.path);

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./layout/shell'),
    children: [
      { path: '', pathMatch: 'full', loadComponent: () => import('./pages/home/home-page') },
      { path: 'placement', loadComponent: () => import('./pages/placement/placement-page') },
      { path: 'review', loadComponent: () => import('./pages/review/review-page') },
      { path: 'imprint', loadComponent: () => import('./pages/legal/imprint-page') },
      { path: 'privacy', loadComponent: () => import('./pages/legal/privacy-page') },
      { path: 'cheatsheet', loadComponent: () => import('./pages/cheatsheet/cheatsheet-page') },
      { path: 'certificate', loadComponent: () => import('./pages/certificate/certificate-page') },
      { path: 'notes', loadComponent: () => import('./pages/notes/notes-page') },
      { path: 'glossary', loadComponent: () => import('./pages/glossary/glossary-page') },
      { path: 'account', loadComponent: () => import('./pages/account/account-page') },
      { path: 'admin', loadComponent: () => import('./pages/admin/admin-page') },
      { path: ':level', canMatch: [levelMatch], loadComponent: () => import('./pages/level/level-page') },
      {
        path: ':level/:chapter/:lesson',
        canMatch: [levelMatch],
        resolve: { lessonData: lessonResolver },
        loadComponent: () => import('./pages/lesson/lesson-page'),
      },
      { path: '**', loadComponent: () => import('./pages/not-found/not-found-page') },
    ],
  },
];
