package com.hugmom.back.mapper;

import com.hugmom.back.entity.FamilyRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FamilyRelationMapper {

    List<FamilyRelation> selectByUserId(@Param("userId") String userId);

    List<FamilyRelation> selectByMemberId(@Param("memberId") String memberId);

    FamilyRelation selectByRelationId(@Param("relationId") String relationId);

    FamilyRelation selectByFromAndTo(@Param("fromMemberId") String fromMemberId,
                                     @Param("toMemberId") String toMemberId,
                                     @Param("userId") String userId);

    int insert(FamilyRelation relation);

    int updateByRelationId(FamilyRelation relation);

    int deleteByRelationId(@Param("relationId") String relationId);

    int deleteByMemberId(@Param("memberId") String memberId);
}
