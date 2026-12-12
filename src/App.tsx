import React, { useEffect, useMemo, useState } from 'react';
import {
  Award,
  BarChart3,
  BookOpen,
  CheckCircle2,
  ChevronLeft,
  Clock,
  Download,
  Edit3,
  FolderCode,
  Home,
  Library,
  Moon,
  Pause,
  Play,
  Plus,
  RotateCcw,
  Search,
  Settings,
  Sparkles,
  Square,
  Sun,
  Target,
  Trash2,
  User,
  UserPlus,
  Volume2,
} from 'lucide-react';
import {
  AppState,
  BookItem,
  GoalItem,
  NavTab,
  NoteItem,
  NoteType,
  ReadingSession,
  ReadingStatus,
  UserProfile,
} from './types';
import { formatClock, formatDurationFa, formatJalaliDate, toPersianDigits } from './utils/persian';
import { EmptyShelfArmchairArt, OpenBookWindowArt, QuillAndInkArt } from './components/EmptyIllustrations';
import {
  AddBookModal,
  AndroidProjectModal,
  CreateGoalModal,
  CreateNoteModal,
  CreateProfileModal,
} from './components/SecondaryModals';

const STORAGE_KEY = 'ketabkhaneh_production_state_v1';

const INITIAL_EMPTY_STATE: AppState = {
  theme: 'dark',
  persianDigits: true,
  fontScale: 1,
  profiles: [],
  activeProfileId: null,
  books: [],
  sessions: [],
  notes: [],
  goals: [],
  diary: [],
};

function loadInitialState(): AppState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return INITIAL_EMPTY_STATE;
    const parsed = JSON.parse(raw) as Partial<AppState>;
    return {
      ...INITIAL_EMPTY_STATE,
      ...parsed,
      profiles: Array.isArray(parsed.profiles) ? parsed.profiles : [],
      books: Array.isArray(parsed.books) ? parsed.books : [],
      sessions: Array.isArray(parsed.sessions) ? parsed.sessions : [],
      notes: Array.isArray(parsed.notes) ? parsed.notes : [],
      goals: Array.isArray(parsed.goals) ? parsed.goals : [],
      diary: Array.isArray(parsed.diary) ? parsed.diary : [],
    };
  } catch {
    return INITIAL_EMPTY_STATE;
  }
}

type SecondaryView =
  | null
  | 'stats'
  | 'goals'
  | 'settings'
  | 'search'
  | 'aurelius'
  | 'reading_room'
  | 'book_detail';

const STATUS_LABELS: Record<ReadingStatus, string> = {
  not_started: 'شروع نشده',
  currently_reading: 'در حال مطالعه',
  paused: 'متوقف‌شده',
  abandoned: 'نیمه‌تمام',
  completed: 'تمام شده',
};

const NOTE_TYPE_LABELS: Record<NoteType, string> = {
  personal_note: 'یادداشت شخصی',
  favorite_quotation: 'نقل‌قول محبوب',
  idea_reflection: 'ایده و برداشت',
  review: 'نقد و بررسی',
};

export default function App() {
  const [state, setState] = useState<AppState>(loadInitialState);
  const [activeTab, setActiveTab] = useState<NavTab>('home');
  const [secondaryView, setSecondaryView] = useState<SecondaryView>(null);
  const [selectedBookId, setSelectedBookId] = useState<string | null>(null);

  // Modals
  const [showAddBook, setShowAddBook] = useState(false);
  const [showCreateNote, setShowCreateNote] = useState(false);
  const [showCreateProfile, setShowCreateProfile] = useState(false);
  const [showCreateGoal, setShowCreateGoal] = useState(false);
  const [showAndroidModal, setShowAndroidModal] = useState(false);

  // Library & Notebook Filters
  const [libraryFilter, setLibraryFilter] = useState<'all' | 'reading' | 'completed' | 'favorites'>('all');
  const [libraryView, setLibraryView] = useState<'grid' | 'list'>('grid');
  const [noteFilter, setNoteFilter] = useState<'all' | NoteType>('all');
  const [goalsSubTab, setGoalsSubTab] = useState<'goals' | 'achievements'>('goals');

  // Timer state
  const [timerRunning, setTimerRunning] = useState(false);
  const [timerSeconds, setTimerSeconds] = useState(0);
  const [pomodoroMode, setPomodoroMode] = useState(false);
  const [timerBookId, setTimerBookId] = useState<string>('');
  const [pendingSessionConfirm, setPendingSessionConfirm] = useState(false);
  const [sessionPagesInput, setSessionPagesInput] = useState('');
  const [sessionNoteInput, setSessionNoteInput] = useState('');

  // Search & Aurelius & Ambience
  const [searchQuery, setSearchQuery] = useState('');
  const [aureliusInput, setAureliusInput] = useState('');
  const [aureliusMessages, setAureliusMessages] = useState<{ sender: string; text: string }[]>([
    {
      sender: 'اورلیوس',
      text: 'درود! من اورلیوس هستم؛ کتابدار و همراه آفلاین مطالعه شما. تمام پاسخ‌های من بر پایه داده‌های واقعی کتابخانه شما است.',
    },
  ]);
  const [rainLevel, setRainLevel] = useState(35);
  const [fireLevel, setFireLevel] = useState(20);
  const [readingSpace, setReadingSpace] = useState('کتابخانه جادویی');

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      // Ignore quota errors cleanly
    }
  }, [state]);

  useEffect(() => {
    const root = document.documentElement;
    if (state.theme === 'dark') {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
  }, [state.theme]);

  useEffect(() => {
    if (!timerRunning) return;
    const id = window.setInterval(() => {
      setTimerSeconds((prev) => prev + 1);
    }, 1000);
    return () => window.clearInterval(id);
  }, [timerRunning]);

  const activeProfile = useMemo(
    () => state.profiles.find((p) => p.id === state.activeProfileId) ?? state.profiles[0] ?? null,
    [state.profiles, state.activeProfileId]
  );

  const currentPid = activeProfile?.id ?? '__anonymous__';

  const profileBooks = useMemo(
    () => state.books.filter((b) => b.profileId === currentPid),
    [state.books, currentPid]
  );
  const profileSessions = useMemo(
    () => state.sessions.filter((s) => s.profileId === currentPid),
    [state.sessions, currentPid]
  );
  const profileNotes = useMemo(
    () => state.notes.filter((n) => n.profileId === currentPid && !n.isTrashed),
    [state.notes, currentPid]
  );
  const profileGoals = useMemo(
    () => state.goals.filter((g) => g.profileId === currentPid),
    [state.goals, currentPid]
  );
  const profileDiary = useMemo(
    () => state.diary.filter((d) => d.profileId === currentPid),
    [state.diary, currentPid]
  );

  // Genuine statistics strictly calculated from real stored records
  const stats = useMemo(() => {
    const todayStr = new Date().toDateString();
    const todaySessions = profileSessions.filter((s) => new Date(s.startedAt).toDateString() === todayStr);
    const totalPages = profileSessions.reduce((acc, s) => acc + s.pagesRead, 0);
    const totalSeconds = profileSessions.reduce((acc, s) => acc + s.durationSeconds, 0);
    const pagesToday = todaySessions.reduce((acc, s) => acc + s.pagesRead, 0);
    const secondsToday = todaySessions.reduce((acc, s) => acc + s.durationSeconds, 0);
    const completedBooks = profileBooks.filter((b) => b.status === 'completed').length;
    const distinctGenres = new Set(profileBooks.map((b) => b.genre).filter(Boolean)).size;

    const unlockedKeys: string[] = [];
    if (completedBooks >= 1) unlockedKeys.push('first_book');
    if (totalPages >= 100) unlockedKeys.push('pages_100');
    if (totalPages >= 500) unlockedKeys.push('pages_500');
    if (distinctGenres >= 3) unlockedKeys.push('genres_3');
    if (profileNotes.length >= 1) unlockedKeys.push('first_note');
    if (profileNotes.filter((n) => n.type === 'favorite_quotation').length >= 5) unlockedKeys.push('quotes_5');

    return {
      totalBooks: profileBooks.length,
      completedBooks,
      totalPages,
      totalSeconds,
      pagesToday,
      secondsToday,
      streakDays: todaySessions.length > 0 ? 1 : 0,
      unlockedKeys,
    };
  }, [profileBooks, profileSessions, profileNotes]);

  const currentReadingBook = useMemo(
    () => profileBooks.find((b) => b.status === 'currently_reading') ?? null,
    [profileBooks]
  );

  const selectedBook = useMemo(
    () => profileBooks.find((b) => b.id === selectedBookId) ?? null,
    [profileBooks, selectedBookId]
  );

  const n = (val: string | number) => toPersianDigits(val, state.persianDigits);

  const handleCreateProfile = (displayName: string, nickname: string, style: 'magical' | 'modern') => {
    const profile: UserProfile = {
      id: `prof_${Date.now()}`,
      displayName,
      nickname,
      style,
      createdAt: Date.now(),
    };
    setState((prev) => {
      // If user already added records while anonymous, keep profile isolated cleanly
      return {
        ...prev,
        profiles: [...prev.profiles, profile],
        activeProfileId: profile.id,
      };
    });
    setShowCreateProfile(false);
  };

  const handleAddBook = (data: {
    title: string;
    author: string;
    totalPages: number;
    genre: string;
    isbn: string;
    format: BookItem['format'];
    coverDataUrl?: string;
  }) => {
    const newBook: BookItem = {
      id: `book_${Date.now()}`,
      profileId: currentPid,
      title: data.title,
      author: data.author,
      genre: data.genre,
      isbn: data.isbn,
      format: data.format,
      totalPages: data.totalPages,
      currentPage: 0,
      coverDataUrl: data.coverDataUrl,
      status: 'currently_reading',
      isFavorite: false,
      rating: 0,
      createdAt: Date.now(),
    };
    setState((prev) => ({
      ...prev,
      books: [newBook, ...prev.books],
      diary: [
        { id: `d_${Date.now()}`, profileId: currentPid, title: `افزودن کتاب «${data.title}»`, createdAt: Date.now() },
        ...prev.diary,
      ],
    }));
    setShowAddBook(false);
  };

  const handleConfirmSession = (e: React.FormEvent) => {
    e.preventDefault();
    const pages = Math.max(0, parseInt(sessionPagesInput || '0', 10) || 0);
    const linkedBook = profileBooks.find((b) => b.id === timerBookId) ?? null;
    const newSession: ReadingSession = {
      id: `sess_${Date.now()}`,
      profileId: currentPid,
      bookId: linkedBook?.id ?? null,
      bookTitle: linkedBook?.title ?? 'مطالعه آزاد',
      pagesRead: pages,
      durationSeconds: timerSeconds,
      wasPomodoro: pomodoroMode,
      note: sessionNoteInput.trim(),
      startedAt: Date.now(),
    };

    setState((prev) => {
      const updatedBooks = prev.books.map((b) => {
        if (!linkedBook || b.id !== linkedBook.id) return b;
        const nextPage = b.totalPages > 0 ? Math.min(b.totalPages, b.currentPage + pages) : b.currentPage + pages;
        const finished = b.totalPages > 0 && nextPage >= b.totalPages;
        return {
          ...b,
          currentPage: nextPage,
          status: finished ? ('completed' as const) : ('currently_reading' as const),
        };
      });
      return {
        ...prev,
        books: updatedBooks,
        sessions: [newSession, ...prev.sessions],
        diary: [
          {
            id: `d_${Date.now()}`,
            profileId: currentPid,
            title: `ثبت جلسه مطالعه (${n(pages)} صفحه${linkedBook ? ` از ${linkedBook.title}` : ''})`,
            createdAt: Date.now(),
          },
          ...prev.diary,
        ],
      };
    });

    setPendingSessionConfirm(false);
    setTimerRunning(false);
    setTimerSeconds(0);
    setSessionPagesInput('');
    setSessionNoteInput('');
  };

  const handleSaveNote = (data: {
    type: NoteType;
    content: string;
    bookTitle: string;
    authorName: string;
    tags: string[];
  }) => {
    const item: NoteItem = {
      id: `note_${Date.now()}`,
      profileId: currentPid,
      type: data.type,
      content: data.content,
      bookTitle: data.bookTitle,
      authorName: data.authorName,
      tags: data.tags,
      isTrashed: false,
      createdAt: Date.now(),
    };
    setState((prev) => ({
      ...prev,
      notes: [item, ...prev.notes],
    }));
    setShowCreateNote(false);
  };

  const handleAddGoal = (title: string, type: GoalItem['type'], targetValue: number) => {
    const g: GoalItem = {
      id: `goal_${Date.now()}`,
      profileId: currentPid,
      title,
      type,
      targetValue,
      isActive: true,
    };
    setState((prev) => ({ ...prev, goals: [g, ...prev.goals] }));
    setShowCreateGoal(false);
  };

  const handleAskAurelius = (e: React.FormEvent) => {
    e.preventDefault();
    if (!aureliusInput.trim()) return;
    const q = aureliusInput.trim();
    let reply = '';
    if (profileBooks.length === 0 && profileNotes.length === 0) {
      reply =
        'کتابخانه شما هنوز خالی است. نخستین کتاب خود را اضافه کنید تا آمار واقعی و پیشنهادهای شخصی‌سازی‌شده بر پایه کتاب‌هایتان آماده شود.';
    } else if (q.includes('آمار') || q.includes('صفحه')) {
      reply = `بر اساس فعالیت ثبت‌شده شما: ${n(stats.totalBooks)} کتاب در کتابخانه، ${n(stats.totalPages)} صفحه مطالعه‌شده و ${n(stats.completedBooks)} کتاب تمام‌شده دارید.`;
    } else {
      const nextUnread = profileBooks.find((b) => b.status === 'currently_reading' || b.status === 'not_started');
      reply = nextUnread
        ? `پیشنهاد می‌کنم مطالعه کتاب «${nextUnread.title}» را ادامه دهید.`
        : 'تمام کتاب‌های فعلی شما تکمیل شده‌اند؛ زمان افزودن یک کتاب تازه فرا رسیده است.';
    }
    setAureliusMessages((prev) => [...prev, { sender: 'شما', text: q }, { sender: 'اورلیوس', text: reply }]);
    setAureliusInput('');
  };

  const handleExportJson = () => {
    const payload = JSON.stringify(
      {
        exportedAt: new Date().toISOString(),
        profile: activeProfile?.displayName ?? 'کاربر',
        books: profileBooks,
        notes: profileNotes,
        sessions: profileSessions,
        goals: profileGoals,
      },
      null,
      2
    );
    const blob = new Blob([payload], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `ketabkhaneh-backup-${Date.now()}.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  const filteredBooks = useMemo(() => {
    return profileBooks.filter((b) => {
      if (libraryFilter === 'reading') return b.status === 'currently_reading';
      if (libraryFilter === 'completed') return b.status === 'completed';
      if (libraryFilter === 'favorites') return b.isFavorite;
      return true;
    });
  }, [profileBooks, libraryFilter]);

  const filteredNotes = useMemo(() => {
    if (noteFilter === 'all') return profileNotes;
    return profileNotes.filter((item) => item.type === noteFilter);
  }, [profileNotes, noteFilter]);

  const searchResults = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return { books: [], notes: [], summary: '' };
    if (q.includes('هنوز نخوانده')) {
      return {
        books: profileBooks.filter((b) => b.status === 'not_started'),
        notes: [],
        summary: 'نتایج هوشمند برای کتاب‌های شروع‌نشده',
      };
    }
    return {
      books: profileBooks.filter(
        (b) =>
          b.title.toLowerCase().includes(q) ||
          b.author.toLowerCase().includes(q) ||
          b.genre.toLowerCase().includes(q)
      ),
      notes: profileNotes.filter(
        (item) =>
          item.content.toLowerCase().includes(q) ||
          item.bookTitle.toLowerCase().includes(q) ||
          item.tags.some((t) => t.toLowerCase().includes(q))
      ),
      summary: '',
    };
  }, [searchQuery, profileBooks, profileNotes]);

  const todayJalali = formatJalaliDate(Date.now(), state.persianDigits);

  const openTab = (tab: NavTab) => {
    setSecondaryView(null);
    setActiveTab(tab);
  };

  return (
    <div
      className="min-h-screen bg-[var(--bg-canvas)] text-[var(--text-primary)] transition-colors duration-200"
      style={{ fontSize: `${state.fontScale * 100}%` }}
    >
      {/* Top Desktop Navigation & Brand Bar (3-zone contract) */}
      <header className="sticky top-0 z-30 border-b border-[var(--border-hairline)] bg-[var(--bg-canvas)]/90 backdrop-blur-md">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-8 px-4 py-3 sm:px-6">
          <button
            onClick={() => openTab('home')}
            className="flex shrink-0 items-center gap-2.5 text-lg font-bold tracking-tight text-[var(--text-primary)] whitespace-nowrap"
          >
            <BookOpen className="h-5 w-5 text-[var(--accent-gold)]" />
            <span>کتابخانه</span>
          </button>

          <nav className="hidden items-center gap-6 text-sm font-medium text-[var(--text-secondary)] md:flex">
            {(
              [
                ['home', 'خانه'],
                ['library', 'کتابخانه'],
                ['timer', 'مطالعه'],
                ['notebook', 'دفترچه'],
                ['profile', 'پروفایل'],
              ] as const
            ).map(([tab, label]) => (
              <button
                key={tab}
                onClick={() => openTab(tab)}
                className={`whitespace-nowrap shrink-0 py-1 transition-colors ${
                  activeTab === tab && !secondaryView
                    ? 'border-b-2 border-[var(--accent-gold)] text-[var(--accent-gold)]'
                    : 'hover:text-[var(--text-primary)]'
                }`}
              >
                {label}
              </button>
            ))}
          </nav>

          <div className="flex shrink-0 items-center gap-2">
            <button
              onClick={() => setShowAndroidModal(true)}
              className="flex min-h-[40px] items-center gap-2 rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] px-3 py-1.5 text-xs font-medium text-[var(--accent-gold)] whitespace-nowrap shrink-0 hover:bg-[var(--bg-elevated)]"
            >
              <FolderCode className="h-4 w-4" />
              <span>سورس اندروید</span>
            </button>
          </div>
        </div>
      </header>

      {/* Main Content Container */}
      <main className="mx-auto max-w-6xl px-4 pb-24 pt-5 sm:px-6 md:pb-12">
        {/* SECONDARY VIEWS */}
        {secondaryView === 'search' && (
          <section className="space-y-4">
            <div className="flex items-center gap-3">
              <button
                onClick={() => setSecondaryView(null)}
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)]"
                aria-label="بازگشت"
              >
                <ChevronLeft className="h-5 w-5 rotate-180" />
              </button>
              <div className="relative flex-1">
                <Search className="pointer-events-none absolute right-3.5 top-3.5 h-4 w-4 text-[var(--text-secondary)]" />
                <input
                  autoFocus
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  placeholder="جستجو در کتاب‌ها، یادداشت‌ها، یا عبارت‌هایی مثل «هنوز نخوانده‌ام»..."
                  className="w-full rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] py-3 pl-4 pr-10 text-sm outline-none focus:border-[var(--accent-gold)]"
                />
              </div>
            </div>

            {searchResults.summary && (
              <p className="text-xs font-medium text-[var(--accent-gold)]">{searchResults.summary}</p>
            )}

            {!searchQuery.trim() ? (
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-8 text-center">
                <p className="text-sm text-[var(--text-secondary)]">
                  عبارت مورد نظر خود را تایپ کنید تا بین کتاب‌ها، نویسندگان و یادداشت‌ها جستجو شود.
                </p>
              </div>
            ) : searchResults.books.length === 0 && searchResults.notes.length === 0 ? (
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-8 text-center">
                <p className="text-sm font-medium text-[var(--text-primary)]">نتیجه‌ای یافت نشد</p>
              </div>
            ) : (
              <div className="grid gap-3 md:grid-cols-2">
                {searchResults.books.map((book) => (
                  <button
                    key={book.id}
                    onClick={() => {
                      setSelectedBookId(book.id);
                      setSecondaryView('book_detail');
                    }}
                    className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4 text-right"
                  >
                    <div className="font-semibold">{book.title}</div>
                    <div className="mt-1 text-xs text-[var(--text-secondary)]">{book.author || 'بدون نویسنده'}</div>
                  </button>
                ))}
                {searchResults.notes.map((note) => (
                  <div key={note.id} className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4">
                    <div className="text-xs text-[var(--accent-gold)]">{NOTE_TYPE_LABELS[note.type]}</div>
                    <div className="mt-1 text-sm">{note.content}</div>
                  </div>
                ))}
              </div>
            )}
          </section>
        )}

        {secondaryView === 'stats' && (
          <section className="space-y-5">
            <div className="flex items-center gap-3">
              <button
                onClick={() => setSecondaryView(null)}
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)]"
                aria-label="بازگشت"
              >
                <ChevronLeft className="h-5 w-5 rotate-180" />
              </button>
              <h1 className="text-xl font-bold">آمار و تحلیل‌ها</h1>
            </div>

            {profileSessions.length === 0 && profileBooks.length === 0 ? (
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-8 text-center">
                <BarChart3 className="mx-auto mb-3 h-10 w-10 text-[var(--text-secondary)]" />
                <h2 className="text-base font-semibold">هنوز داده‌ای برای نمایش وجود ندارد</h2>
                <p className="mt-1 text-xs text-[var(--text-secondary)]">
                  با مطالعه بیشتر و ثبت جلسات واقعی، آمار شما اینجا نمایش داده می‌شود.
                </p>
              </div>
            ) : null}

            <div className="grid grid-cols-3 gap-3">
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4 text-center">
                <div className="tabular-nums text-2xl font-bold text-[var(--accent-gold)]">{n(stats.totalBooks)}</div>
                <div className="mt-1 text-xs text-[var(--text-secondary)]">کتاب‌ها</div>
              </div>
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4 text-center">
                <div className="tabular-nums text-2xl font-bold text-[var(--accent-gold)]">
                  {n(Math.floor(stats.totalSeconds / 3600))}
                </div>
                <div className="mt-1 text-xs text-[var(--text-secondary)]">ساعت مطالعه</div>
              </div>
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4 text-center">
                <div className="tabular-nums text-2xl font-bold text-[var(--accent-gold)]">{n(stats.totalPages)}</div>
                <div className="mt-1 text-xs text-[var(--text-secondary)]">صفحات</div>
              </div>
            </div>
          </section>
        )}

        {secondaryView === 'goals' && (
          <section className="space-y-5">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-3">
                <button
                  onClick={() => setSecondaryView(null)}
                  className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)]"
                  aria-label="بازگشت"
                >
                  <ChevronLeft className="h-5 w-5 rotate-180" />
                </button>
                <h1 className="text-xl font-bold">اهداف و دستاوردها</h1>
              </div>
              <button
                onClick={() => setShowCreateGoal(true)}
                className="flex items-center gap-1.5 rounded-xl bg-[var(--accent-gold)] px-4 py-2 text-xs font-semibold text-[var(--bg-canvas)]"
              >
                <Plus className="h-4 w-4" />
                <span>هدف جدید</span>
              </button>
            </div>

            <div className="inline-flex gap-1 rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-1">
              <button
                onClick={() => setGoalsSubTab('goals')}
                className={`rounded-lg px-4 py-1.5 text-xs font-medium ${
                  goalsSubTab === 'goals' ? 'bg-[var(--accent-gold)] text-[var(--bg-canvas)]' : 'text-[var(--text-secondary)]'
                }`}
              >
                اهداف
              </button>
              <button
                onClick={() => setGoalsSubTab('achievements')}
                className={`rounded-lg px-4 py-1.5 text-xs font-medium ${
                  goalsSubTab === 'achievements'
                    ? 'bg-[var(--accent-gold)] text-[var(--bg-canvas)]'
                    : 'text-[var(--text-secondary)]'
                }`}
              >
                دستاوردها
              </button>
            </div>

            {goalsSubTab === 'goals' ? (
              profileGoals.length === 0 ? (
                <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-10 text-center">
                  <Target className="mx-auto mb-3 h-12 w-12 text-[var(--accent-gold)]" />
                  <h2 className="text-base font-bold">هنوز هدفی تعریف نکرده‌اید</h2>
                  <p className="mt-1 text-xs text-[var(--text-secondary)]">یک هدف جدید برای خود تعیین کنید</p>
                  <button
                    onClick={() => setShowCreateGoal(true)}
                    className="mt-5 rounded-full bg-[var(--accent-gold)] px-6 py-2.5 text-sm font-semibold text-[var(--bg-canvas)]"
                  >
                    + ساخت هدف جدید
                  </button>
                </div>
              ) : (
                <div className="grid gap-3 md:grid-cols-2">
                  {profileGoals.map((goal) => (
                    <div key={goal.id} className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4">
                      <div className="font-semibold">{goal.title}</div>
                      <div className="tabular-nums mt-1 text-xs text-[var(--accent-gold)]">
                        هدف: {n(goal.targetValue)}
                      </div>
                    </div>
                  ))}
                </div>
              )
            ) : (
              <div className="grid gap-3 md:grid-cols-2">
                {[
                  ['first_book', 'نخستین کتاب تمام‌شده', 'اتمام اولین کتاب'],
                  ['pages_100', 'صد صفحه نخست', 'مطالعه ۱۰۰ صفحه واقعی'],
                  ['pages_500', 'پانصد صفحه دانش', 'مطالعه ۵۰۰ صفحه واقعی'],
                  ['genres_3', 'تنوع ذائقه', 'ثبت کتاب در ۳ ژانر'],
                  ['first_note', 'نویسنده حاشیه‌ها', 'ثبت اولین یادداشت'],
                  ['quotes_5', 'گنجینه نقل‌قول‌ها', 'ذخیره ۵ نقل‌قول محبوب'],
                ].map(([key, title, desc]) => {
                  const unlocked = stats.unlockedKeys.includes(key);
                  return (
                    <div
                      key={key}
                      className="flex items-center justify-between rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4"
                    >
                      <div>
                        <div className={`font-semibold ${unlocked ? 'text-[var(--accent-gold)]' : ''}`}>{title}</div>
                        <div className="text-xs text-[var(--text-secondary)]">{desc}</div>
                      </div>
                      <Award className={`h-5 w-5 ${unlocked ? 'text-[var(--accent-gold)]' : 'text-[var(--text-secondary)]/40'}`} />
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        )}

        {secondaryView === 'settings' && (
          <section className="space-y-4">
            <div className="flex items-center gap-3">
              <button
                onClick={() => setSecondaryView(null)}
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)]"
                aria-label="بازگشت"
              >
                <ChevronLeft className="h-5 w-5 rotate-180" />
              </button>
              <h1 className="text-xl font-bold">تنظیمات</h1>
            </div>

            <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5 space-y-4">
              <h2 className="font-semibold">ظاهر و نما</h2>
              <div className="flex items-center justify-between">
                <span className="text-sm text-[var(--text-secondary)]">حالت نمایش</span>
                <div className="inline-flex gap-1 rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] p-1">
                  <button
                    onClick={() => setState((p) => ({ ...p, theme: 'light' }))}
                    className={`rounded-lg px-4 py-1.5 text-xs font-medium ${
                      state.theme === 'light' ? 'bg-[var(--accent-gold)] text-[var(--bg-canvas)]' : 'text-[var(--text-secondary)]'
                    }`}
                  >
                    روشن
                  </button>
                  <button
                    onClick={() => setState((p) => ({ ...p, theme: 'dark' }))}
                    className={`rounded-lg px-4 py-1.5 text-xs font-medium ${
                      state.theme === 'dark' ? 'bg-[var(--accent-gold)] text-[var(--bg-canvas)]' : 'text-[var(--text-secondary)]'
                    }`}
                  >
                    تاریک
                  </button>
                </div>
              </div>

              <div className="flex items-center justify-between">
                <span className="text-sm text-[var(--text-secondary)]">اعداد فارسی</span>
                <button
                  onClick={() => setState((p) => ({ ...p, persianDigits: !p.persianDigits }))}
                  className={`rounded-xl border px-4 py-1.5 text-xs font-medium ${
                    state.persianDigits
                      ? 'border-[var(--accent-gold)] bg-[var(--accent-gold)] text-[var(--bg-canvas)]'
                      : 'border-[var(--border-hairline)] bg-[var(--bg-elevated)]'
                  }`}
                >
                  {state.persianDigits ? 'فعال' : 'انگلیسی'}
                </button>
              </div>

              <div>
                <div className="mb-1 flex justify-between text-xs text-[var(--text-secondary)]">
                  <span>اندازه فونت</span>
                  <span className="tabular-nums">{n(Math.round(state.fontScale * 100))}٪</span>
                </div>
                <input
                  type="range"
                  min={0.9}
                  max={1.2}
                  step={0.05}
                  value={state.fontScale}
                  onChange={(e) => setState((p) => ({ ...p, fontScale: parseFloat(e.target.value) }))}
                  className="w-full accent-[var(--accent-gold)]"
                />
              </div>
            </div>

            <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5 flex items-center justify-between">
              <div>
                <div className="font-semibold">پشتیبان‌گیری و خروجی JSON</div>
                <div className="text-xs text-[var(--text-secondary)]">دریافت فایل کامل داده‌های پروفایل فعال</div>
              </div>
              <button
                onClick={handleExportJson}
                className="flex items-center gap-2 rounded-xl bg-[var(--accent-gold)] px-4 py-2 text-xs font-semibold text-[var(--bg-canvas)]"
              >
                <Download className="h-4 w-4" />
                <span>خروجی</span>
              </button>
            </div>
          </section>
        )}

        {secondaryView === 'aurelius' && (
          <section className="space-y-4">
            <div className="flex items-center gap-3">
              <button
                onClick={() => setSecondaryView(null)}
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)]"
                aria-label="بازگشت"
              >
                <ChevronLeft className="h-5 w-5 rotate-180" />
              </button>
              <h1 className="text-xl font-bold">اورلیوس — همراه مطالعه آفلاین</h1>
            </div>

            <div className="space-y-3 rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4">
              {aureliusMessages.map((msg, i) => (
                <div key={i} className="rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] p-3.5">
                  <div className="text-xs font-semibold text-[var(--accent-gold)]">{msg.sender}</div>
                  <p className="mt-1 text-sm leading-7">{msg.text}</p>
                </div>
              ))}
            </div>

            <form onSubmit={handleAskAurelius} className="flex gap-2">
              <input
                value={aureliusInput}
                onChange={(e) => setAureliusInput(e.target.value)}
                placeholder="درباره آمار یا پیشنهاد کتاب از اورلیوس بپرسید..."
                className="flex-1 rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] px-4 py-3 text-sm outline-none focus:border-[var(--accent-gold)]"
              />
              <button
                type="submit"
                className="rounded-xl bg-[var(--accent-gold)] px-5 py-3 text-sm font-semibold text-[var(--bg-canvas)]"
              >
                ارسال
              </button>
            </form>
          </section>
        )}

        {secondaryView === 'reading_room' && (
          <section className="space-y-4">
            <div className="flex items-center gap-3">
              <button
                onClick={() => setSecondaryView(null)}
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)]"
                aria-label="بازگشت"
              >
                <ChevronLeft className="h-5 w-5 rotate-180" />
              </button>
              <h1 className="text-xl font-bold">اتاق مطالعه و فضای صوتی</h1>
            </div>
            <div className="grid gap-4 md:grid-cols-2">
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5 space-y-2">
                <div className="font-semibold">انتخاب فضا</div>
                {['کتابخانه جادویی', 'اتاق مطالعه بارانی', 'مطالعه‌گاه کلاسیک', 'رصدخانه شب'].map((sp) => (
                  <button
                    key={sp}
                    onClick={() => setReadingSpace(sp)}
                    className={`block w-full rounded-xl border px-4 py-2.5 text-right text-sm ${
                      readingSpace === sp
                        ? 'border-[var(--accent-gold)] bg-[var(--accent-gold)]/15 text-[var(--accent-gold)]'
                        : 'border-[var(--border-hairline)] bg-[var(--bg-elevated)]'
                    }`}
                  >
                    {sp}
                  </button>
                ))}
              </div>
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5 space-y-4">
                <div className="flex items-center gap-2 font-semibold">
                  <Volume2 className="h-4 w-4 text-[var(--accent-gold)]" />
                  <span>ترکیب صداهای آرامش‌بخش</span>
                </div>
                <div>
                  <div className="flex justify-between text-xs text-[var(--text-secondary)]">
                    <span>باران</span>
                    <span className="tabular-nums">{n(rainLevel)}٪</span>
                  </div>
                  <input
                    type="range"
                    value={rainLevel}
                    onChange={(e) => setRainLevel(Number(e.target.value))}
                    className="w-full accent-[var(--accent-gold)]"
                  />
                </div>
                <div>
                  <div className="flex justify-between text-xs text-[var(--text-secondary)]">
                    <span>شومینه</span>
                    <span className="tabular-nums">{n(fireLevel)}٪</span>
                  </div>
                  <input
                    type="range"
                    value={fireLevel}
                    onChange={(e) => setFireLevel(Number(e.target.value))}
                    className="w-full accent-[var(--accent-gold)]"
                  />
                </div>
              </div>
            </div>
          </section>
        )}

        {secondaryView === 'book_detail' && selectedBook && (
          <section className="space-y-4">
            <div className="flex items-center justify-between">
              <button
                onClick={() => setSecondaryView(null)}
                className="flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)]"
                aria-label="بازگشت"
              >
                <ChevronLeft className="h-5 w-5 rotate-180" />
              </button>
              <button
                onClick={() => {
                  setState((p) => ({ ...p, books: p.books.filter((b) => b.id !== selectedBook.id) }));
                  setSecondaryView(null);
                }}
                className="flex items-center gap-1 rounded-xl border border-[var(--border-hairline)] px-3 py-2 text-xs text-red-400"
              >
                <Trash2 className="h-4 w-4" />
                <span>حذف کتاب</span>
              </button>
            </div>

            <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-6">
              <div className="flex flex-col gap-5 sm:flex-row sm:items-center">
                <div className="h-40 w-28 shrink-0 overflow-hidden rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] flex items-center justify-center">
                  {selectedBook.coverDataUrl ? (
                    <img src={selectedBook.coverDataUrl} alt={selectedBook.title} className="h-full w-full object-cover" />
                  ) : (
                    <BookOpen className="h-8 w-8 text-[var(--accent-gold)]" />
                  )}
                </div>
                <div className="flex-1 space-y-2">
                  <h1 className="text-xl font-bold">{selectedBook.title}</h1>
                  <p className="text-sm text-[var(--text-secondary)]">{selectedBook.author || 'نویسنده ثبت نشده'}</p>
                  <div className="text-xs text-[var(--accent-gold)]">
                    {STATUS_LABELS[selectedBook.status]} {selectedBook.genre ? `· ${selectedBook.genre}` : ''}
                  </div>
                  <div className="pt-2">
                    <div className="h-2 w-full overflow-hidden rounded-full bg-[var(--bg-elevated)]">
                      <div
                        className="h-full bg-[var(--accent-gold)]"
                        style={{
                          width: `${
                            selectedBook.totalPages > 0
                              ? Math.min(100, Math.round((selectedBook.currentPage / selectedBook.totalPages) * 100))
                              : 0
                          }%`,
                        }}
                      />
                    </div>
                    <div className="tabular-nums mt-1.5 text-xs text-[var(--text-secondary)]">
                      صفحه {n(selectedBook.currentPage)} از {n(selectedBook.totalPages)}
                    </div>
                  </div>
                  <div className="flex flex-wrap gap-2 pt-2">
                    <button
                      onClick={() => {
                        setTimerBookId(selectedBook.id);
                        setSecondaryView(null);
                        setActiveTab('timer');
                      }}
                      className="rounded-xl bg-[var(--accent-gold)] px-4 py-2 text-xs font-semibold text-[var(--bg-canvas)]"
                    >
                      ادامه مطالعه با تایمر
                    </button>
                    <button
                      onClick={() => {
                        setState((p) => ({
                          ...p,
                          books: p.books.map((b) =>
                            b.id === selectedBook.id
                              ? { ...b, status: b.status === 'completed' ? 'currently_reading' : 'completed' }
                              : b
                          ),
                        }));
                      }}
                      className="rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-4 py-2 text-xs"
                    >
                      {selectedBook.status === 'completed' ? 'شروع مجدد' : 'علامت تکمیل'}
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </section>
        )}

        {/* PRIMARY TABS */}
        {!secondaryView && activeTab === 'home' && (
          <div className="space-y-6">
            {/* Greeting & Controls Row */}
            <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5">
              <div className="flex flex-wrap items-center justify-between gap-4">
                <button
                  onClick={() => openTab('profile')}
                  className="flex items-center gap-3 text-right"
                >
                  <div className="flex h-12 w-12 items-center justify-center rounded-full border border-[var(--accent-gold)]/50 bg-[var(--bg-elevated)]">
                    <User className="h-5 w-5 text-[var(--accent-gold)]" />
                  </div>
                  <div>
                    <div className="text-lg font-bold">
                      {activeProfile ? `سلام، ${activeProfile.displayName}` : 'سلام!'}
                    </div>
                    <div className="text-xs text-[var(--text-secondary)]">
                      {activeProfile ? todayJalali : 'به دنیای کتاب‌ها خوش آمدید'}
                    </div>
                  </div>
                </button>

                <div className="flex items-center gap-2">
                  <button
                    onClick={() => setSecondaryView('aurelius')}
                    className="flex min-h-[42px] min-w-[42px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] text-[var(--accent-gold)]"
                    aria-label="اورلیوس"
                    title="همراه مطالعه اورلیوس"
                  >
                    <Sparkles className="h-4 w-4" />
                  </button>
                  <button
                    onClick={() => setState((p) => ({ ...p, theme: p.theme === 'dark' ? 'light' : 'dark' }))}
                    className="flex min-h-[42px] min-w-[42px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] text-[var(--accent-gold)]"
                    aria-label="تغییر پوسته"
                  >
                    {state.theme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
                  </button>
                </div>
              </div>

              {/* Search trigger */}
              <button
                onClick={() => setSecondaryView('search')}
                className="mt-4 flex w-full items-center gap-3 rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-4 py-3 text-right text-sm text-[var(--text-secondary)]"
              >
                <Search className="h-4 w-4" />
                <span>جستجو در کتاب‌ها، یادداشت‌ها و ...</span>
              </button>

              {/* Quick Actions */}
              <div className="mt-4 grid grid-cols-4 gap-2.5">
                {(
                  [
                    ['library', 'کتابخانه', Library],
                    ['timer', 'تایمر مطالعه', Clock],
                    ['notebook', 'دفترچه', Edit3],
                    ['profile', 'پروفایل', User],
                  ] as const
                ).map(([tab, label, Icon]) => (
                  <button
                    key={tab}
                    onClick={() => openTab(tab)}
                    className="flex flex-col items-center justify-center gap-1.5 rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] py-3 text-xs font-medium hover:border-[var(--accent-gold)]/50"
                  >
                    <Icon className="h-5 w-5 text-[var(--accent-gold)]" />
                    <span className="truncate">{label}</span>
                  </button>
                ))}
              </div>
            </div>

            {profileBooks.length === 0 ? (
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] px-6 py-12 text-center">
                <OpenBookWindowArt className="mx-auto mb-4 h-44 w-52" />
                <h1 className="text-xl font-bold">هنوز کتابی اضافه نکرده‌اید</h1>
                <p className="mx-auto mt-2 max-w-md text-sm text-[var(--text-secondary)]">
                  اولین کتاب خود را به کتابخانه اضافه کنید تا مسیر مطالعه، آمار واقعی و دفترچه یادداشت شما شکل بگیرد.
                </p>
                <button
                  onClick={() => setShowAddBook(true)}
                  className="mt-6 inline-flex items-center gap-2 rounded-full bg-[var(--accent-gold)] px-6 py-3 text-sm font-semibold text-[var(--bg-canvas)]"
                >
                  <Plus className="h-4 w-4" />
                  <span>افزودن کتاب</span>
                </button>
              </div>
            ) : (
              <div className="grid gap-6 lg:grid-cols-3">
                <div className="space-y-6 lg:col-span-2">
                  {currentReadingBook && (
                    <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5">
                      <div className="flex flex-col gap-5 sm:flex-row sm:items-center">
                        <div className="h-40 w-28 shrink-0 overflow-hidden rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] flex items-center justify-center">
                          {currentReadingBook.coverDataUrl ? (
                            <img
                              src={currentReadingBook.coverDataUrl}
                              alt={currentReadingBook.title}
                              className="h-full w-full object-cover"
                            />
                          ) : (
                            <BookOpen className="h-8 w-8 text-[var(--accent-gold)]" />
                          )}
                        </div>
                        <div className="flex-1 space-y-2.5">
                          <h2 className="text-xl font-bold">{currentReadingBook.title}</h2>
                          <p className="text-sm text-[var(--text-secondary)]">{currentReadingBook.author}</p>
                          <div className="h-2 w-full overflow-hidden rounded-full bg-[var(--bg-elevated)]">
                            <div
                              className="h-full bg-[var(--accent-gold)]"
                              style={{
                                width: `${
                                  currentReadingBook.totalPages > 0
                                    ? Math.min(
                                        100,
                                        Math.round((currentReadingBook.currentPage / currentReadingBook.totalPages) * 100)
                                      )
                                    : 0
                                }%`,
                              }}
                            />
                          </div>
                          <div className="tabular-nums text-xs text-[var(--text-secondary)]">
                            صفحه {n(currentReadingBook.currentPage)} از {n(currentReadingBook.totalPages)}
                          </div>
                          <button
                            onClick={() => {
                              setTimerBookId(currentReadingBook.id);
                              openTab('timer');
                            }}
                            className="inline-flex items-center gap-2 rounded-full bg-[var(--accent-gold)] px-5 py-2 text-xs font-semibold text-[var(--bg-canvas)]"
                          >
                            <span>ادامه مطالعه</span>
                            <ChevronLeft className="h-4 w-4" />
                          </button>
                        </div>
                      </div>
                    </div>
                  )}

                  {/* Recently Added Books */}
                  <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5">
                    <div className="mb-3 flex items-center justify-between">
                      <h3 className="font-bold">کتاب‌های اخیر اضافه شده</h3>
                      <button onClick={() => openTab('library')} className="text-xs text-[var(--accent-gold)]">
                        مشاهده همه
                      </button>
                    </div>
                    <div className="grid grid-cols-3 gap-3 sm:grid-cols-4">
                      {profileBooks.slice(0, 4).map((b) => (
                        <button
                          key={b.id}
                          onClick={() => {
                            setSelectedBookId(b.id);
                            setSecondaryView('book_detail');
                          }}
                          className="text-right"
                        >
                          <div className="aspect-[2/3] overflow-hidden rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] flex items-center justify-center">
                            {b.coverDataUrl ? (
                              <img src={b.coverDataUrl} alt={b.title} className="h-full w-full object-cover" />
                            ) : (
                              <BookOpen className="h-6 w-6 text-[var(--accent-gold)]" />
                            )}
                          </div>
                          <div className="mt-1.5 truncate text-xs font-medium">{b.title}</div>
                        </button>
                      ))}
                    </div>
                  </div>
                </div>

                {/* Daily Summary & Recent Activity */}
                <div className="space-y-6">
                  <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5">
                    <h3 className="mb-4 font-bold">خلاصه امروز</h3>
                    <div className="grid grid-cols-3 gap-2 text-center">
                      <div>
                        <div className="tabular-nums text-lg font-bold text-[var(--accent-gold)]">{n(stats.pagesToday)}</div>
                        <div className="text-[11px] text-[var(--text-secondary)]">صفحه امروز</div>
                      </div>
                      <div>
                        <div className="tabular-nums text-lg font-bold text-[var(--accent-gold)]">
                          {formatDurationFa(stats.secondsToday, state.persianDigits)}
                        </div>
                        <div className="text-[11px] text-[var(--text-secondary)]">مدت مطالعه</div>
                      </div>
                      <div>
                        <div className="tabular-nums text-lg font-bold text-[var(--accent-gold)]">{n(stats.streakDays)} روز</div>
                        <div className="text-[11px] text-[var(--text-secondary)]">رشته مطالعه</div>
                      </div>
                    </div>
                  </div>

                  {profileDiary.length > 0 && (
                    <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5">
                      <h3 className="mb-3 font-bold">فعالیت‌های اخیر</h3>
                      <div className="space-y-2.5">
                        {profileDiary.slice(0, 4).map((entry) => (
                          <div key={entry.id} className="border-b border-[var(--border-hairline)] pb-2 last:border-b-0 last:pb-0">
                            <div className="text-xs font-medium">{entry.title}</div>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              </div>
            )}
          </div>
        )}

        {!secondaryView && activeTab === 'library' && (
          <div className="space-y-5">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="flex items-center gap-2.5">
                <BookOpen className="h-5 w-5 text-[var(--accent-gold)]" />
                <h1 className="text-xl font-bold">کتابخانه</h1>
              </div>
              <div className="flex items-center gap-2">
                <button
                  onClick={() => setLibraryView((v) => (v === 'grid' ? 'list' : 'grid'))}
                  className="rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] px-3 py-2 text-xs text-[var(--text-secondary)]"
                >
                  {libraryView === 'grid' ? 'نمای فهرستی' : 'نمای شبکه‌ای'}
                </button>
                <button
                  onClick={() => setShowAddBook(true)}
                  className="flex items-center gap-1.5 rounded-xl bg-[var(--accent-gold)] px-4 py-2 text-xs font-semibold text-[var(--bg-canvas)]"
                >
                  <Plus className="h-4 w-4" />
                  <span>افزودن کتاب</span>
                </button>
              </div>
            </div>

            <div className="flex flex-wrap gap-2">
              {(
                [
                  ['all', 'همه'],
                  ['reading', 'در حال مطالعه'],
                  ['completed', 'تمام شده'],
                  ['favorites', 'علاقه‌مندی‌ها'],
                ] as const
              ).map(([key, label]) => (
                <button
                  key={key}
                  onClick={() => setLibraryFilter(key)}
                  className={`rounded-xl border px-4 py-2 text-xs font-medium transition-colors ${
                    libraryFilter === key
                      ? 'border-[var(--accent-gold)] bg-[var(--accent-gold)] text-[var(--bg-canvas)]'
                      : 'border-[var(--border-hairline)] bg-[var(--bg-surface)] text-[var(--text-primary)]'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>

            {filteredBooks.length === 0 ? (
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] px-6 py-12 text-center">
                <EmptyShelfArmchairArt className="mx-auto mb-4 h-44 w-52" />
                <h2 className="text-lg font-bold">کتابخانه شما خالی است</h2>
                <p className="mt-1.5 text-sm text-[var(--text-secondary)]">برای شروع، اولین کتاب خود را اضافه کنید</p>
                <button
                  onClick={() => setShowAddBook(true)}
                  className="mt-5 inline-flex items-center gap-2 rounded-full bg-[var(--accent-gold)] px-6 py-2.5 text-sm font-semibold text-[var(--bg-canvas)]"
                >
                  <Plus className="h-4 w-4" />
                  <span>افزودن کتاب</span>
                </button>
              </div>
            ) : libraryView === 'grid' ? (
              <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-5">
                {filteredBooks.map((b) => (
                  <button
                    key={b.id}
                    onClick={() => {
                      setSelectedBookId(b.id);
                      setSecondaryView('book_detail');
                    }}
                    className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-3 text-right hover:border-[var(--accent-gold)]/50"
                  >
                    <div className="aspect-[2/3] overflow-hidden rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] flex items-center justify-center">
                      {b.coverDataUrl ? (
                        <img src={b.coverDataUrl} alt={b.title} className="h-full w-full object-cover" />
                      ) : (
                        <BookOpen className="h-7 w-7 text-[var(--accent-gold)]" />
                      )}
                    </div>
                    <div className="mt-2 truncate text-sm font-semibold">{b.title}</div>
                    <div className="truncate text-xs text-[var(--text-secondary)]">{b.author || 'بدون نویسنده'}</div>
                  </button>
                ))}
              </div>
            ) : (
              <div className="space-y-3">
                {filteredBooks.map((b) => (
                  <button
                    key={b.id}
                    onClick={() => {
                      setSelectedBookId(b.id);
                      setSecondaryView('book_detail');
                    }}
                    className="flex w-full items-center justify-between rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4 text-right"
                  >
                    <div>
                      <div className="font-semibold">{b.title}</div>
                      <div className="text-xs text-[var(--text-secondary)]">{b.author || 'بدون نویسنده'}</div>
                    </div>
                    <span className="text-xs text-[var(--accent-gold)]">{STATUS_LABELS[b.status]}</span>
                  </button>
                ))}
              </div>
            )}
          </div>
        )}

        {!secondaryView && activeTab === 'timer' && (
          <div className="mx-auto max-w-lg space-y-6 py-2 text-center">
            <h1 className="text-xl font-bold">تایمر مطالعه</h1>

            <div className="mx-auto flex h-60 w-60 flex-col items-center justify-center rounded-full border-4 border-[var(--accent-gold)] bg-[var(--bg-surface)]">
              <BookOpen className="mb-2 h-7 w-7 text-[var(--accent-gold)]" />
              <div className="tabular-nums text-4xl font-bold tracking-wider">
                {formatClock(timerSeconds, state.persianDigits)}
              </div>
              <div className="mt-1 text-xs text-[var(--text-secondary)]">
                {pomodoroMode ? 'حالت پومودورو (۲۵ دقیقه)' : 'دقیقه : ثانیه'}
              </div>
            </div>

            <div className="flex items-center justify-center gap-6">
              <button
                onClick={() => {
                  setTimerRunning(false);
                  setTimerSeconds(0);
                }}
                className="flex h-12 w-12 items-center justify-center rounded-full border border-[var(--border-hairline)] bg-[var(--bg-surface)]"
                aria-label="بازنشانی"
              >
                <RotateCcw className="h-5 w-5" />
              </button>

              <button
                onClick={() => setTimerRunning((r) => !r)}
                className="flex h-16 w-16 items-center justify-center rounded-full bg-[var(--accent-gold)] text-[var(--bg-canvas)]"
                aria-label={timerRunning ? 'توقف موقت' : 'شروع'}
              >
                {timerRunning ? <Pause className="h-7 w-7" /> : <Play className="h-7 w-7" />}
              </button>

              <button
                onClick={() => {
                  setTimerRunning(false);
                  if (timerSeconds > 0) setPendingSessionConfirm(true);
                }}
                className="flex h-12 w-12 items-center justify-center rounded-full border border-[var(--border-hairline)] bg-[var(--bg-surface)]"
                aria-label="پایان و ثبت"
              >
                <Square className="h-5 w-5" />
              </button>
            </div>

            <div className="inline-flex items-center gap-3 rounded-full border border-[var(--border-hairline)] bg-[var(--bg-surface)] px-5 py-2.5 text-xs">
              <span>حالت پومودورو</span>
              <button
                onClick={() => setPomodoroMode((m) => !m)}
                className={`rounded-full px-3 py-1 font-semibold ${
                  pomodoroMode ? 'bg-[var(--accent-gold)] text-[var(--bg-canvas)]' : 'bg-[var(--bg-elevated)] text-[var(--text-secondary)]'
                }`}
              >
                {pomodoroMode ? 'روشن' : 'خاموش'}
              </button>
            </div>

            <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5 text-right">
              <div className="font-semibold">جلسه مطالعه جدید</div>
              <p className="mt-1 text-xs text-[var(--text-secondary)]">
                شروع کنید و لذت ببرید! پس از اتمام تایمر، اطلاعات جلسه با تایید شما ذخیره می‌شود.
              </p>
              {profileBooks.length > 0 && (
                <select
                  value={timerBookId}
                  onChange={(e) => setTimerBookId(e.target.value)}
                  className="mt-3 w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2 text-xs outline-none"
                >
                  <option value="">مطالعه آزاد (بدون کتاب)</option>
                  {profileBooks.map((b) => (
                    <option key={b.id} value={b.id}>
                      {b.title}
                    </option>
                  ))}
                </select>
              )}
            </div>
          </div>
        )}

        {!secondaryView && activeTab === 'notebook' && (
          <div className="space-y-5">
            <div className="flex items-center justify-between">
              <h1 className="text-xl font-bold">دفترچه</h1>
              <button
                onClick={() => setShowCreateNote(true)}
                className="flex items-center gap-1.5 rounded-xl bg-[var(--accent-gold)] px-4 py-2 text-xs font-semibold text-[var(--bg-canvas)]"
              >
                <Plus className="h-4 w-4" />
                <span>ثبت یادداشت</span>
              </button>
            </div>

            <div className="flex flex-wrap gap-2">
              {(
                [
                  ['all', 'همه'],
                  ['personal_note', 'یادداشت‌ها'],
                  ['favorite_quotation', 'نقل‌قول‌ها'],
                  ['idea_reflection', 'ایده‌ها'],
                  ['review', 'نقد و بررسی'],
                ] as const
              ).map(([key, label]) => (
                <button
                  key={key}
                  onClick={() => setNoteFilter(key)}
                  className={`rounded-xl border px-4 py-2 text-xs font-medium ${
                    noteFilter === key
                      ? 'border-[var(--accent-gold)] bg-[var(--accent-gold)] text-[var(--bg-canvas)]'
                      : 'border-[var(--border-hairline)] bg-[var(--bg-surface)] text-[var(--text-primary)]'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>

            {filteredNotes.length === 0 ? (
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] px-6 py-12 text-center">
                <QuillAndInkArt className="mx-auto mb-4 h-44 w-52" />
                <h2 className="text-lg font-bold">دفترچه شما خالی است</h2>
                <p className="mt-1.5 text-sm text-[var(--text-secondary)]">اولین یادداشت یا نقل‌قول خود را ثبت کنید</p>
                <button
                  onClick={() => setShowCreateNote(true)}
                  className="mt-5 inline-flex items-center gap-2 rounded-full bg-[var(--accent-gold)] px-6 py-2.5 text-sm font-semibold text-[var(--bg-canvas)]"
                >
                  <Plus className="h-4 w-4" />
                  <span>ثبت یادداشت</span>
                </button>
              </div>
            ) : (
              <div className="grid gap-3 md:grid-cols-2">
                {filteredNotes.map((note) => (
                  <div key={note.id} className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4">
                    <div className="flex items-center justify-between">
                      <span className="text-xs font-semibold text-[var(--accent-gold)]">{NOTE_TYPE_LABELS[note.type]}</span>
                      <button
                        onClick={() =>
                          setState((p) => ({
                            ...p,
                            notes: p.notes.map((x) => (x.id === note.id ? { ...x, isTrashed: true } : x)),
                          }))
                        }
                        className="text-[var(--text-secondary)] hover:text-red-400"
                        aria-label="حذف یادداشت"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </div>
                    <p className="mt-2 text-sm leading-7">{note.content}</p>
                    {(note.bookTitle || note.authorName) && (
                      <div className="mt-2 text-xs text-[var(--text-secondary)]">
                        {[note.bookTitle, note.authorName].filter(Boolean).join(' · ')}
                      </div>
                    )}
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {!secondaryView && activeTab === 'profile' && (
          <div className="space-y-6">
            <div className="flex items-center justify-between">
              <h1 className="text-xl font-bold">پروفایل</h1>
              <button
                onClick={() => setShowCreateProfile(true)}
                className="flex items-center gap-1.5 rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] px-3.5 py-2 text-xs font-medium text-[var(--accent-gold)]"
              >
                <UserPlus className="h-4 w-4" />
                <span>پروفایل جدید</span>
              </button>
            </div>

            <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-6 text-center">
              <div className="mx-auto flex h-20 w-20 items-center justify-center rounded-full border-2 border-[var(--accent-gold)] bg-[var(--bg-elevated)]">
                <User className="h-9 w-9 text-[var(--accent-gold)]" />
              </div>
              <h2 className="mt-3 text-lg font-bold">{activeProfile?.displayName || 'کاربر عزیز'}</h2>
              <p className="mt-1 text-xs text-[var(--text-secondary)]">
                {activeProfile?.nickname || 'به کتابخانه شخصی خود خوش آمدید'}
              </p>
              {!activeProfile && (
                <button
                  onClick={() => setShowCreateProfile(true)}
                  className="mt-4 rounded-full border border-[var(--accent-gold)] px-5 py-2 text-xs font-semibold text-[var(--accent-gold)]"
                >
                  ساخت اولین پروفایل
                </button>
              )}

              <div className="mt-5 grid grid-cols-3 gap-3">
                <div className="rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] py-3">
                  <div className="tabular-nums text-base font-bold text-[var(--accent-gold)]">{n(stats.totalBooks)}</div>
                  <div className="text-[11px] text-[var(--text-secondary)]">کتاب‌ها</div>
                </div>
                <div className="rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] py-3">
                  <div className="tabular-nums text-base font-bold text-[var(--accent-gold)]">
                    {n(stats.unlockedKeys.length)}
                  </div>
                  <div className="text-[11px] text-[var(--text-secondary)]">دستاوردها</div>
                </div>
                <div className="rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] py-3">
                  <div className="tabular-nums text-base font-bold text-[var(--accent-gold)]">{n(stats.totalPages)}</div>
                  <div className="text-[11px] text-[var(--text-secondary)]">صفحات</div>
                </div>
              </div>
            </div>

            {state.profiles.length > 1 && (
              <div className="rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4">
                <div className="mb-2 text-xs font-semibold text-[var(--text-secondary)]">تغییر پروفایل فعال (ایزوله)</div>
                <div className="flex flex-wrap gap-2">
                  {state.profiles.map((prof) => (
                    <button
                      key={prof.id}
                      onClick={() => setState((p) => ({ ...p, activeProfileId: prof.id }))}
                      className={`rounded-xl border px-3.5 py-2 text-xs font-medium ${
                        prof.id === activeProfile?.id
                          ? 'border-[var(--accent-gold)] bg-[var(--accent-gold)] text-[var(--bg-canvas)]'
                          : 'border-[var(--border-hairline)] bg-[var(--bg-elevated)]'
                      }`}
                    >
                      {prof.displayName}
                    </button>
                  ))}
                </div>
              </div>
            )}

            <div className="grid gap-3 md:grid-cols-2">
              {(
                [
                  ['goals', 'اهداف، چالش‌ها و دستاوردها', Target],
                  ['stats', 'آمار و تحلیل‌های مطالعه', BarChart3],
                  ['aurelius', 'اورلیوس (همراه مطالعه آفلاین)', Sparkles],
                  ['reading_room', 'اتاق مطالعه و فضای صوتی', Volume2],
                  ['settings', 'تنظیمات و پشتیبان‌گیری', Settings],
                ] as const
              ).map(([view, label, Icon]) => (
                <button
                  key={view}
                  onClick={() => setSecondaryView(view)}
                  className="flex items-center justify-between rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-4 text-right hover:border-[var(--accent-gold)]/50"
                >
                  <div className="flex items-center gap-3">
                    <Icon className="h-5 w-5 text-[var(--accent-gold)]" />
                    <span className="text-sm font-medium">{label}</span>
                  </div>
                  <ChevronLeft className="h-4 w-4 text-[var(--text-secondary)]" />
                </button>
              ))}
            </div>
          </div>
        )}
      </main>

      {/* Mobile Fixed 5-Tab Bottom Navigation Bar */}
      <nav className="fixed bottom-0 left-0 right-0 z-40 border-t border-[var(--border-hairline)] bg-[var(--bg-surface)]/95 backdrop-blur-md md:hidden">
        <div className="grid h-16 grid-cols-5 items-center">
          {(
            [
              ['home', 'خانه', Home],
              ['library', 'کتابخانه', Library],
              ['timer', 'مطالعه', BookOpen],
              ['notebook', 'دفترچه', Edit3],
              ['profile', 'پروفایل', User],
            ] as const
          ).map(([tab, label, Icon]) => {
            const active = activeTab === tab && !secondaryView;
            return (
              <button
                key={tab}
                onClick={() => openTab(tab)}
                className={`flex min-h-[44px] flex-col items-center justify-center gap-0.5 text-[11px] font-medium ${
                  active ? 'text-[var(--accent-gold)]' : 'text-[var(--text-secondary)]'
                }`}
              >
                <Icon className="h-5 w-5" />
                <span>{label}</span>
              </button>
            );
          })}
        </div>
      </nav>

      {/* Session Confirmation Modal */}
      {pendingSessionConfirm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/65 p-4 backdrop-blur-sm">
          <form
            onSubmit={handleConfirmSession}
            className="w-full max-w-md rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5 shadow-xl"
          >
            <div className="mb-3 flex items-center gap-2 text-lg font-bold">
              <CheckCircle2 className="h-5 w-5 text-[var(--accent-gold)]" />
              <span>تایید و ثبت جلسه مطالعه</span>
            </div>
            <p className="mb-4 text-xs text-[var(--text-secondary)]">
              مدت زمان ثبت‌شده: {formatClock(timerSeconds, state.persianDigits)}
            </p>
            <div className="space-y-3 text-sm">
              <input
                type="number"
                min={0}
                value={sessionPagesInput}
                onChange={(e) => setSessionPagesInput(e.target.value)}
                placeholder="تعداد صفحات خوانده‌شده"
                className="tabular-nums w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 outline-none"
              />
              <textarea
                rows={2}
                value={sessionNoteInput}
                onChange={(e) => setSessionNoteInput(e.target.value)}
                placeholder="یادداشت کوتاه جلسه (اختیاری)"
                className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 outline-none"
              />
            </div>
            <div className="mt-5 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setPendingSessionConfirm(false)}
                className="rounded-xl px-4 py-2 text-sm text-[var(--text-secondary)]"
              >
                لغو
              </button>
              <button
                type="submit"
                className="rounded-xl bg-[var(--accent-gold)] px-5 py-2 text-sm font-semibold text-[var(--bg-canvas)]"
              >
                ثبت نهایی
              </button>
            </div>
          </form>
        </div>
      )}

      {showAddBook && <AddBookModal onClose={() => setShowAddBook(false)} onSave={handleAddBook} />}
      {showCreateNote && <CreateNoteModal onClose={() => setShowCreateNote(false)} onSave={handleSaveNote} />}
      {showCreateProfile && (
        <CreateProfileModal onClose={() => setShowCreateProfile(false)} onSave={handleCreateProfile} />
      )}
      {showCreateGoal && <CreateGoalModal onClose={() => setShowCreateGoal(false)} onSave={handleAddGoal} />}
      {showAndroidModal && <AndroidProjectModal onClose={() => setShowAndroidModal(false)} />}
    </div>
  );
}
