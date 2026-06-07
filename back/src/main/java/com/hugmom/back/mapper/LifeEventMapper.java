package com.hugmom.back.mapper;

import com.hugmom.back.entity.LifeEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface LifeEventMapper {

    List<LifeEvent> selectByUserId(@Param("userId") String userId);

    List<LifeEvent> selectByMemberId(@Param("memberId") String memberId);

    LifeEvent selectByEventId(@Param("eventId") String eventId);

    List<LifeEvent> selectUpcomingEvents(@Param("userId") String userId,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    int insert(LifeEvent event);

    int updateByEventId(LifeEvent event);

    int deleteByEventId(@Param("eventId") String eventId);

    int deleteByMemberId(@Param("memberId") String memberId);
}
