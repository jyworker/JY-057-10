package com.hugmom.back.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.hugmom.back.common.BusinessException;
import com.hugmom.back.common.ResultCode;
import com.hugmom.back.entity.FamilyMember;
import com.hugmom.back.entity.FamilyRelation;
import com.hugmom.back.mapper.FamilyMemberMapper;
import com.hugmom.back.mapper.FamilyRelationMapper;
import com.hugmom.back.service.FamilyRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class FamilyRelationServiceImpl implements FamilyRelationService {

    @Autowired
    private FamilyRelationMapper familyRelationMapper;

    @Autowired
    private FamilyMemberMapper familyMemberMapper;

    private static final Map<String, String> RELATION_REVERSE_MAP = new HashMap<>();

    static {
        RELATION_REVERSE_MAP.put("father", "son");
        RELATION_REVERSE_MAP.put("mother", "daughter");
        RELATION_REVERSE_MAP.put("son", "father");
        RELATION_REVERSE_MAP.put("daughter", "mother");
        RELATION_REVERSE_MAP.put("spouse", "spouse");
        RELATION_REVERSE_MAP.put("sibling", "sibling");
        RELATION_REVERSE_MAP.put("grandfather", "grandson");
        RELATION_REVERSE_MAP.put("grandmother", "granddaughter");
        RELATION_REVERSE_MAP.put("grandson", "grandfather");
        RELATION_REVERSE_MAP.put("granddaughter", "grandmother");
        RELATION_REVERSE_MAP.put("uncle", "nephew");
        RELATION_REVERSE_MAP.put("aunt", "niece");
        RELATION_REVERSE_MAP.put("nephew", "uncle");
        RELATION_REVERSE_MAP.put("niece", "aunt");
        RELATION_REVERSE_MAP.put("other", "other");
    }

    @Override
    public List<FamilyRelation> getRelationsByUserId(String userId) {
        List<FamilyRelation> relations = familyRelationMapper.selectByUserId(userId);
        enrichRelationsWithMembers(relations);
        return relations;
    }

    @Override
    public List<FamilyRelation> getRelationsByMemberId(String memberId) {
        List<FamilyRelation> relations = familyRelationMapper.selectByMemberId(memberId);
        enrichRelationsWithMembers(relations);
        return relations;
    }

    @Override
    public FamilyRelation getRelation(String relationId) {
        FamilyRelation relation = familyRelationMapper.selectByRelationId(relationId);
        if (relation == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "关系不存在");
        }
        enrichRelationsWithMembers(Collections.singletonList(relation));
        return relation;
    }

    @Override
    public FamilyRelation addRelation(String userId, FamilyRelation relation) {
        if (StrUtil.isBlank(relation.getFromMemberId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "起始成员不能为空");
        }
        if (StrUtil.isBlank(relation.getToMemberId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "目标成员不能为空");
        }
        if (StrUtil.isBlank(relation.getRelationType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "关系类型不能为空");
        }
        if (relation.getFromMemberId().equals(relation.getToMemberId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "不能与自己建立关系");
        }

        FamilyRelation existRelation = familyRelationMapper.selectByFromAndTo(
                relation.getFromMemberId(), relation.getToMemberId(), userId);
        if (existRelation != null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该关系已存在");
        }

        String reverseType = RELATION_REVERSE_MAP.getOrDefault(relation.getRelationType(), "other");
        relation.setReverseRelationType(reverseType);
        relation.setRelationId("rel_" + IdUtil.simpleUUID());
        relation.setUserId(userId);

        int rows = familyRelationMapper.insert(relation);
        if (rows == 0) {
            throw new BusinessException("添加关系失败");
        }

        log.info("添加家庭关系成功: relationId={}, from={}, to={}, type={}",
                relation.getRelationId(), relation.getFromMemberId(), relation.getToMemberId(), relation.getRelationType());
        return relation;
    }

    @Override
    public FamilyRelation updateRelation(String relationId, FamilyRelation relation) {
        FamilyRelation existRelation = getRelation(relationId);

        if (StrUtil.isNotBlank(relation.getRelationType())) {
            String reverseType = RELATION_REVERSE_MAP.getOrDefault(relation.getRelationType(), "other");
            relation.setReverseRelationType(reverseType);
        }

        relation.setRelationId(relationId);
        int rows = familyRelationMapper.updateByRelationId(relation);
        if (rows == 0) {
            throw new BusinessException("更新关系失败");
        }

        log.info("更新家庭关系成功: relationId={}", relationId);
        return getRelation(relationId);
    }

    @Override
    public void deleteRelation(String relationId) {
        int rows = familyRelationMapper.deleteByRelationId(relationId);
        if (rows == 0) {
            throw new BusinessException("删除关系失败");
        }
        log.info("删除家庭关系成功: relationId={}", relationId);
    }

    @Override
    public Map<String, Object> getRelationGraph(String userId) {
        List<FamilyMember> members = familyMemberMapper.selectByUserId(userId);
        List<FamilyRelation> relations = familyRelationMapper.selectByUserId(userId);

        Map<String, Object> graph = new HashMap<>();
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> edges = new ArrayList<>();

        Map<String, FamilyMember> memberMap = new HashMap<>();
        for (FamilyMember member : members) {
            memberMap.put(member.getMemberId(), member);
            Map<String, Object> node = new HashMap<>();
            node.put("id", member.getMemberId());
            node.put("name", member.getName());
            node.put("nickname", member.getNickname());
            node.put("status", member.getStatus());
            node.put("relationship", member.getRelationship());
            node.put("photoHash", member.getPhotoHash());
            nodes.add(node);
        }

        for (FamilyRelation relation : relations) {
            Map<String, Object> edge = new HashMap<>();
            edge.put("id", relation.getRelationId());
            edge.put("source", relation.getFromMemberId());
            edge.put("target", relation.getToMemberId());
            edge.put("relationType", relation.getRelationType());
            edge.put("reverseRelationType", relation.getReverseRelationType());
            edge.put("note", relation.getNote());
            edges.add(edge);
        }

        graph.put("nodes", nodes);
        graph.put("edges", edges);
        return graph;
    }

    private void enrichRelationsWithMembers(List<FamilyRelation> relations) {
        for (FamilyRelation relation : relations) {
            if (StrUtil.isNotBlank(relation.getFromMemberId())) {
                FamilyMember fromMember = familyMemberMapper.selectByMemberId(relation.getFromMemberId());
                relation.setFromMember(fromMember);
            }
            if (StrUtil.isNotBlank(relation.getToMemberId())) {
                FamilyMember toMember = familyMemberMapper.selectByMemberId(relation.getToMemberId());
                relation.setToMember(toMember);
            }
        }
    }
}
