package hu.nje.logbookapp;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

import android.content.Context;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public final class Utils {
    private Utils() { // ne lehessen példányosítani
        throw new AssertionError("This is a utility class and cannot be instantiated.");
    }

    private static final DateTimeFormatter DATE_TIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.getDefault());

    /**
     * Egy "yyyy-MM-dd HH:mm" formátumú stringet alakít át ezredmásodperc (epoch millis) értékké.
     * A konverzió a rendszer alapértelmezett időzónáját használja.
     * @param input A bemeneti string, amely a dátumot és időt tartalmazza "yyyy-MM-dd HH:mm" formátumban. Lehet null.
     * @return A megadott időpont ezredmásodpercben (epoch millis), vagy 0, ha a bemenet null vagy üres.
     */
    public static long parseDateTimeToMillis(@Nullable String input) {
        if (input == null || input.isEmpty()) return 0L;
        LocalDateTime dt = LocalDateTime.parse(input, DATE_TIME_FMT);
        return dt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /**
     * Dátumot formáz a felhasználó területi beállításai szerint (pl. "2023. szept. 20.").
     * Ezt a metódust használd a felhasználói felületen való megjelenítésre.
     * @param millis A formázandó időpont, ezredmásodpercben.
     * @param context Applikáció vagy Activity context.
     * @return A lokalizált dátum string.
     */
    public static String formatDate(long millis, @NonNull Context context) {
        if (millis <= 0) return "";
        java.text.DateFormat dtf = android.text.format.DateFormat.getMediumDateFormat(context);
        return dtf.format(new Date(millis));
    }

    /**
     * Dátumot és időt formáz a felhasználó területi beállításai szerint (pl. "2023. szept. 20. 14:30").
     * Ezt a metódust használd a felhasználói felületen való megjelenítésre.
     * @param millis A formázandó időpont, ezredmásodpercben.
     * @param context Applikáció vagy Activity context.
     * @return A lokalizált dátum és idő string.
     */
    public static String formatDateTime(long millis, @NonNull Context context) {
        if (millis <= 0) return "";
        java.text.DateFormat dtf = android.text.format.DateFormat.getMediumDateFormat(context);
        java.text.DateFormat ttf = android.text.format.DateFormat.getTimeFormat(context);
        Date date = new Date(millis);
        return fmt("%s %s", dtf.format(date), ttf.format(date));
    }

    /**
     * Biztonságosan lekéri egy TextView tartalmát String formájában, a felesleges szóközöket eltávolítva.
     * Elkerüli a NullPointerException kivételt. Ha a TextView vagy annak tartalma null, üres stringet ad vissza.
     * @param tv A TextView, amelyből a szöveget ki szeretnénk olvasni. Lehet null.
     * @return A TextView szövege, kezdő és záró szóközök nélkül, vagy üres string, ha a bemenet érvénytelen.
     */
    public static String getText(@Nullable TextView tv) {
        return tv != null && tv.getText() != null ? tv.getText().toString().trim() : "";
    }

    /**
     * Egy adott nap (ezredmásodpercben, a nap elejére normalizálva) és egy óra:perc érték kombinálása
     * egyetlen ezredmásodperc (epoch millis) értékké.
     * @param dateStartOfDayMillis A dátum, a nap kezdeteként (éjfél), ezredmásodpercben.
     * @param hour Az óra (0-23).
     * @param minute A perc (0-59).
     * @return Az új, kombinált időpont ezredmásodpercben, vagy 0, ha a bemeneti dátum érvénytelen.
     */
    public static long combineDateAndTimeMillis(long dateStartOfDayMillis, int hour, int minute) {
        if (dateStartOfDayMillis <= 0) return 0L;
        long add = ((hour * 60L) + minute) * 60_000L;
        return dateStartOfDayMillis + add;
    }

    /**
     * A {@link String#format(Locale, String, Object...)} kényelmi változata,
     * amely mindig a rendszer alapértelmezett területi beállításait használja.
     * @param pattern A formázási string. Nem lehet null.
     * @param args A formázási stringbe beillesztendő argumentumok.
     * @return A formázott string.
     */
    public static String fmt(@NonNull String pattern, Object... args) {
        return String.format(Locale.getDefault(), pattern, args);
    }
}