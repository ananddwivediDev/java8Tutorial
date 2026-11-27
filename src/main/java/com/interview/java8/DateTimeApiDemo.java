package com.interview.java8;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.Period;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

import static com.interview.util.Printer.*;

/**
 * Topic: java.time (JSR-310) - LocalDate/Time, ZonedDateTime, Instant, Period, Duration, formatting,
 * adjusters. Fixed dates are used so the output is reproducible.
 */
public class DateTimeApiDemo {

    public static void main(String[] args) {
        title("Date & Time API (Java 8 java.time)");

        section("LocalDate, LocalTime, LocalDateTime (no time zone)");
        LocalDate date = LocalDate.of(2024, Month.FEBRUARY, 28);
        LocalTime time = LocalTime.of(14, 30, 15);
        LocalDateTime dateTime = LocalDateTime.of(date, time);
        show("date", date);
        show("time", time);
        show("dateTime", dateTime);
        show("plusDays(1) (leap year!)", date.plusDays(1));
        show("plusMonths(1)", date.plusMonths(1));
        show("isLeapYear", date.isLeapYear());
        show("getDayOfWeek", date.getDayOfWeek());
        show("withDayOfMonth(1)", date.withDayOfMonth(1));
        show("original is unchanged (immutable)", date);
        show("LocalDate.now() exists", LocalDate.now() != null);

        section("Comparisons");
        LocalDate other = LocalDate.parse("2024-12-25");
        show("isBefore", date.isBefore(other));
        show("isAfter", date.isAfter(other));
        show("ChronoUnit.DAYS.between", ChronoUnit.DAYS.between(date, other));

        section("Period (date based) and Duration (time based)");
        LocalDate birth = LocalDate.of(1995, 8, 15);
        Period age = Period.between(birth, LocalDate.of(2026, 11, 27));
        show("age as Period", age.getYears() + " years " + age.getMonths() + " months " + age.getDays() + " days");
        Duration d = Duration.between(LocalTime.of(9, 0), LocalTime.of(17, 45));
        show("work duration", d + " = " + d.toHours() + "h " + d.toMinutesPart() + "m");
        show("Duration.ofMinutes(135)", Duration.ofMinutes(135));

        section("Time zones: ZonedDateTime, ZoneId, Instant");
        ZonedDateTime india = ZonedDateTime.of(dateTime, ZoneId.of("Asia/Kolkata"));
        ZonedDateTime ny = india.withZoneSameInstant(ZoneId.of("America/New_York"));
        show("Asia/Kolkata", india);
        show("same instant in New York", ny);
        Instant instant = india.toInstant();
        show("Instant (UTC)", instant);
        show("epochSecond", instant.getEpochSecond());

        section("Formatting and parsing");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
        show("format", dateTime.format(fmt));
        show("parse", LocalDateTime.parse("01-Jan-2025 09:15", fmt));
        show("ISO_DATE", date.format(DateTimeFormatter.ISO_DATE));

        section("TemporalAdjusters");
        show("first day of month", date.with(TemporalAdjusters.firstDayOfMonth()));
        show("last day of month", date.with(TemporalAdjusters.lastDayOfMonth()));
        show("next Monday", date.with(TemporalAdjusters.next(DayOfWeek.MONDAY)));
        show("YearMonth.lengthOfMonth()", YearMonth.of(2023, 2).lengthOfMonth());

        section("Legacy conversion");
        java.util.Date legacy = java.util.Date.from(instant);
        show("Date -> Instant -> LocalDate", legacy.toInstant().atZone(ZoneId.of("UTC")).toLocalDate());

        section("Interview questions");
        qa("Problems with java.util.Date and Calendar?",
                "Mutable (not thread-safe), months 0-based, year offset 1900, confusing API,\n"
                        + "SimpleDateFormat not thread-safe, poor time-zone support.");
        qa("Key features of java.time?",
                "Immutable & thread-safe, fluent API, clear separation: LocalDate/LocalTime/LocalDateTime (no zone),\n"
                        + "ZonedDateTime/OffsetDateTime (with zone), Instant (machine timestamp), Period/Duration.\n"
                        + "DateTimeFormatter is thread-safe.");
        qa("Period vs Duration?", "Period: years/months/days (date based). Duration: seconds/nanos (time based).");
        qa("LocalDateTime vs ZonedDateTime vs Instant?",
                "LocalDateTime: wall-clock without zone. ZonedDateTime: with zone rules (DST).\n"
                        + "Instant: a point on the UTC timeline - use for storing timestamps.");
        qa("How to calculate age from date of birth?", "Period.between(dob, LocalDate.now()).getYears().");
    }
}
