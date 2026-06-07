package com.hugmom.back.service;

import com.hugmom.back.entity.FamilyRelation;

import java.util.List;
import java.util.Map;

public interface FamilyRelationService {

    List<FamilyRelation> getRelationsByUserId(String userId);

    List<FamilyRelation> getRelationsByMemberId(String memberId);

    FamilyRelation getRelation(String relationId);

    FamilyRelation addRelation(String userId, FamilyRelation relation);

    FamilyRelation updateRelation(String relationId, FamilyRelation relation);

    void deleteRelation(String relationId);

    Map<String, Object> getRelationGraph(String userId);
}
