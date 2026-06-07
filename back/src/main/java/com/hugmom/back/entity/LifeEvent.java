package com.hugmom.back.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LifeEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String eventId;

    private String userId;

    private String memberId;

    private String eventType;

    private String eventTitle;

    private String eventDescription;

    private LocalDate eventDate;

    private Boolean isReminder;

    private Integer reminderDaysBefore;

    private String photos;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private transient FamilyMember member;
}
