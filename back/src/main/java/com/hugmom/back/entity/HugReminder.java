package com.hugmom.back.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class HugReminder implements Serializable {

    private static final long serialVersionUID = 1L;

    private String reminderId;

    private String memberId;

    private String memberName;

    private String memberNickname;

    private String relationType;

    private String eventType;

    private String eventTitle;

    private LocalDate eventDate;

    private Integer daysUntil;

    private String message;

    private String urgencyLevel;
}
