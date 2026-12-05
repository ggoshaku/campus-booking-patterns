package ru.edu.campus.schedule;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LegacyTimetableAdapterTest {
    @Test
    void parsesSeveralIntervals() {
        assertEquals(List.of(
                new TimeRange(LocalTime.of(9, 0), LocalTime.of(10, 30)),
                new TimeRange(LocalTime.of(12, 0), LocalTime.of(13, 0))),
            LegacyTimetableAdapter.parse("A101", "09:00-10:30; 12:00-13:00"));
    }

    @Test
    void emptyTextMeansRoomIsFree() {
        assertTrue(LegacyTimetableAdapter.parse("A101", "").isEmpty());
    }

    @Test
    void brokenIntervalIsReportedWithRoom() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
            () -> LegacyTimetableAdapter.parse("A101", "9 to 10"));
        assertTrue(e.getMessage().contains("A101"));
    }
}
