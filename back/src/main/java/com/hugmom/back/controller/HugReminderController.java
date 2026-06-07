package com.hugmom.back.controller;

import com.hugmom.back.common.Result;
import com.hugmom.back.entity.HugReminder;
import com.hugmom.back.service.HugReminderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/hug-reminder")
public class HugReminderController {

    @Autowired
    private HugReminderService hugReminderService;

    @GetMapping("/today")
    public Result<List<HugReminder>> getTodayReminders(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        List<HugReminder> reminders = hugReminderService.getTodayReminders(userId);
        return Result.success("获取今日提醒成功", reminders);
    }

    @GetMapping("/upcoming")
    public Result<List<HugReminder>> getUpcomingReminders(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "30") Integer days) {
        String userId = (String) request.getAttribute("userId");
        List<HugReminder> reminders = hugReminderService.getUpcomingReminders(userId, days);
        return Result.success("获取即将到来的提醒成功", reminders);
    }

    @GetMapping("/urgent")
    public Result<HugReminder> getMostUrgentReminder(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        HugReminder reminder = hugReminderService.getMostUrgentReminder(userId);
        return Result.success("获取最紧急提醒成功", reminder);
    }
}
