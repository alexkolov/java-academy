import { inject } from '@angular/core';
import { CanActivateChildFn, Router } from '@angular/router';
import { ContentService } from './content.service';

/**
 * Opens the course pages only when the course content can be loaded – in production for approved members. Everyone
 * else is sent to the account page, which explains how to get in and leads back afterwards (`next`).
 */
export const courseGuard: CanActivateChildFn = async (_route, state) => {
  const router = inject(Router);
  const content = inject(ContentService);
  if (await content.open()) return true;
  return router.createUrlTree(['/account'], { queryParams: { next: state.url } });
};
