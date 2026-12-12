package com.ketabkhaneh.app.database

import kotlinx.serialization.Serializable

enum class BookFormat(val labelFa: String) {
    PRINTED("چاپی"),
    EBOOK("الکترونیک"),
    AUDIOBOOK("صوتی")
}

enum class ReadingStatus(val labelFa: String) {
    NOT_STARTED("شروع نشده"),
    CURRENTLY_READING("در حال مطالعه"),
    PAUSED("متوقف‌شده"),
    WAITING_TO_RESUME("در انتظار ادامه"),
    ABANDONED("نیمه‌تمام رهاشده"),
    PERMANENTLY_SET_ASIDE("کنار گذاشته‌شده"),
    COMPLETED("تمام شده")
}

enum class NoteType(val labelFa: String) {
    PERSONAL_NOTE("یادداشت شخصی"),
    FAVORITE_QUOTATION("نقل‌قول محبوب"),
    IDEA_REFLECTION("ایده و برداشت"),
    REVIEW("نقد و بررسی")
}

enum class GoalType(val labelFa: String, val unitFa: String) {
    DAILY_PAGES("صفحات روزانه", "صفحه"),
    DAILY_MINUTES("زمان مطالعه روزانه", "دقیقه"),
    WEEKLY_BOOKS("کتاب‌های هفتگی", "کتاب"),
    MONTHLY_BOOKS("کتاب‌های ماهانه", "کتاب"),
    ANNUAL_BOOKS("کتاب‌های سالانه", "کتاب"),
    CUSTOM("هدف سفارشی", "واحد")
}

enum class ProfilePresentationStyle(val labelFa: String) {
    MAGICAL("جادویی (جلد چرمی)"),
    MODERN("مدرن (مینیمال)")
}

enum class AureliusMode(val labelFa: String) {
    DISABLED("غیرفعال"),
    ON_DEMAND("فقط در صورت درخواست"),
    OCCASIONAL("پیشنهادهای گاه‌به‌گاه")
}

enum class AureliusPersonality(val labelFa: String) {
    WISE("حکیم و فرزانه"),
    FRIENDLY("صمیمی و گرم"),
    PROFESSIONAL("حرفه‌ای و دقیق"),
    MOTIVATIONAL("انگیزه‌بخش"),
    ADAPTIVE("تطبیق‌پذیر")
}

enum class LibraryViewMode(val labelFa: String) {
    GRID("شبکه‌ای"),
    LIST("فهرستی"),
    SHELF("قفسه‌ای")
}

@Serializable
enum class AppThemeMode(val labelFa: String) {
    DARK("تاریک"),
    LIGHT("روشن")
}
