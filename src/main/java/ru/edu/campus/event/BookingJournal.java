package ru.edu.campus.event;

import ru.edu.campus.model.Booking;

import java.util.ArrayList;
import java.util.List;

public final class BookingJournal implements BookingListener {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void bookingCreated(Booking booking) {
        entries.add("created #" + booking.id() + " " + booking.room().id());
    }

    @Override
    public void bookingCancelled(Booking booking) {
        entries.add("cancelled #" + booking.id() + " " + booking.room().id());
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }
}
