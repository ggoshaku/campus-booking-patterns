package ru.edu.campus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.policy.RoomPolicies;
import ru.edu.campus.schedule.LegacyTimetableAdapter;
import ru.edu.campus.schedule.ModernTimetableAdapter;
import ru.edu.campus.schedule.TimetablePort;
import ru.edu.campus.service.BookingService;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class TimetableSourceTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    private final TimetablePort legacy = new LegacyTimetableAdapter(new LegacyTimetableApi());
    private final TimetablePort modern = new ModernTimetableAdapter(new ModernTimetableApi());

    private static BookingRequest request(EventType type, int attendees, LocalDate date, String start, String end) {
        return new BookingRequest(type, attendees, date, LocalTime.parse(start), LocalTime.parse(end), "Test Organizer");
    }

    private static String bookedRoom(TimetablePort timetable, BookingRequest request) {
        return new BookingService(DemoData.rooms(), RoomPolicies.standard(), timetable).book(request).room().id();
    }

    @ParameterizedTest(name = "{0} {1} чел. {2}-{3} -> {4}")
    @CsvSource({
        "LECTURE, 25, 11:00, 12:00, A101",
        "EXAM,    21, 11:00, 12:00, D401",
        "LAB,     16, 12:00, 13:00, B201",
        "HYBRID,  25, 11:00, 12:00, A101",
        "HYBRID,  25, 09:30, 10:00, E201",
        "LECTURE, 25, 10:30, 11:00, A101",
        "LAB,     16, 11:00, 12:00, B201",
        "LECTURE, 45, 11:30, 12:30, D401",
    })
    void bothSourcesSelectSameRoom(EventType type, int attendees, String start, String end, String expected) {
        BookingRequest request = request(type, attendees, DAY, start, end);
        assertEquals(expected, bookedRoom(legacy, request));
        assertEquals(expected, bookedRoom(modern, request));
    }

    @Test
    void modernSourceConflictMovesBookingToNextRoom() {
        assertEquals("E201", bookedRoom(modern, request(EventType.LECTURE, 25, DAY, "09:30", "10:00")));
    }

    @Test
    void bothSourcesRejectWhenOnlySuitableRoomIsBusy() {
        BookingRequest lab = request(EventType.LAB, 16, DAY, "10:30", "11:30");
        assertThrows(IllegalStateException.class, () -> bookedRoom(legacy, lab));
        assertThrows(IllegalStateException.class, () -> bookedRoom(modern, lab));
    }

    @Test
    void bothSourcesReportSameBusyIntervals() {
        for (String room : new String[] {"A101", "A102", "E201", "D401", "B201", "C301"}) {
            assertEquals(legacy.busyIntervals(room, DAY), modern.busyIntervals(room, DAY), room);
        }
    }

    @Test
    void otherDateIsFreeInBothSources() {
        LocalDate nextDay = DAY.plusDays(1);
        assertTrue(legacy.busyIntervals("A101", nextDay).isEmpty());
        assertTrue(modern.busyIntervals("A101", nextDay).isEmpty());
        assertEquals("A101", bookedRoom(modern, request(EventType.LECTURE, 25, nextDay, "09:30", "10:00")));
    }

    @Test
    void timetableSourceIsRequired() {
        assertThrows(NullPointerException.class,
            () -> new BookingService(DemoData.rooms(), RoomPolicies.standard(), null));
    }
}
