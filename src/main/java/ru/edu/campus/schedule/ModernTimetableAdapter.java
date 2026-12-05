package ru.edu.campus.schedule;

import ru.edu.campus.external.ModernTimetableApi;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class ModernTimetableAdapter implements TimetablePort {
    private final ModernTimetableApi api;

    public ModernTimetableAdapter(ModernTimetableApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @Override
    public List<TimeRange> busyIntervals(String roomId, LocalDate date) {
        return api.occupiedSlots(date).stream()
            .filter(slot -> slot.roomId().equals(roomId) && slot.date().equals(date))
            .map(slot -> new TimeRange(slot.start(), slot.end()))
            .toList();
    }
}
