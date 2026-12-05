package ru.edu.campus.policy;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;

public final class LabPolicy implements RoomSelectionPolicy {
    @Override
    public boolean fits(Room room, BookingRequest request) {
        return room.type() == RoomType.COMPUTER_LAB
            && room.capacity() >= request.attendees();
    }
}
