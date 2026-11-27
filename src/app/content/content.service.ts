import { Service } from '@angular/core';
import { Chapter, Lesson, LessonSummary, Level, LevelSlug } from './content.model';
import { curriculum, lessonLoaders } from './generated/curriculum';

export interface LessonNeighbours {
  previous?: LessonSummary;
  next?: LessonSummary;
}

@Service()
export class ContentService {
  levels(): Level[] {
    return curriculum;
  }

  level(slug: LevelSlug): Level | undefined {
    return curriculum.find((l) => l.slug === slug);
  }

  /** Chapters of one level, or of the whole course in order. */
  chapters(level?: LevelSlug): Chapter[] {
    return curriculum.filter((l) => !level || l.slug === level).flatMap((l) => l.chapters);
  }

  chapter(id: string): Chapter | undefined {
    return this.chapters().find((c) => c.id === id);
  }

  /** Lessons of one level, or of the whole course in order. */
  allLessons(level?: LevelSlug): LessonSummary[] {
    return this.chapters(level).flatMap((c) => c.lessons);
  }

  async loadLesson(id: string): Promise<Lesson | undefined> {
    return lessonLoaders[id]?.();
  }

  /** Previous and next lesson within the same level. */
  neighbours(id: string): LessonNeighbours {
    const level = id.split('/')[0] as LevelSlug;
    const lessons = this.allLessons(level);
    const index = lessons.findIndex((l) => l.id === id);
    return index < 0 ? {} : { previous: lessons[index - 1], next: lessons[index + 1] };
  }
}
