package com.hugmom.back.controller;

import com.hugmom.back.common.Result;
import com.hugmom.back.entity.LifeEvent;
import com.hugmom.back.service.LifeEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/life-event")
public class LifeEventController {

    @Autowired
    private LifeEventService lifeEventService;

    @GetMapping("/timeline")
    public Result<List<LifeEvent>> getTimeline(
            HttpServletRequest request,
            @RequestParam(required = false) Integer years) {
        String userId = (String) request.getAttribute("userId");
        List<LifeEvent> events = lifeEventService.getTimeline(userId, years);
        return Result.success("获取时间轴成功", events);
    }

    @GetMapping("/list")
    public Result<List<LifeEvent>> getEvents(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        List<LifeEvent> events = lifeEventService.getEventsByUserId(userId);
        return Result.success("获取事件列表成功", events);
    }

    @GetMapping("/member/{memberId}")
    public Result<List<LifeEvent>> getEventsByMember(@PathVariable String memberId) {
        List<LifeEvent> events = lifeEventService.getEventsByMemberId(memberId);
        return Result.success("获取成员事件成功", events);
    }

    @GetMapping("/{eventId}")
    public Result<LifeEvent> getEvent(@PathVariable String eventId) {
        LifeEvent event = lifeEventService.getEvent(eventId);
        return Result.success("获取事件详情成功", event);
    }

    @PostMapping
    public Result<LifeEvent> addEvent(
            HttpServletRequest request,
            @RequestBody LifeEvent event) {
        String userId = (String) request.getAttribute("userId");
        LifeEvent newEvent = lifeEventService.addEvent(userId, event);
        return Result.success("添加事件成功", newEvent);
    }

    @PutMapping("/{eventId}")
    public Result<LifeEvent> updateEvent(
            @PathVariable String eventId,
            @RequestBody LifeEvent event) {
        LifeEvent updatedEvent = lifeEventService.updateEvent(eventId, event);
        return Result.success("更新事件成功", updatedEvent);
    }

    @DeleteMapping("/{eventId}")
    public Result<Void> deleteEvent(@PathVariable String eventId) {
        lifeEventService.deleteEvent(eventId);
        return Result.success("删除事件成功", null);
    }
}
