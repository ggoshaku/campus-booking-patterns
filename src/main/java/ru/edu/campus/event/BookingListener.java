package ru.edu.campus.event;

import ru.edu.campus.model.Booking;

public interface BookingListener {
    default void bookingCreated(Booking booking) { }

    default void bookingCancelled(Booking booking) { }
}
