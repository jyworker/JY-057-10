package com.hugmom.back.controller;

import com.hugmom.back.common.Result;
import com.hugmom.back.entity.FamilyRelation;
import com.hugmom.back.service.FamilyRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/family/relation")
public class FamilyRelationController {

    @Autowired
    private FamilyRelationService familyRelationService;

    @GetMapping("/graph")
    public Result<Map<String, Object>> getRelationGraph(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        Map<String, Object> graph = familyRelationService.getRelationGraph(userId);
        return Result.success("获取关系图谱成功", graph);
    }

    @GetMapping("/list")
    public Result<List<FamilyRelation>> getRelations(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        List<FamilyRelation> relations = familyRelationService.getRelationsByUserId(userId);
        return Result.success("获取关系列表成功", relations);
    }

    @GetMapping("/member/{memberId}")
    public Result<List<FamilyRelation>> getRelationsByMember(@PathVariable String memberId) {
        List<FamilyRelation> relations = familyRelationService.getRelationsByMemberId(memberId);
        return Result.success("获取成员关系成功", relations);
    }

    @GetMapping("/{relationId}")
    public Result<FamilyRelation> getRelation(@PathVariable String relationId) {
        FamilyRelation relation = familyRelationService.getRelation(relationId);
        return Result.success("获取关系详情成功", relation);
    }

    @PostMapping
    public Result<FamilyRelation> addRelation(
            HttpServletRequest request,
            @RequestBody FamilyRelation relation) {
        String userId = (String) request.getAttribute("userId");
        FamilyRelation newRelation = familyRelationService.addRelation(userId, relation);
        return Result.success("添加关系成功", newRelation);
    }

    @PutMapping("/{relationId}")
    public Result<FamilyRelation> updateRelation(
            @PathVariable String relationId,
            @RequestBody FamilyRelation relation) {
        FamilyRelation updatedRelation = familyRelationService.updateRelation(relationId, relation);
        return Result.success("更新关系成功", updatedRelation);
    }

    @DeleteMapping("/{relationId}")
    public Result<Void> deleteRelation(@PathVariable String relationId) {
        familyRelationService.deleteRelation(relationId);
        return Result.success("删除关系成功", null);
    }
}
