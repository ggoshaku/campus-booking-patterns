package ru.edu.campus.service;

import ru.edu.campus.event.BookingListener;
import ru.edu.campus.event.ConsoleNotifier;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.policy.RoomPolicies;
import ru.edu.campus.policy.RoomSelectionPolicy;
import ru.edu.campus.schedule.LegacyTimetableAdapter;
import ru.edu.campus.schedule.TimeRange;
import ru.edu.campus.schedule.TimetablePort;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class BookingService {
    private final List<Room> rooms;
    private final Map<EventType, RoomSelectionPolicy> policies;
    private final TimetablePort timetable;
    private final List<BookingListener> listeners = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    public BookingService(List<Room> rooms, LegacyTimetableApi legacyApi) {
        this(rooms, RoomPolicies.standard(), new LegacyTimetableAdapter(legacyApi));
        addListener(new ConsoleNotifier());
    }

    public BookingService(List<Room> rooms, Map<EventType, RoomSelectionPolicy> policies,
                          TimetablePort timetable) {
        this.rooms = List.copyOf(rooms);
        this.policies = Map.copyOf(policies);
        this.timetable = Objects.requireNonNull(timetable, "timetable");
    }

    public void addListener(BookingListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public Booking book(BookingRequest request) {
        RoomSelectionPolicy policy = policies.get(request.type());
        if (policy == null) {
            throw new UnsupportedOperationException("Event type not supported: " + request.type());
        }
        List<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            if (policy.fits(room, request) && isFree(room, request)) candidates.add(room);
        }
        candidates.sort(Comparator.comparingInt(Room::capacity));
        if (candidates.isEmpty()) throw new IllegalStateException("No suitable room available");

        Booking booking = new Booking(nextId++, candidates.get(0), request);
        bookings.add(booking);
        listeners.forEach(listener -> listener.bookingCreated(booking));
        return booking;
    }

    public boolean cancel(long bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id() == bookingId) {
                Booking removed = bookings.remove(i);
                listeners.forEach(listener -> listener.bookingCancelled(removed));
                return true;
            }
        }
        return false;
    }

    public List<Booking> allBookings() {
        return List.copyOf(bookings);
    }

    private boolean isFree(Room room, BookingRequest request) {
        for (TimeRange busy : timetable.busyIntervals(room.id(), request.date())) {
            if (overlap(request.start(), request.end(), busy.start(), busy.end())) return false;
        }
        for (Booking current : bookings) {
            if (current.room().id().equals(room.id())
                    && current.request().date().equals(request.date())
                    && overlap(request.start(), request.end(),
                               current.request().start(), current.request().end())) {
                return false;
            }
        }
        return true;
    }

    private boolean overlap(LocalTime firstStart, LocalTime firstEnd,
                            LocalTime secondStart, LocalTime secondEnd) {
        // Intervals are half-open: [start, end). Adjacent events do not collide.
        return firstStart.isBefore(secondEnd) && secondStart.isBefore(firstEnd);
    }
}
