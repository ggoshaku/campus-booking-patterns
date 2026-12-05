package ru.edu.campus;

import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.event.BookingJournal;
import ru.edu.campus.event.BookingListener;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.policy.RoomPolicies;
import ru.edu.campus.schedule.ModernTimetableAdapter;
import ru.edu.campus.service.BookingService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingListenerTest {
    private final BookingService service = new BookingService(
        DemoData.rooms(), RoomPolicies.standard(), new ModernTimetableAdapter(new ModernTimetableApi()));

    private BookingRequest lecture() {
        return new BookingRequest(EventType.LECTURE, 25, LocalDate.of(2026, 12, 1),
            LocalTime.of(11, 0), LocalTime.of(12, 0), "Test Organizer");
    }

    @Test
    void journalReceivesCreateAndCancel() {
        BookingJournal journal = new BookingJournal();
        service.addListener(journal);
        Booking booking = service.book(lecture());
        service.cancel(booking.id());
        assertEquals(List.of("created #1 A101", "cancelled #1 A101"), journal.entries());
    }

    @Test
    void severalIndependentListenersGetSameEvent() {
        BookingJournal journal = new BookingJournal();
        List<Long> counter = new ArrayList<>();
        service.addListener(journal);
        service.addListener(new BookingListener() {
            @Override
            public void bookingCreated(Booking booking) {
                counter.add(booking.id());
            }
        });
        service.book(lecture());
        assertEquals(List.of(1L), counter);
        assertEquals(1, journal.entries().size());
    }

    @Test
    void unknownCancellationNotifiesNobody() {
        BookingJournal journal = new BookingJournal();
        service.addListener(journal);
        assertFalse(service.cancel(42));
        assertTrue(journal.entries().isEmpty());
    }
}
