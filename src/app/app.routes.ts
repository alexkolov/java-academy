import { inject } from '@angular/core';
import { ResolveFn, Routes, UrlSegment } from '@angular/router';
import { isLevel, Lesson } from './content/content.model';
import { ContentService } from './content/content.service';
import { courseGuard } from './content/course.guard';

/** Loads the lesson before the page is created, so the page never shows an empty state first. */
const lessonResolver: ResolveFn<Lesson | undefined> = (route) =>
  inject(ContentService).loadLesson(`${route.params['level']}/${route.params['chapter']}/${route.params['lesson']}`);

/** Only "/basics/…" and "/intermediate/…" are course pages; anything else falls through to not-found. */
const levelMatch = (_route: unknown, segments: UrlSegment[]) => isLevel(segments[0]?.path);

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./layout/shell'),
    children: [
      // Open to everyone: signing in, the legal pages and the admin dashboard (which checks for admins itself).
      { path: 'account', loadComponent: () => import('./pages/account/account-page') },
      { path: 'imprint', loadComponent: () => import('./pages/legal/imprint-page') },
      { path: 'privacy', loadComponent: () => import('./pages/legal/privacy-page') },
      { path: 'admin', loadComponent: () => import('./pages/admin/admin-page') },
      // The course: only when its content can be loaded (production: approved members, see course.guard.ts).
      {
        path: '',
        canActivateChild: [courseGuard],
        children: [
          { path: '', pathMatch: 'full', loadComponent: () => import('./pages/home/home-page') },
          { path: 'placement', loadComponent: () => import('./pages/placement/placement-page') },
          { path: 'review', loadComponent: () => import('./pages/review/review-page') },
          { path: 'cheatsheet', loadComponent: () => import('./pages/cheatsheet/cheatsheet-page') },
          { path: 'certificate', loadComponent: () => import('./pages/certificate/certificate-page') },
          { path: 'notes', loadComponent: () => import('./pages/notes/notes-page') },
          { path: 'glossary', loadComponent: () => import('./pages/glossary/glossary-page') },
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
    ],
  },
];
