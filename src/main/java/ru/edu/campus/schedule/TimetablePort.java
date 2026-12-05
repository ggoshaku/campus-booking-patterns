package ru.edu.campus.schedule;

import java.time.LocalDate;
import java.util.List;

public interface TimetablePort {
    List<TimeRange> busyIntervals(String roomId, LocalDate date);
}
