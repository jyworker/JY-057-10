package com.hugmom.back.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.hugmom.back.common.BusinessException;
import com.hugmom.back.common.ResultCode;
import com.hugmom.back.entity.FamilyMember;
import com.hugmom.back.entity.LifeEvent;
import com.hugmom.back.mapper.FamilyMemberMapper;
import com.hugmom.back.mapper.LifeEventMapper;
import com.hugmom.back.service.LifeEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class LifeEventServiceImpl implements LifeEventService {

    @Autowired
    private LifeEventMapper lifeEventMapper;

    @Autowired
    private FamilyMemberMapper familyMemberMapper;

    @Override
    public List<LifeEvent> getEventsByUserId(String userId) {
        List<LifeEvent> events = lifeEventMapper.selectByUserId(userId);
        enrichEventsWithMembers(events);
        return events;
    }

    @Override
    public List<LifeEvent> getEventsByMemberId(String memberId) {
        List<LifeEvent> events = lifeEventMapper.selectByMemberId(memberId);
        enrichEventsWithMembers(events);
        return events;
    }

    @Override
    public LifeEvent getEvent(String eventId) {
        LifeEvent event = lifeEventMapper.selectByEventId(eventId);
        if (event == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "事件不存在");
        }
        enrichEventsWithMembers(Collections.singletonList(event));
        return event;
    }

    @Override
    public LifeEvent addEvent(String userId, LifeEvent event) {
        if (StrUtil.isBlank(event.getMemberId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "成员不能为空");
        }
        if (StrUtil.isBlank(event.getEventType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "事件类型不能为空");
        }
        if (StrUtil.isBlank(event.getEventTitle())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "事件标题不能为空");
        }
        if (event.getEventDate() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "事件日期不能为空");
        }

        event.setEventId("event_" + IdUtil.simpleUUID());
        event.setUserId(userId);
        if (event.getIsReminder() == null) {
            event.setIsReminder(true);
        }
        if (event.getReminderDaysBefore() == null) {
            event.setReminderDaysBefore(7);
        }

        int rows = lifeEventMapper.insert(event);
        if (rows == 0) {
            throw new BusinessException("添加事件失败");
        }

        log.info("添加生命周期事件成功: eventId={}, memberId={}, type={}, title={}",
                event.getEventId(), event.getMemberId(), event.getEventType(), event.getEventTitle());
        return event;
    }

    @Override
    public LifeEvent updateEvent(String eventId, LifeEvent event) {
        LifeEvent existEvent = getEvent(eventId);

        event.setEventId(eventId);
        int rows = lifeEventMapper.updateByEventId(event);
        if (rows == 0) {
            throw new BusinessException("更新事件失败");
        }

        log.info("更新生命周期事件成功: eventId={}", eventId);
        return getEvent(eventId);
    }

    @Override
    public void deleteEvent(String eventId) {
        int rows = lifeEventMapper.deleteByEventId(eventId);
        if (rows == 0) {
            throw new BusinessException("删除事件失败");
        }
        log.info("删除生命周期事件成功: eventId={}", eventId);
    }

    @Override
    public List<LifeEvent> getTimeline(String userId, Integer years) {
        List<LifeEvent> events = getEventsByUserId(userId);
        if (years != null && years > 0) {
            LocalDate cutoffDate = LocalDate.now().minusYears(years);
            events.removeIf(event -> event.getEventDate() != null && event.getEventDate().isBefore(cutoffDate));
        }
        events.sort((e1, e2) -> {
            if (e1.getEventDate() == null && e2.getEventDate() == null) return 0;
            if (e1.getEventDate() == null) return 1;
            if (e2.getEventDate() == null) return -1;
            return e1.getEventDate().compareTo(e2.getEventDate());
        });
        return events;
    }

    private void enrichEventsWithMembers(List<LifeEvent> events) {
        for (LifeEvent event : events) {
            if (StrUtil.isNotBlank(event.getMemberId())) {
                FamilyMember member = familyMemberMapper.selectByMemberId(event.getMemberId());
                event.setMember(member);
            }
        }
    }
}
