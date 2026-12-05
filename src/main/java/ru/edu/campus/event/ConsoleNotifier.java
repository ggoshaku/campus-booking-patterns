package ru.edu.campus.event;

import ru.edu.campus.model.Booking;

public final class ConsoleNotifier implements BookingListener {
    @Override
    public void bookingCreated(Booking booking) {
        System.out.println("[notification] Confirmed " + booking.id() + " for " + booking.request().organizer());
    }

    @Override
    public void bookingCancelled(Booking booking) {
        System.out.println("[notification] Cancelled " + booking.id());
    }
}
