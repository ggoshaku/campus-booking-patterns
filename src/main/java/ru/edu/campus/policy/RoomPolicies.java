package ru.edu.campus.policy;

import ru.edu.campus.model.EventType;

import java.util.EnumMap;
import java.util.Map;

public final class RoomPolicies {
    private RoomPolicies() { }

    public static Map<EventType, RoomSelectionPolicy> standard() {
        Map<EventType, RoomSelectionPolicy> policies = new EnumMap<>(EventType.class);
        policies.put(EventType.LECTURE, new LecturePolicy());
        policies.put(EventType.EXAM, new ExamPolicy());
        policies.put(EventType.LAB, new LabPolicy());
        policies.put(EventType.HYBRID, new HybridPolicy());
        return policies;
    }
}
