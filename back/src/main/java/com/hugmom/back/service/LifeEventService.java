package com.hugmom.back.service;

import com.hugmom.back.entity.LifeEvent;

import java.util.List;

public interface LifeEventService {

    List<LifeEvent> getEventsByUserId(String userId);

    List<LifeEvent> getEventsByMemberId(String memberId);

    LifeEvent getEvent(String eventId);

    LifeEvent addEvent(String userId, LifeEvent event);

    LifeEvent updateEvent(String eventId, LifeEvent event);

    void deleteEvent(String eventId);

    List<LifeEvent> getTimeline(String userId, Integer years);
}
