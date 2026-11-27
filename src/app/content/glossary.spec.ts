import { curriculum } from './generated/curriculum';
import { GLOSSARY } from './glossary';

describe('GLOSSARY', () => {
  it('has unique ids and an explanation for every term', () => {
    expect(new Set(GLOSSARY.map((entry) => entry.id)).size).toBe(GLOSSARY.length);
    for (const entry of GLOSSARY) {
      expect(entry.text.trim(), entry.id).not.toBe('');
      expect(entry.text.split('`').length % 2, `${entry.id}: unbalanced backticks`).toBe(1);
    }
  });

  it('only links to lessons that exist', () => {
    const ids = new Set(curriculum.flatMap((level) => level.chapters.flatMap((chapter) => chapter.lessons.map((lesson) => lesson.id))));
    const missing = GLOSSARY.flatMap((entry) => entry.lessons.filter((id) => !ids.has(id)).map((id) => `${entry.id} → ${id}`));
    expect(missing).toEqual([]);
  });
});
