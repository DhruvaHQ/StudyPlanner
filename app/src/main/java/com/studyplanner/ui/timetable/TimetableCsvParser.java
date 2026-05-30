package com.studyplanner.ui.timetable;

import android.content.Context;
import android.net.Uri;

import com.studyplanner.data.entity.TimetableEntry;
import com.studyplanner.util.DateUtils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Parses a CSV timetable file uploaded by the user.
 *
 * Expected CSV format (first row = header, ignored):
 *   Subject,ExamDate,DailyHours,Emoji,Color
 *   Mathematics,2025-06-10,2,📐,#FF6B6B
 *   Physics,2025-06-15,3,⚛️,#4ECDC4
 *
 * - ExamDate: yyyy-MM-dd
 * - DailyHours: integer (1–8)
 * - Emoji: any single emoji (optional, defaults to 📚)
 * - Color: hex color (optional, defaults to #6200EE)
 *
 * Lines starting with # are treated as comments and skipped.
 */
public final class TimetableCsvParser {

    private TimetableCsvParser() {}

    private static final String[] FALLBACK_COLORS = {
            "#FF6B6B", "#4ECDC4", "#FFE66D", "#A8E6CF",
            "#C3B1E1", "#F7DC6F", "#82E0AA", "#F1948A"
    };
    private static final String[] FALLBACK_EMOJIS = {
            "📚", "📝", "🔬", "📐", "💻", "🎨", "📖", "🧮"
    };

    public static List<TimetableEntry> parse(Context context, Uri uri) throws Exception {
        List<TimetableEntry> result = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        try (InputStream is = context.getContentResolver().openInputStream(uri);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

            String line;
            boolean firstLine = true;
            int colorIndex = 0;
            int emojiIndex = 0;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                // Skip header
                if (firstLine) { firstLine = false; continue; }

                String[] cols = line.split(",", -1);
                if (cols.length < 2) continue;

                String subjectName = cols[0].trim();
                if (subjectName.isEmpty()) continue;

                // Parse exam date
                long examMillis;
                try {
                    Date d = sdf.parse(cols[1].trim());
                    if (d == null) continue;
                    Calendar c = Calendar.getInstance();
                    c.setTime(d);
                    c.set(Calendar.HOUR_OF_DAY, 0);
                    c.set(Calendar.MINUTE, 0);
                    c.set(Calendar.SECOND, 0);
                    c.set(Calendar.MILLISECOND, 0);
                    examMillis = c.getTimeInMillis();
                } catch (Exception e) {
                    continue; // skip bad date
                }

                // Only add if exam is in the future
                if (examMillis <= DateUtils.todayMidnight()) continue;

                int dailyHours = 2; // default
                if (cols.length > 2 && !cols[2].trim().isEmpty()) {
                    try { dailyHours = Math.max(1, Math.min(8, Integer.parseInt(cols[2].trim()))); }
                    catch (NumberFormatException ignored) {}
                }

                String emoji = FALLBACK_EMOJIS[emojiIndex++ % FALLBACK_EMOJIS.length];
                if (cols.length > 3 && !cols[3].trim().isEmpty()) emoji = cols[3].trim();

                String color = FALLBACK_COLORS[colorIndex++ % FALLBACK_COLORS.length];
                if (cols.length > 4 && cols[4].trim().startsWith("#")) color = cols[4].trim();

                result.add(new TimetableEntry(subjectName, color, emoji, examMillis, dailyHours));
            }
        }
        return result;
    }
}
