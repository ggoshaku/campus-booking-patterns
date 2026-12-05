package ru.edu.campus;

import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;
import ru.edu.campus.policy.LecturePolicy;
import ru.edu.campus.policy.RoomPolicies;
import ru.edu.campus.policy.RoomSelectionPolicy;
import ru.edu.campus.schedule.LegacyTimetableAdapter;
import ru.edu.campus.service.BookingService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RoomPolicyTest {
    private final LocalDate day = LocalDate.of(2026, 12, 1);

    private BookingRequest request(EventType type, int attendees, String start, String end) {
        return new BookingRequest(type, attendees, day,
            LocalTime.parse(start), LocalTime.parse(end), "Test Organizer");
    }

    private BookingService demoService() {
        return new BookingService(DemoData.rooms(), new LegacyTimetableApi());
    }

    @Test
    void hybridSelectsSmallestRoomWithProjectorAndVideo() {
        assertEquals("A101", demoService().book(request(EventType.HYBRID, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void hybridSkipsBestRoomWhenItIsBusy() {
        assertEquals("E201", demoService().book(request(EventType.HYBRID, 25, "09:30", "10:00")).room().id());
    }

    @Test
    void hybridIgnoresRoomWithoutVideoSystem() {
        assertEquals("D401", demoService().book(request(EventType.HYBRID, 40, "13:00", "14:00")).room().id());
    }

    @Test
    void hybridNeverUsesComputerLab() {
        List<Room> rooms = List.of(
            new Room("LAB1", RoomType.COMPUTER_LAB, 22, true, true),
            new Room("HALL1", RoomType.LECTURE_HALL, 40, true, true));
        BookingService service = new BookingService(rooms, new LegacyTimetableApi());
        assertEquals("HALL1", service.book(request(EventType.HYBRID, 20, "13:00", "14:00")).room().id());
    }

    @Test
    void newPolicyIsPluggedInWithoutChangingService() {
        Map<EventType, RoomSelectionPolicy> policies = new EnumMap<>(EventType.class);
        policies.put(EventType.LECTURE, (room, req) ->
            room.type() == RoomType.SEMINAR_ROOM && room.capacity() >= req.attendees());
        BookingService service = new BookingService(DemoData.rooms(), policies, new LegacyTimetableAdapter(new LegacyTimetableApi()));
        assertEquals("C301", service.book(request(EventType.LECTURE, 15, "11:00", "12:00")).room().id());
    }

    @Test
    void typeWithoutPolicyIsRejected() {
        Map<EventType, RoomSelectionPolicy> onlyLecture = Map.of(EventType.LECTURE, new LecturePolicy());
        BookingService service = new BookingService(DemoData.rooms(), onlyLecture, new LegacyTimetableAdapter(new LegacyTimetableApi()));
        assertThrows(UnsupportedOperationException.class,
            () -> service.book(request(EventType.HYBRID, 10, "11:00", "12:00")));
    }

    @Test
    void standardPoliciesCoverEveryEventType() {
        assertEquals(EventType.values().length, RoomPolicies.standard().size());
    }
}
