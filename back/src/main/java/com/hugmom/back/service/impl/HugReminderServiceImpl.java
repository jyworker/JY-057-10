package com.hugmom.back.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.hugmom.back.entity.FamilyMember;
import com.hugmom.back.entity.HugReminder;
import com.hugmom.back.entity.LifeEvent;
import com.hugmom.back.mapper.FamilyMemberMapper;
import com.hugmom.back.mapper.LifeEventMapper;
import com.hugmom.back.service.HugReminderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class HugReminderServiceImpl implements HugReminderService {

    @Autowired
    private LifeEventMapper lifeEventMapper;

    @Autowired
    private FamilyMemberMapper familyMemberMapper;

    private static final Map<String, String> EVENT_TYPE_MESSAGES = new HashMap<>();

    static {
        EVENT_TYPE_MESSAGES.put("birthday", "今天是{nickname}的生日，给{nickname}一个拥抱吧！");
        EVENT_TYPE_MESSAGES.put("wedding", "今天是{nickname}的结婚纪念日，别忘了表达爱意哦！");
        EVENT_TYPE_MESSAGES.put("anniversary", "今天是{nickname}的纪念日，给{nickname}一个温暖的拥抱吧！");
        EVENT_TYPE_MESSAGES.put("mother_day", "今天是母亲节，给妈妈一个深情的拥抱吧！");
        EVENT_TYPE_MESSAGES.put("father_day", "今天是父亲节，给爸爸一个温暖的拥抱吧！");
        EVENT_TYPE_MESSAGES.put("birth", "今天是{nickname}的诞辰纪念日，表达你的思念吧！");
        EVENT_TYPE_MESSAGES.put("death", "今天是{nickname}的忌日，在心里给{nickname}一个拥抱吧！");
    }

    private static final Map<String, String> RELATION_TYPE_NICKNAMES = new HashMap<>();

    static {
        RELATION_TYPE_NICKNAMES.put("mother", "妈妈");
        RELATION_TYPE_NICKNAMES.put("father", "爸爸");
        RELATION_TYPE_NICKNAMES.put("grandmother", "奶奶");
        RELATION_TYPE_NICKNAMES.put("grandfather", "爷爷");
        RELATION_TYPE_NICKNAMES.put("spouse", "爱人");
        RELATION_TYPE_NICKNAMES.put("son", "儿子");
        RELATION_TYPE_NICKNAMES.put("daughter", "女儿");
        RELATION_TYPE_NICKNAMES.put("sibling", "兄弟姐妹");
    }

    @Override
    public List<HugReminder> getTodayReminders(String userId) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today;
        return getRemindersInRange(userId, today, endDate);
    }

    @Override
    public List<HugReminder> getUpcomingReminders(String userId, Integer days) {
        LocalDate today = LocalDate.now();
        int daysToCheck = (days != null && days > 0) ? days : 30;
        LocalDate endDate = today.plusDays(daysToCheck);
        return getRemindersInRange(userId, today, endDate);
    }

    @Override
    public HugReminder getMostUrgentReminder(String userId) {
        List<HugReminder> reminders = getUpcomingReminders(userId, 30);
        if (reminders.isEmpty()) {
            return createDefaultReminder(userId);
        }
        reminders.sort(Comparator.comparingInt(HugReminder::getDaysUntil));
        return reminders.get(0);
    }

    private List<HugReminder> getRemindersInRange(String userId, LocalDate startDate, LocalDate endDate) {
        List<HugReminder> reminders = new ArrayList<>();
        List<LifeEvent> events = lifeEventMapper.selectUpcomingEvents(userId, startDate, endDate);

        for (LifeEvent event : events) {
            HugReminder reminder = buildReminderFromEvent(event, startDate);
            if (reminder != null && reminder.getDaysUntil() >= 0 && reminder.getDaysUntil() <= Period.between(startDate, endDate).getDays()) {
                reminders.add(reminder);
            }
        }

        List<HugReminder> holidayReminders = generateHolidayReminders(userId, startDate, endDate);
        reminders.addAll(holidayReminders);

        reminders.sort(Comparator.comparingInt(HugReminder::getDaysUntil));
        return reminders;
    }

    private HugReminder buildReminderFromEvent(LifeEvent event, LocalDate today) {
        if (event == null || event.getEventDate() == null) {
            return null;
        }

        LocalDate eventDateThisYear = event.getEventDate().withYear(today.getYear());
        if (eventDateThisYear.isBefore(today)) {
            eventDateThisYear = eventDateThisYear.plusYears(1);
        }

        int daysUntil = Period.between(today, eventDateThisYear).getDays();

        if (event.getIsReminder() != null && !event.getIsReminder()) {
            return null;
        }

        if (event.getReminderDaysBefore() != null && daysUntil > event.getReminderDaysBefore()) {
            return null;
        }

        HugReminder reminder = new HugReminder();
        reminder.setReminderId("reminder_" + IdUtil.simpleUUID());
        reminder.setMemberId(event.getMemberId());
        reminder.setEventType(event.getEventType());
        reminder.setEventTitle(event.getEventTitle());
        reminder.setEventDate(eventDateThisYear);
        reminder.setDaysUntil(daysUntil);

        FamilyMember member = familyMemberMapper.selectByMemberId(event.getMemberId());
        if (member != null) {
            reminder.setMemberName(member.getName());
            reminder.setMemberNickname(StrUtil.isNotBlank(member.getNickname()) ? member.getNickname() : member.getName());
            reminder.setRelationType(member.getRelationship());

            String messageTemplate = EVENT_TYPE_MESSAGES.getOrDefault(event.getEventType(),
                    "今天是{nickname}的{eventTitle}，记得给{nickname}一个拥抱！");
            String message = messageTemplate.replace("{nickname}", reminder.getMemberNickname())
                    .replace("{eventTitle}", event.getEventTitle());
            reminder.setMessage(message);
        }

        if (daysUntil == 0) {
            reminder.setUrgencyLevel("today");
        } else if (daysUntil <= 3) {
            reminder.setUrgencyLevel("urgent");
        } else if (daysUntil <= 7) {
            reminder.setUrgencyLevel("upcoming");
        } else {
            reminder.setUrgencyLevel("normal");
        }

        return reminder;
    }

    private List<HugReminder> generateHolidayReminders(String userId, LocalDate startDate, LocalDate endDate) {
        List<HugReminder> reminders = new ArrayList<>();
        int currentYear = startDate.getYear();

        LocalDate mothersDay = getMothersDay(currentYear);
        if (isDateInRange(mothersDay, startDate, endDate)) {
            reminders.add(createHolidayReminder(userId, "mother_day", "母亲节", mothersDay,
                    "今天是母亲节，给妈妈一个深情的拥抱吧！"));
        }

        LocalDate fathersDay = getFathersDay(currentYear);
        if (isDateInRange(fathersDay, startDate, endDate)) {
            reminders.add(createHolidayReminder(userId, "father_day", "父亲节", fathersDay,
                    "今天是父亲节，给爸爸一个温暖的拥抱吧！"));
        }

        LocalDate nextYearMothersDay = getMothersDay(currentYear + 1);
        if (isDateInRange(nextYearMothersDay, startDate, endDate)) {
            reminders.add(createHolidayReminder(userId, "mother_day", "母亲节", nextYearMothersDay,
                    "今天是母亲节，给妈妈一个深情的拥抱吧！"));
        }

        LocalDate nextYearFathersDay = getFathersDay(currentYear + 1);
        if (isDateInRange(nextYearFathersDay, startDate, endDate)) {
            reminders.add(createHolidayReminder(userId, "father_day", "父亲节", nextYearFathersDay,
                    "今天是父亲节，给爸爸一个温暖的拥抱吧！"));
        }

        return reminders;
    }

    private HugReminder createHolidayReminder(String userId, String eventType, String eventTitle,
                                              LocalDate eventDate, String message) {
        LocalDate today = LocalDate.now();
        int daysUntil = Period.between(today, eventDate).getDays();

        HugReminder reminder = new HugReminder();
        reminder.setReminderId("reminder_holiday_" + eventType + "_" + eventDate.getYear());
        reminder.setEventType(eventType);
        reminder.setEventTitle(eventTitle);
        reminder.setEventDate(eventDate);
        reminder.setDaysUntil(daysUntil);
        reminder.setMessage(message);

        if (daysUntil == 0) {
            reminder.setUrgencyLevel("today");
        } else if (daysUntil <= 3) {
            reminder.setUrgencyLevel("urgent");
        } else if (daysUntil <= 7) {
            reminder.setUrgencyLevel("upcoming");
        } else {
            reminder.setUrgencyLevel("normal");
        }

        List<FamilyMember> members = familyMemberMapper.selectByUserId(userId);
        for (FamilyMember member : members) {
            if ("母亲".equals(member.getRelationship()) && "mother_day".equals(eventType)) {
                reminder.setMemberId(member.getMemberId());
                reminder.setMemberName(member.getName());
                reminder.setMemberNickname(StrUtil.isNotBlank(member.getNickname()) ? member.getNickname() : member.getName());
                reminder.setRelationType(member.getRelationship());
                break;
            }
            if ("父亲".equals(member.getRelationship()) && "father_day".equals(eventType)) {
                reminder.setMemberId(member.getMemberId());
                reminder.setMemberName(member.getName());
                reminder.setMemberNickname(StrUtil.isNotBlank(member.getNickname()) ? member.getNickname() : member.getName());
                reminder.setRelationType(member.getRelationship());
                break;
            }
        }

        return reminder;
    }

    private LocalDate getMothersDay(int year) {
        LocalDate mayFirst = LocalDate.of(year, 5, 1);
        int dayOfWeek = mayFirst.getDayOfWeek().getValue();
        int daysToAdd = (7 - dayOfWeek + 1) % 7 + 7;
        return mayFirst.plusDays(daysToAdd);
    }

    private LocalDate getFathersDay(int year) {
        LocalDate juneFirst = LocalDate.of(year, 6, 1);
        int dayOfWeek = juneFirst.getDayOfWeek().getValue();
        int daysToAdd = (7 - dayOfWeek + 1) % 7 + 14;
        return juneFirst.plusDays(daysToAdd);
    }

    private boolean isDateInRange(LocalDate date, LocalDate start, LocalDate end) {
        return !date.isBefore(start) && !date.isAfter(end);
    }

    private HugReminder createDefaultReminder(String userId) {
        List<FamilyMember> members = familyMemberMapper.selectByUserId(userId);
        FamilyMember targetMember = null;
        for (FamilyMember member : members) {
            if ("母亲".equals(member.getRelationship()) || "妈妈".equals(member.getNickname())) {
                targetMember = member;
                break;
            }
        }
        if (targetMember == null && !members.isEmpty()) {
            targetMember = members.get(0);
        }

        HugReminder reminder = new HugReminder();
        reminder.setReminderId("reminder_default_" + IdUtil.simpleUUID());
        reminder.setDaysUntil(0);
        reminder.setUrgencyLevel("today");

        if (targetMember != null) {
            reminder.setMemberId(targetMember.getMemberId());
            reminder.setMemberName(targetMember.getName());
            reminder.setMemberNickname(StrUtil.isNotBlank(targetMember.getNickname()) ? targetMember.getNickname() : targetMember.getName());
            reminder.setRelationType(targetMember.getRelationship());
            reminder.setMessage("今天也别忘了给" + reminder.getMemberNickname() + "一个温暖的拥抱哦！");
        } else {
            reminder.setMessage("今天也别忘了给家人一个温暖的拥抱哦！");
        }

        return reminder;
    }
}
