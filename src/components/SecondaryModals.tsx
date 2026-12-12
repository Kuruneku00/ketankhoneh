import React, { useState } from 'react';
import { X, Upload, Sparkles, Search, FolderCode } from 'lucide-react';
import { BookFormat, GoalType, NoteType } from '../types';

export const AddBookModal: React.FC<{
  onClose: () => void;
  onSave: (data: {
    title: string;
    author: string;
    totalPages: number;
    genre: string;
    isbn: string;
    format: BookFormat;
    coverDataUrl?: string;
  }) => void;
}> = ({ onClose, onSave }) => {
  const [title, setTitle] = useState('');
  const [author, setAuthor] = useState('');
  const [pages, setPages] = useState('');
  const [genre, setGenre] = useState('');
  const [isbn, setIsbn] = useState('');
  const [format, setFormat] = useState<BookFormat>('printed');
  const [coverDataUrl, setCoverDataUrl] = useState<string | undefined>(undefined);

  const handleCoverUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') setCoverDataUrl(reader.result);
    };
    reader.readAsDataURL(file);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim()) return;
    onSave({
      title: title.trim(),
      author: author.trim(),
      totalPages: Math.max(0, parseInt(pages || '0', 10) || 0),
      genre: genre.trim(),
      isbn: isbn.trim(),
      format,
      coverDataUrl,
    });
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/65 p-4 backdrop-blur-sm">
      <form
        onSubmit={handleSubmit}
        className="w-full max-w-md rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5 shadow-xl"
      >
        <div className="mb-4 flex items-center justify-between">
          <h3 className="text-lg font-bold text-[var(--text-primary)]">افزودن کتاب جدید</h3>
          <button
            type="button"
            onClick={onClose}
            className="flex min-h-[40px] min-w-[40px] items-center justify-center rounded-xl text-[var(--text-secondary)] hover:bg-[var(--bg-elevated)]"
            aria-label="بستن"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="space-y-3 text-sm">
          <div>
            <label className="mb-1 block text-xs text-[var(--text-secondary)]">عنوان کتاب *</label>
            <input
              required
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="عنوان کتاب را وارد کنید"
              className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none focus:border-[var(--accent-gold)]"
            />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1 block text-xs text-[var(--text-secondary)]">نویسنده</label>
              <input
                value={author}
                onChange={(e) => setAuthor(e.target.value)}
                placeholder="نام نویسنده"
                className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none focus:border-[var(--accent-gold)]"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs text-[var(--text-secondary)]">تعداد صفحات</label>
              <input
                type="number"
                min={0}
                value={pages}
                onChange={(e) => setPages(e.target.value)}
                placeholder="۰"
                className="tabular-nums w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none focus:border-[var(--accent-gold)]"
              />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1 block text-xs text-[var(--text-secondary)]">ژانر</label>
              <input
                value={genre}
                onChange={(e) => setGenre(e.target.value)}
                placeholder="مثلاً: ادبیات، تاریخ"
                className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none focus:border-[var(--accent-gold)]"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs text-[var(--text-secondary)]">شابک (ISBN)</label>
              <input
                value={isbn}
                onChange={(e) => setIsbn(e.target.value)}
                placeholder="اختیاری"
                className="tabular-nums w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none focus:border-[var(--accent-gold)]"
              />
            </div>
          </div>

          <div className="flex gap-2 pt-1">
            {(
              [
                ['printed', 'چاپی'],
                ['ebook', 'الکترونیک'],
                ['audiobook', 'صوتی'],
              ] as const
            ).map(([val, label]) => (
              <button
                key={val}
                type="button"
                onClick={() => setFormat(val)}
                className={`flex-1 rounded-xl border px-3 py-2 text-xs font-medium transition-colors ${
                  format === val
                    ? 'border-[var(--accent-gold)] bg-[var(--accent-gold)] text-[var(--bg-canvas)]'
                    : 'border-[var(--border-hairline)] bg-[var(--bg-elevated)] text-[var(--text-primary)]'
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          <label className="flex cursor-pointer items-center justify-center gap-2 rounded-xl border border-dashed border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-4 py-3 text-xs text-[var(--text-secondary)] hover:border-[var(--accent-gold)]">
            <Upload className="h-4 w-4 text-[var(--accent-gold)]" />
            <span>{coverDataUrl ? 'تصویر جلد انتخاب شد' : 'انتخاب تصویر جلد از دستگاه'}</span>
            <input type="file" accept="image/*" onChange={handleCoverUpload} className="hidden" />
          </label>
        </div>

        <div className="mt-5 flex justify-end gap-2">
          <button
            type="button"
            onClick={onClose}
            className="rounded-xl px-4 py-2 text-sm text-[var(--text-secondary)] hover:bg-[var(--bg-elevated)]"
          >
            انصراف
          </button>
          <button
            type="submit"
            disabled={!title.trim()}
            className="rounded-xl bg-[var(--accent-gold)] px-5 py-2 text-sm font-semibold text-[var(--bg-canvas)] disabled:opacity-40"
          >
            ذخیره کتاب
          </button>
        </div>
      </form>
    </div>
  );
};

export const CreateNoteModal: React.FC<{
  onClose: () => void;
  onSave: (data: { type: NoteType; content: string; bookTitle: string; authorName: string; tags: string[] }) => void;
}> = ({ onClose, onSave }) => {
  const [type, setType] = useState<NoteType>('personal_note');
  const [content, setContent] = useState('');
  const [bookTitle, setBookTitle] = useState('');
  const [authorName, setAuthorName] = useState('');
  const [tagsRaw, setTagsRaw] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!content.trim()) return;
    onSave({
      type,
      content: content.trim(),
      bookTitle: bookTitle.trim(),
      authorName: authorName.trim(),
      tags: tagsRaw
        .split('،')
        .flatMap((x) => x.split(','))
        .map((x) => x.trim())
        .filter(Boolean),
    });
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/65 p-4 backdrop-blur-sm">
      <form
        onSubmit={handleSubmit}
        className="w-full max-w-md rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5 shadow-xl"
      >
        <div className="mb-4 flex items-center justify-between">
          <h3 className="text-lg font-bold text-[var(--text-primary)]">ثبت در دفترچه</h3>
          <button type="button" onClick={onClose} className="rounded-xl p-2 text-[var(--text-secondary)]" aria-label="بستن">
            <X className="h-5 w-5" />
          </button>
        </div>
        <div className="space-y-3 text-sm">
          <div className="grid grid-cols-2 gap-2">
            {(
              [
                ['personal_note', 'یادداشت شخصی'],
                ['favorite_quotation', 'نقل‌قول محبوب'],
                ['idea_reflection', 'ایده و برداشت'],
                ['review', 'نقد و بررسی'],
              ] as const
            ).map(([k, label]) => (
              <button
                key={k}
                type="button"
                onClick={() => setType(k)}
                className={`rounded-xl border px-3 py-2 text-xs font-medium ${
                  type === k
                    ? 'border-[var(--accent-gold)] bg-[var(--accent-gold)] text-[var(--bg-canvas)]'
                    : 'border-[var(--border-hairline)] bg-[var(--bg-elevated)] text-[var(--text-primary)]'
                }`}
              >
                {label}
              </button>
            ))}
          </div>
          <textarea
            required
            rows={4}
            value={content}
            onChange={(e) => setContent(e.target.value)}
            placeholder={type === 'favorite_quotation' ? 'متن نقل‌قول را بنویسید...' : 'متن یادداشت را بنویسید...'}
            className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none focus:border-[var(--accent-gold)]"
          />
          <div className="grid grid-cols-2 gap-3">
            <input
              value={bookTitle}
              onChange={(e) => setBookTitle(e.target.value)}
              placeholder="نام کتاب (اختیاری)"
              className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2 text-[var(--text-primary)] outline-none"
            />
            <input
              value={authorName}
              onChange={(e) => setAuthorName(e.target.value)}
              placeholder="نویسنده"
              className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2 text-[var(--text-primary)] outline-none"
            />
          </div>
          <input
            value={tagsRaw}
            onChange={(e) => setTagsRaw(e.target.value)}
            placeholder="برچسب‌ها (مثلاً: فلسفه، امید)"
            className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2 text-[var(--text-primary)] outline-none"
          />
        </div>
        <div className="mt-5 flex justify-end gap-2">
          <button type="button" onClick={onClose} className="rounded-xl px-4 py-2 text-sm text-[var(--text-secondary)]">
            انصراف
          </button>
          <button
            type="submit"
            disabled={!content.trim()}
            className="rounded-xl bg-[var(--accent-gold)] px-5 py-2 text-sm font-semibold text-[var(--bg-canvas)] disabled:opacity-40"
          >
            ثبت
          </button>
        </div>
      </form>
    </div>
  );
};

export const CreateProfileModal: React.FC<{
  onClose: () => void;
  onSave: (displayName: string, nickname: string, style: 'magical' | 'modern') => void;
}> = ({ onClose, onSave }) => {
  const [displayName, setDisplayName] = useState('');
  const [nickname, setNickname] = useState('');
  const [style, setStyle] = useState<'magical' | 'modern'>('magical');

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/65 p-4 backdrop-blur-sm">
      <form
        onSubmit={(e) => {
          e.preventDefault();
          if (!displayName.trim()) return;
          onSave(displayName.trim(), nickname.trim(), style);
        }}
        className="w-full max-w-md rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5 shadow-xl"
      >
        <div className="mb-4 flex items-center justify-between">
          <h3 className="text-lg font-bold text-[var(--text-primary)]">ساخت پروفایل شخصی</h3>
          <button type="button" onClick={onClose} className="rounded-xl p-2 text-[var(--text-secondary)]" aria-label="بستن">
            <X className="h-5 w-5" />
          </button>
        </div>
        <div className="space-y-3 text-sm">
          <input
            required
            value={displayName}
            onChange={(e) => setDisplayName(e.target.value)}
            placeholder="نام نمایشی *"
            className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none focus:border-[var(--accent-gold)]"
          />
          <input
            value={nickname}
            onChange={(e) => setNickname(e.target.value)}
            placeholder="لقب یا شعار مطالعه (اختیاری)"
            className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none"
          />
          <div className="grid grid-cols-2 gap-2 pt-1">
            <button
              type="button"
              onClick={() => setStyle('magical')}
              className={`rounded-xl border px-3 py-2.5 text-xs font-medium ${
                style === 'magical'
                  ? 'border-[var(--accent-gold)] bg-[var(--accent-gold)] text-[var(--bg-canvas)]'
                  : 'border-[var(--border-hairline)] bg-[var(--bg-elevated)] text-[var(--text-primary)]'
              }`}
            >
              نمای جادویی (جلد چرمی)
            </button>
            <button
              type="button"
              onClick={() => setStyle('modern')}
              className={`rounded-xl border px-3 py-2.5 text-xs font-medium ${
                style === 'modern'
                  ? 'border-[var(--accent-gold)] bg-[var(--accent-gold)] text-[var(--bg-canvas)]'
                  : 'border-[var(--border-hairline)] bg-[var(--bg-elevated)] text-[var(--text-primary)]'
              }`}
            >
              نمای مدرن (مینیمال)
            </button>
          </div>
        </div>
        <div className="mt-5 flex justify-end gap-2">
          <button type="button" onClick={onClose} className="rounded-xl px-4 py-2 text-sm text-[var(--text-secondary)]">
            انصراف
          </button>
          <button
            type="submit"
            disabled={!displayName.trim()}
            className="rounded-xl bg-[var(--accent-gold)] px-5 py-2 text-sm font-semibold text-[var(--bg-canvas)] disabled:opacity-40"
          >
            ایجاد پروفایل
          </button>
        </div>
      </form>
    </div>
  );
};

export const CreateGoalModal: React.FC<{
  onClose: () => void;
  onSave: (title: string, type: GoalType, targetValue: number) => void;
}> = ({ onClose, onSave }) => {
  const [title, setTitle] = useState('');
  const [type, setType] = useState<GoalType>('daily_pages');
  const [target, setTarget] = useState('20');

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/65 p-4 backdrop-blur-sm">
      <form
        onSubmit={(e) => {
          e.preventDefault();
          const num = parseInt(target, 10) || 20;
          onSave(title.trim() || 'هدف مطالعه', type, num);
        }}
        className="w-full max-w-md rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-5 shadow-xl"
      >
        <div className="mb-4 flex items-center justify-between">
          <h3 className="text-lg font-bold text-[var(--text-primary)]">ساخت هدف جدید</h3>
          <button type="button" onClick={onClose} className="rounded-xl p-2 text-[var(--text-secondary)]" aria-label="بستن">
            <X className="h-5 w-5" />
          </button>
        </div>
        <div className="space-y-3 text-sm">
          <input
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="عنوان هدف (مثلاً: مطالعه روزانه)"
            className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none"
          />
          <select
            value={type}
            onChange={(e) => setType(e.target.value as GoalType)}
            className="w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none"
          >
            <option value="daily_pages">صفحات روزانه</option>
            <option value="daily_minutes">زمان مطالعه روزانه (دقیقه)</option>
            <option value="monthly_books">کتاب‌های ماهانه</option>
            <option value="annual_books">کتاب‌های سالانه</option>
          </select>
          <input
            type="number"
            min={1}
            value={target}
            onChange={(e) => setTarget(e.target.value)}
            placeholder="مقدار هدف"
            className="tabular-nums w-full rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] px-3 py-2.5 text-[var(--text-primary)] outline-none"
          />
        </div>
        <div className="mt-5 flex justify-end gap-2">
          <button type="button" onClick={onClose} className="rounded-xl px-4 py-2 text-sm text-[var(--text-secondary)]">
            انصراف
          </button>
          <button
            type="submit"
            className="rounded-xl bg-[var(--accent-gold)] px-5 py-2 text-sm font-semibold text-[var(--bg-canvas)]"
          >
            ثبت هدف
          </button>
        </div>
      </form>
    </div>
  );
};

export const AndroidProjectModal: React.FC<{ onClose: () => void }> = ({ onClose }) => {
  const modules = [
    ['gradle/libs.versions.toml & build.gradle.kts', 'تنظیمات Gradle، Compose BOM، Room 2.6.1، DataStore، WorkManager، CameraX و MLKit'],
    ['app/src/main/java/com/ketabkhaneh/app/database/', '۱۴ جدول Room با کلیدهای خارجی ایزوله برای هر پروفایل و صفر داده اولیه'],
    ['app/src/main/java/com/ketabkhaneh/app/core/', 'تقویم جلالی آفلاین، شمارنده‌های فارسی، ماشین‌حساب آمار واقعی و KetabkhanehRepository'],
    ['app/src/main/java/com/ketabkhaneh/app/designsystem/', 'پوسته Dark Academia و Light Parchment، فونت وزیرمتن و چیدمان کامل RTL'],
    ['app/src/main/java/com/ketabkhaneh/app/ui/', 'صفحات Jetpack Compose: خانه، کتابخانه، تایمر و پومودورو، دفترچه، پروفایل، آمار، اهداف و اورلیوس'],
    ['app/src/main/java/com/ketabkhaneh/app/security & backup/', 'رمزنگاری AES-GCM پشتیبان JSON، قفل پین SHA-256 و BiometricPrompt'],
    ['app/src/test/java/com/ketabkhaneh/app/', 'تست‌های واحد JUnit برای اعتبارسنجی آمار صفر، تقویم جلالی و جستجوی زبان طبیعی'],
  ];

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4 backdrop-blur-sm">
      <div className="max-h-[88vh] w-full max-w-2xl overflow-y-auto rounded-2xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] p-6 shadow-2xl">
        <div className="mb-4 flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <FolderCode className="h-5 w-5 text-[var(--accent-gold)]" />
            <h3 className="text-lg font-bold text-[var(--text-primary)]">پروژه بومی اندروید (Kotlin + Jetpack Compose)</h3>
          </div>
          <button onClick={onClose} className="rounded-xl p-2 text-[var(--text-secondary)]" aria-label="بستن">
            <X className="h-5 w-5" />
          </button>
        </div>

        <p className="mb-4 text-sm leading-7 text-[var(--text-secondary)]">
          سورس کامل اپلیکیشن بومی اندروید در مسیر <code className="rounded bg-[var(--bg-elevated)] px-1.5 py-0.5 text-[var(--accent-gold)]" dir="ltr">/android-project</code> ذخیره شده است و آماده باز شدن در Android Studio و خروجی گرفتن به صورت APK و AAB است.
        </p>

        <div className="space-y-2.5">
          {modules.map(([path, desc]) => (
            <div key={path} className="rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-elevated)] p-3.5">
              <div className="font-mono text-xs text-[var(--accent-gold)]" dir="ltr">
                {path}
              </div>
              <div className="mt-1 text-xs leading-6 text-[var(--text-primary)]">{desc}</div>
            </div>
          ))}
        </div>

        <div className="mt-5 rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-canvas)] p-4">
          <div className="mb-2 text-xs font-semibold text-[var(--accent-gold)]">دستورهای ساخت در Android Studio / Gradle:</div>
          <pre dir="ltr" className="overflow-x-auto text-xs leading-6 text-[var(--text-primary)]">
{`./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew bundleRelease`}
          </pre>
        </div>
      </div>
    </div>
  );
};

export const SearchAndAureliusIconRow: React.FC<{
  onSearch: () => void;
  onAurelius: () => void;
}> = ({ onSearch, onAurelius }) => (
  <div className="flex items-center gap-2">
    <button
      onClick={onAurelius}
      className="flex min-h-[42px] min-w-[42px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] text-[var(--accent-gold)]"
      aria-label="دستیار اورلیوس"
      title="اورلیوس"
    >
      <Sparkles className="h-4 w-4" />
    </button>
    <button
      onClick={onSearch}
      className="flex min-h-[42px] min-w-[42px] items-center justify-center rounded-xl border border-[var(--border-hairline)] bg-[var(--bg-surface)] text-[var(--text-primary)]"
      aria-label="جستجوی سراسری"
      title="جستجو"
    >
      <Search className="h-4 w-4" />
    </button>
  </div>
);
