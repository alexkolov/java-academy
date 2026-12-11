/**
 * Reading time alone is too optimistic: running and changing the examples, the quizzes and the exercises take about
 * as long again. Every study time shown – of a lesson, chapter, level or the whole course – is the reading time
 * (frontmatter `minutes`, or the computed time of the summary) multiplied by this factor. With a whole-number factor
 * the total of a level is exactly the sum of its lessons.
 */
export const STUDY_TIME_FACTOR = 2;

/** Study time in minutes for the given reading time. */
export const studyMinutes = (readingMinutes: number) => Math.round(readingMinutes * STUDY_TIME_FACTOR);

/** All texts of the user interface (English only). Course content lives in content/. */
export const UI_TEXT = {
  appName: 'Java Academy',
  tagline:
    'Learn Java step by step – short lessons, code you run right in your browser and exercises that check themselves.',
  start: 'Get started',
  continue: 'Continue learning',
  chapters: 'Chapters',
  lessons: 'lessons',
  minutes: 'min',
  progress: 'Progress',
  previous: 'Previous',
  next: 'Next',
  markDone: 'Mark as done',
  markedDone: 'Done',
  levels: 'Levels',
  level: 'Level',
  levelNav: 'Choose a level',
  levelProgress: (title: string) => `Progress in ${title}`,
  levelMeta: (chapters: number, lessons: number) => `${chapters} chapters · ${lessons} lessons`,
  openLevel: (title: string) => `Open ${title}`,
  startLevel: (title: string) => `Start ${title}`,
  continueLevel: (title: string) => `Continue ${title}`,

  // Playground ("Try it yourself") and code runner
  tryIt: 'Try it yourself',
  tryItHint: 'Opens the code in an editor. Change it and run it on a real Java JDK.',
  tryItLoading: 'Loading code …',
  tryItError: 'The code could not be loaded.',
  files: 'Files',
  editorLabel: (file: string) => `Java code: ${file}`,
  editorKeys: 'Ctrl+Enter runs the code. Tab indents – press Esc, then Tab to leave the editor.',
  run: 'Run',
  running: 'Running …',
  resetCode: 'Reset code',
  showInput: 'Program input',
  hideInput: 'Hide input',
  programInput: 'Input (read by IO.readln and System.in)',
  output: 'Output',
  runPrompt: 'Press Run to compile and start the program.',
  noOutput: 'The program finished without printing anything.',
  outputTruncated: 'The output was cut off because it is very long.',
  finished: (exitCode: number, ms: number) =>
    exitCode === 0 ? `Finished in ${ms} ms` : `Finished with exit code ${exitCode} after ${ms} ms`,
  timedOut:
    'Stopped: the program ran too long. Is there an endless loop, or is it waiting for input?',
  compileFailed: (errors: number) =>
    `Compilation failed – ${errors} ${errors === 1 ? 'error' : 'errors'}:`,
  runnerDisabled: 'Running code is not available on this site – you can still read the code.',
  runnerFailed: 'Something went wrong while running the code. Please try again.',

  quiz: 'Quiz',
  checkAnswers: 'Check answers',
  retry: 'Try again',
  quizResult: (score: number, total: number) => `${score} of ${total} correct`,
  quizPerfect: 'Perfect! This lesson has been marked as done.',
  correct: 'Correct',
  wrong: 'Not quite',
  copy: 'Copy',
  copied: 'Copied!',
  toggleTheme: 'Toggle color scheme',
  menu: 'Menu',
  closeMenu: 'Close menu',
  courseNav: 'Course navigation',
  notFound: 'Page not found',
  notFoundText: "This page doesn't exist (yet).",
  backHome: 'Back to the home page',
  manageProgress: 'Manage progress',
  exportProgress: 'Export',
  importProgress: 'Import',
  resetProgress: 'Reset',
  resetConfirm: 'Really delete all your learning progress?',
  importFailed: 'This file does not contain valid progress data.',
  progressHint: 'Without an account, your progress is only stored in this browser.',
  lessonOf: (index: number, total: number) => `Lesson ${index} of ${total}`,
  /** Study time of one lesson (see STUDY_TIME_FACTOR). */
  lessonTime: (readingMinutes: number) => `${studyMinutes(readingMinutes)} min`,
  readingMode: 'View',
  readingShort: 'Short',
  readingFull: 'Full',
  quickCourse: 'Summary',
  courseMode: 'How do you want to learn?',
  courseShort: 'Quick course',
  courseShortText:
    'Only the essentials of each lesson: key points and code, plus runnable examples, quizzes and exercises.',
  courseFull: 'Full course',
  courseFullText: 'The whole text with all explanations, examples and background.',
  courseModeHint: 'You can switch in every lesson.',
  reportIssue: 'Report a mistake in this lesson',
  opensNewTab: '(opens a new tab)',
  learningTools: 'Learning tools',
  reviewDueBadge: (count: number) => `${count} due`,
  privacy: 'Privacy',
  version: 'Version',
  footer: 'Legal',
  cheatsheet: 'Cheat sheet',
  cheatsheetIntro: 'All summaries on one page – for looking things up or printing.',
  print: 'Print or save as PDF',
  certificate: 'Certificates',
  certificateTitle: 'Certificate of completion',
  certificateLocked: (level: string, done: number, total: number) =>
    `You get the ${level} certificate once all ${total} lessons of the level are done. So far you have completed ${done} of ${total}.`,
  certificatePlacementHint: 'Already know a lot? The placement test lets you skip whole chapters.',
  certificateName: 'Your name as it should appear on the certificate',
  createCertificate: 'Create certificate',
  save: 'Save',
  changeName: 'Change name',
  certificateConfirms: 'This certifies that',
  certificateCompleted: (level: string, chapters: number, lessons: number) =>
    `has successfully completed the ${level} level with all ${chapters} chapters and ${lessons} lessons.`,
  certificateNote:
    'The certificate is created in your browser and confirms the progress you saved here.',
  moreTools: 'More ways to learn',
  toolPlacementText: 'Skip what you already know.',
  toolReviewText: 'Practice quiz questions you got wrong.',
  toolCheatsheetText: 'All summaries for quick reference.',
  toolGlossaryText: 'Key terms explained briefly.',
  toolNotesText: 'Bookmarked lessons and your notes.',
  toolCertificateText: 'One for each level you complete.',
  review: 'Review',
  reviewAdded: 'The questions you got wrong come back in your review from tomorrow:',
  reviewIntro:
    'Questions you got wrong in a quiz come back here – first after one day, then after 3 and after 7 days. Answer them correctly each time and they are gone.',
  reviewDue: (count: number) => `${count} ${count === 1 ? 'question is' : 'questions are'} due.`,
  reviewNothingDue: 'Nothing is due right now.',
  reviewEmpty:
    'Your review is empty. As soon as you get something wrong in a lesson quiz, the question ends up here.',
  reviewUpcoming: (count: number, days: number) =>
    `${count} ${count === 1 ? 'question is' : 'questions are'} waiting, the next one ${days <= 1 ? 'from tomorrow' : `in ${days} days`}.`,
  reviewStart: 'Start review',
  reviewPracticeNow: 'Practice now anyway',
  reviewProgress: (index: number, total: number) => `Question ${index} of ${total}`,
  reviewFrom: 'From the lesson',
  check: 'Check',
  reviewDone: (correct: number, total: number) => `Done! ${correct} of ${total} correct.`,
  reviewDoneHint: 'Questions you got right come back later, wrong ones tomorrow.',
  reviewHome: (count: number) =>
    `${count} ${count === 1 ? 'question' : 'questions'} due for review`,
  reviewHomeLink: 'Review now',
  placement: 'Placement test',
  placementTeaser: 'Already know some Java?',
  placementLink: 'Take the placement test',
  placementLinkText: (questions: number) =>
    `${questions} questions, one per chapter. Skip what you already know.`,
  placementIntro:
    'One question per chapter. If you answer it correctly, you can mark the chapter as done at the end. Don’t guess – pick “I don’t know” instead.',
  chapter: 'Chapter',
  placementUnanswered: 'Open questions count as “I don’t know”.',
  dontKnow: 'I don’t know',
  evaluate: 'See results',
  placementResult: (known: number, total: number) =>
    `You already know your way around ${known} of ${total} chapters.`,
  known: 'you know this',
  toLearn: 'to learn',
  applyPlacement: (count: number) => `Mark ${count} ${count === 1 ? 'lesson' : 'lessons'} as done`,
  placementApplied: (count: number) =>
    `${count} ${count === 1 ? 'lesson was' : 'lessons were'} marked as done.`,
  startWith: 'Continue with',
  restartPlacement: 'Retake the test',
  placementAllKnown:
    'You answered every question correctly. Just browse the chapters that interest you.',
  /** Study time of a course part, from the summed reading time of its lessons (see STUDY_TIME_FACTOR). */
  duration: (readingMinutes: number) => {
    const minutes = studyMinutes(readingMinutes);
    return minutes < 60
      ? `about ${minutes} min`
      : `about ${(minutes / 60).toLocaleString('en', { maximumFractionDigits: 1 })} h`;
  },
  quickCourseHint:
    'The summary only shows the essentials. You can find the whole text under “Full”.',
  onThisPage: 'On this page',
  skipToContent: 'Skip to content',
  account: 'Account',
  accountIntro:
    'With an account (via Google, GitHub or email) your progress is saved automatically – completed lessons, quiz results, notes and bookmarks. Sign in on another device and everything is there.',
  signInGoogle: 'Sign in with Google',
  signInGithub: 'Sign in with GitHub',
  accountPrivacy:
    'Your email address, your progress and – if you sign in with Google or GitHub – your name there are stored. Details:',
  accountUnavailable:
    'Accounts aren’t set up on this site yet. You can move your progress via “Manage progress” on the home page.',
  courseUnavailable: 'This course isn’t open yet.',
  signingIn: 'Signing in …',
  signedInAs: (user: { name: string; email: string | null }) =>
    user.email && user.email !== user.name ? `Signed in as ${user.name} (${user.email})` : `Signed in as ${user.name}`,
  syncing: 'Syncing …',
  syncedAt: (time: string) => `Saved at ${time}`,
  syncError: 'Sync failed – it will try again once you’re back online.',
  syncHint:
    'Changes are saved automatically. Other devices get them the next time you open the site there.',
  syncNow: 'Sync now',
  signOut: 'Sign out',
  signOutHint: 'After signing out, your progress stays in this browser.',
  deleteAccount: 'Delete account',
  deleteAccountText:
    'Deletes your account and the progress stored in the cloud. The progress in this browser is kept.',
  deleteAccountConfirm: 'Permanently delete your account and the progress stored in the cloud?',
  accountDeleted: 'Your account and your cloud progress have been deleted.',
  signInError: (detail: string) => `That didn’t work: ${detail}`,
  toolAccountText: 'Your progress on every device.',
  signInShort: 'Sign in',
  accountOf: (name: string) => `Account: ${name}`,
  emailSignIn: 'Or sign in with email',
  emailSignUp: 'Create an account with email',
  email: 'Email address',
  password: 'Password',
  passwordHint: 'At least 8 characters.',
  signInAction: 'Sign in',
  signUpAction: 'Create account',
  switchToSignUp: 'No account yet? Sign up',
  switchToSignIn: 'Already have an account? Sign in',
  signUpNeedsInvite:
    'New accounts with email need an invitation link from the course admin – or sign in with Google or GitHub.',
  forgotPasswordHint: 'Forgot your password? Ask the course admin.',
  invitedTitle: 'You’re invited',
  invitedText: (email: string) =>
    `Create your account for ${email} with a password below – it is unlocked right away.`,
  invitedSocialHint: (email: string) =>
    `You can also sign in with Google or GitHub. If that account uses ${email}, it is unlocked right away too; with a different address, an admin has to approve it first.`,
  adminDashboard: 'Go to the admin dashboard',
  // Closed course (production): sign in, then an admin approves the account.
  signInTitle: 'Sign in',
  membersIntro:
    'This course is only open to approved members. Sign in with Google, GitHub or email – an admin then unlocks your account.',
  pendingTitle: 'Waiting for approval',
  pendingText:
    'Thanks for signing up! An admin still has to approve your account. Once that has happened, the course opens here – no need to sign in again.',
  checkAgain: 'Check again',
  stillPending: 'Not approved yet – please try again later.',
  rejectedTitle: 'No access',
  rejectedText: 'Your account has not been approved for this course. If you think this is a mistake, contact the admin of this course.',
  toCourse: 'Go to the course',
  // Landing page: the home page for visitors who can't open the course (yet).
  landingSignIn: 'Sign in to start learning',
  landingStatus: 'See the status of your account',
  landingAccess:
    'The course is open to approved members: sign in with Google, GitHub or email, and an admin unlocks your account.',
  landingFeaturesTitle: 'Why this course',
  landingFeatures: [
    {
      title: 'Real Java 25 in your browser',
      text: 'Every example runs on a real JDK. Change the code, press Run, see what happens – no installation needed to start.',
    },
    {
      title: 'Exercises that check themselves',
      text: 'Write the code, press Check and get instant feedback from hidden tests – with hints instead of just “wrong”.',
    },
    {
      title: 'Made for banking and insurance projects',
      text: 'Policies, premiums, claims and accounts instead of toy examples. Money is BigDecimal, and security and transactions get the weight they have in regulated finance.',
    },
    {
      title: 'From the basics to Spring Boot in production',
      text: 'Start with your first program, then Maven, Spring Boot, REST APIs, security, JPA, Docker and the cloud – the stack you’ll meet on client projects.',
    },
    {
      title: 'Short or full – your pace',
      text: 'Read the quick summaries to refresh what you know, or the full lessons to learn it properly. A placement test shows what you can skip.',
    },
    {
      title: 'Built to make it stick',
      text: 'Quizzes in every lesson, a review of the questions you got wrong, a cheat sheet, a glossary, notes and a certificate for each level.',
    },
  ],
  courseLoadError: (detail: string) => `The course could not be loaded: ${detail}`,
  pendingBadge: (count: number) => `${count} new`,
  cloudNotice: {
    'invite-other-email':
      'Your invitation is for another email address, so an admin still has to approve this account. To be unlocked right away, sign out and sign in with the invited address.',
    'invite-invalid':
      'This invitation link is not valid any more – it has expired or was already used. Ask the course admin for a new one.',
  },
  authErrors: {
    invalid_credentials: 'The email address or password is wrong.',
    user_already_exists: 'There is already an account for this email address. Sign in instead.',
    weak_password: 'This password is too weak. Use at least 8 characters.',
    email_address_invalid: 'This email address is not accepted.',
    signup_disabled: 'New accounts can’t be created right now.',
  },
  updateReady: 'A new version of the course is available.',
  updateReload: 'Reload',
  updateDismiss: 'Dismiss notice',

  // Exercises
  exercise: 'Exercise',
  startExercise: 'Start exercise',
  exerciseHint:
    'Opens the starter code in the editor. Press “Check” whenever you like – the ticks below show what already works. Your code is kept in this browser.',
  checks: 'Checks',
  checkSolution: 'Check',
  checking: 'Checking …',
  checkPrompt: 'Press Check to test your solution, or Run to try your program.',
  checksDone: 'Checks finished – see the checklist.',
  checkPassed: 'passed',
  checkFailed: 'not passed yet',
  checkPending: 'not checked yet',
  checksWaiting: 'Start the exercise and press “Check” – the results appear here.',
  checksPassed: (passed: number, total: number) => `${passed} of ${total} checks passed`,
  checksTimedOut: 'The checks ran too long – is there an endless loop?',
  checksCrashed: 'The checks did not finish – see the output for details.',
  notCompiling: (firstError: string) =>
    `Your code does not compile yet${firstError ? `: ${firstError}` : '.'}`,
  exerciseAllPassed: 'All checks passed – exercise solved!',
  exerciseSolved: 'Solved',
  showSolution: 'Show solution',
  hideSolution: 'Hide solution',

  search: 'Search',
  searchShortcut: 'Ctrl K',
  searchPlaceholder: 'Search lessons …',
  searchResults: 'Search results',
  searchHint: 'Search for terms like “record”, “ArrayList” or “switch”.',
  searchKeys: '↑ ↓ to select · Enter to open · Esc to close',
  searchNoResults: (query: string) => `No results for “${query}”.`,
  searchResultCount: (count: number) => `${count} ${count === 1 ? 'result' : 'results'}`,
  close: 'Close',
  transferTitle: 'Move to another device',
  transferHint:
    'Copy the code and paste it here on the other device – for example by sending it to yourself in a messenger. Notes and bookmarks are included.',
  copyCode: 'Copy code',
  codeCopied: 'Code copied!',
  yourCode: 'Your transfer code',
  pasteCode: 'Code from the other device',
  applyCode: 'Apply',
  codeInvalid: 'This is not a valid transfer code.',
  importConfirm: 'This replaces your current progress in this browser. Continue?',
  importDone: 'Progress applied.',
  notes: 'Notes & bookmarks',
  notesIntro:
    'Your bookmarked lessons and notes – stored in this browser and, if you are signed in, in your account.',
  bookmark: 'Bookmark lesson',
  bookmarked: 'Bookmarked',
  bookmarks: 'Bookmarks',
  noBookmarks: 'No bookmarks yet. Use “Bookmark lesson” at the top of any lesson.',
  removeBookmark: (title: string) => `Remove “${title}” from bookmarks`,
  myNotes: 'My notes',
  noteLabel: 'Your notes on this lesson',
  notePlaceholder: 'What do you want to remember?',
  noteSaved: 'Saved',
  noteHint: 'Saved automatically. You can find all notes under “Notes & bookmarks”.',
  noNotes: 'No notes yet. There is a notes field below every lesson.',
  editNote: (title: string) => `Edit note on “${title}”`,
  glossary: 'Glossary',
  glossaryIntro: 'Key terms explained briefly – with links to the lessons that tell you more.',
  glossaryFilter: 'Filter terms',
  glossaryCount: (count: number) => `${count} ${count === 1 ? 'term' : 'terms'}`,
  glossaryEmpty: (query: string) => `No term matches “${query}”.`,
  glossaryMore: 'Learn more:',
};

export type UiText = typeof UI_TEXT;
