package com.hugmom.back.service;

import com.hugmom.back.entity.HugReminder;

import java.util.List;

public interface HugReminderService {

    List<HugReminder> getTodayReminders(String userId);

    List<HugReminder> getUpcomingReminders(String userId, Integer days);

    HugReminder getMostUrgentReminder(String userId);
}
