package ru.edu.campus.schedule;

import ru.edu.campus.external.LegacyTimetableApi;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class LegacyTimetableAdapter implements TimetablePort {
    private final LegacyTimetableApi api;

    public LegacyTimetableAdapter(LegacyTimetableApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @Override
    public List<TimeRange> busyIntervals(String roomId, LocalDate date) {
        String text = api.loadBusyHours(date.toString()).getOrDefault(roomId, "");
        return parse(roomId, text);
    }

    static List<TimeRange> parse(String roomId, String text) {
        if (text == null || text.isBlank()) return List.of();
        List<TimeRange> result = new ArrayList<>();
        for (String interval : text.split(";")) {
            String[] parts = interval.trim().split("-");
            if (parts.length != 2) {
                throw new IllegalStateException("Legacy timetable: bad interval '" + interval + "' for " + roomId);
            }
            try {
                result.add(new TimeRange(LocalTime.parse(parts[0].trim()), LocalTime.parse(parts[1].trim())));
            } catch (DateTimeParseException | IllegalArgumentException e) {
                throw new IllegalStateException("Legacy timetable: bad interval '" + interval + "' for " + roomId, e);
            }
        }
        return result;
    }
}
