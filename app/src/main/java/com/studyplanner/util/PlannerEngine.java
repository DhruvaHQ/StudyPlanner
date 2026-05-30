package com.studyplanner.util;

import com.studyplanner.data.entity.StudySession;
import com.studyplanner.data.entity.Subject;
import com.studyplanner.data.entity.TimetableEntry;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Generates StudySessions for each TimetableEntry from today until the
 * day before the exam date.
 *
 * Algorithm:
 *  - For every calendar day from tomorrow (or today if dailyHours > 0) up to
 *    (examDate - 1 day), one StudySession is created per subject.
 *  - Session start time: 09:00 by default (shifts +2h per subject to avoid clashes).
 *  - Duration = dailyHours * 60 minutes.
 *  - If only 1 day remains the session is marked as HIGH PRIORITY via title suffix.
 */
public final class PlannerEngine {

    private PlannerEngine() {}

    /**
     * @param entries  The timetable entries to plan for.
     * @param subjects Map of subjectId → Subject already created in DB for each entry
     *                 (caller must have inserted subjects first and pass their IDs).
     * @param subjectIds Parallel list — subjectIds[i] is the DB id for entries[i].
     * @return All StudySessions to be bulk-inserted.
     */
    public static List<StudySession> generate(
            List<TimetableEntry> entries,
            List<Integer> subjectIds) {

        List<StudySession> result = new ArrayList<>();

        long today = DateUtils.todayMidnight();

        for (int i = 0; i < entries.size(); i++) {
            TimetableEntry entry    = entries.get(i);
            int            subjId   = subjectIds.get(i);
            long           examDay  = DateUtils.toMidnight(entry.examDateMillis);

            // Number of study days = days from today up to (examDay - 1)
            long dayMs  = 24L * 60 * 60 * 1000;
            long cursor = today;

            // Start hour staggered per subject so sessions don't overlap on the same day
            int baseHour = 9 + (i % 4) * 2; // 9, 11, 13, 15

            int durationMinutes = Math.max(30, entry.dailyHours * 60);

            int sessionCount = 0;
            while (cursor < examDay) {
                long daysLeft = (examDay - cursor) / dayMs;

                String titleSuffix = "";
                if (daysLeft == 1) titleSuffix = " ⚠ Last Day!";
                else if (daysLeft <= 3) titleSuffix = " 🔥";

                String sessionTitle = entry.emoji + " " + entry.subjectName
                        + " — Study" + titleSuffix;

                StudySession session = new StudySession(
                        sessionTitle,
                        subjId,
                        cursor,
                        baseHour,
                        0,
                        durationMinutes
                );
                result.add(session);
                sessionCount++;

                cursor += dayMs; // advance one day
            }

            entry.generatedSessionCount = sessionCount;
        }

        return result;
    }

    /** Parse a simple "HH:MM" string into {hour, minute}. Returns {9,0} on failure. */
    public static int[] parseTime(String hhmm) {
        try {
            String[] parts = hhmm.split(":");
            return new int[]{ Integer.parseInt(parts[0].trim()),
                              Integer.parseInt(parts[1].trim()) };
        } catch (Exception e) {
            return new int[]{9, 0};
        }
    }

    /** Compute number of calendar days between two midnight-millis values. */
    public static int daysBetween(long fromMidnight, long toMidnight) {
        long diff = toMidnight - fromMidnight;
        return (int) (diff / (24L * 60 * 60 * 1000));
    }
}
