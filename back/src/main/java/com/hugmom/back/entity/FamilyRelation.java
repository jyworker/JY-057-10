package com.hugmom.back.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class FamilyRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String relationId;

    private String userId;

    private String fromMemberId;

    private String toMemberId;

    private String relationType;

    private String reverseRelationType;

    private String note;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private transient FamilyMember fromMember;

    private transient FamilyMember toMember;
}
