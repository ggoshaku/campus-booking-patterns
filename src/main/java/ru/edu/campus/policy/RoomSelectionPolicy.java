package ru.edu.campus.policy;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;

public interface RoomSelectionPolicy {
    boolean fits(Room room, BookingRequest request);
}
