import { TestBed } from '@angular/core/testing';
import { ContentService } from '@app/content/content.service';
import searchDocs from '../../../content-build/search.json';
import { SearchService } from './search.service';

// Runs against the real search index (npm test builds the content first).
// Uses the seed lessons in content/ – adjust the expectations when those lessons change.
describe('SearchService', () => {
  let service: SearchService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [{ provide: ContentService, useValue: { get: () => Promise.resolve(searchDocs) } }],
    });
    service = TestBed.inject(SearchService);
  });

  const marked = (hit: { snippet: { text: string; hit: boolean }[] }) =>
    hit.snippet.filter((p) => p.hit).map((p) => p.text);

  it('finds the section that matches, with an anchor to jump to', async () => {
    const [first] = await service.search('portability');
    expect(first.doc.lesson).toBe('basics/getting-started/what-is-java');
    expect(first.doc.anchor).toBe('write-once-run-anywhere');
  });

  it('finds lessons by terms in their text', async () => {
    const hits = await service.search('Override');
    expect(hits.map((h) => h.doc.lesson)).toContain('intermediate/inheritance-and-interfaces/polymorphism');
  });

  it('prefers exact matches over fuzzy ones', async () => {
    const hits = await service.search('println');
    // Only sections that really contain the word – no fuzzy hits like "print".
    expect(hits.length).toBeGreaterThan(0);
    for (const hit of hits) expect(marked(hit).every((m) => m.toLowerCase() === 'println')).toBe(true);
  });

  it('tolerates typos when nothing matches exactly', async () => {
    const [first] = await service.search('polymorphsm');
    expect(first.doc.lesson).toBe('intermediate/inheritance-and-interfaces/polymorphism');
  });

  it('returns nothing for very short or unknown queries', async () => {
    expect(await service.search('s')).toEqual([]);
    expect(await service.search('xyzzy')).toEqual([]);
  });
});
