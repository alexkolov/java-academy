import { RenderMode, ServerRoute } from '@angular/ssr';

/**
 * Only pages without course content are prerendered. The course is loaded in the browser at runtime – for approved
 * members only – so its pages render on the client (Pages serves 404.html = index.csr.html for them, see ci.yml).
 */
const STATIC_PAGES = ['account', 'imprint', 'privacy', 'admin'];

export const serverRoutes: ServerRoute[] = [
  ...STATIC_PAGES.map((path): ServerRoute => ({ path, renderMode: RenderMode.Prerender })),
  { path: '**', renderMode: RenderMode.Client },
];
