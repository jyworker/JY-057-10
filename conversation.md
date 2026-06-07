# 对话记录：家庭成员关系图谱、生命周期事件时间轴、拥抱提醒推荐

## 用户需求

> **FamilyMember 仅记录基本字段。请新增：**
> 1. 成员间关系图谱的数据模型与接口（父子/母女/配偶等双向关系）
> 2. 成员生命周期事件时间轴（出生/结婚/离世等关键节点）
> 3. 基于关系链的拥抱提醒推荐（如「今天是妈妈生日，给妈妈一个拥抱吧」）

---

## 实现方案

### 一、家庭成员关系图谱

#### 数据库设计
新增表 `hm_family_relation`：
- `relation_id`: 关系唯一标识
- `user_id`: 所属用户ID
- `from_member_id`: 起始成员ID
- `to_member_id`: 目标成员ID
- `relation_type`: 关系类型（father/mother/son/daughter/spouse/sibling/grandparent/grandchild/uncle/aunt/nephew/other）
- `reverse_relation_type`: 反向关系类型（自动维护）
- `note`: 备注

#### 核心特性
- 双向关系自动映射（如 father ↔ son, spouse ↔ spouse）
- 防止重复关系建立
- 支持关系图谱导出（nodes + edges 结构，便于前端可视化）

#### API 接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/family/relation/graph` | 获取关系图谱 |
| GET | `/api/family/relation/list` | 获取关系列表 |
| GET | `/api/family/relation/member/{memberId}` | 获取指定成员的所有关系 |
| GET | `/api/family/relation/{relationId}` | 获取关系详情 |
| POST | `/api/family/relation` | 添加关系 |
| PUT | `/api/family/relation/{relationId}` | 更新关系 |
| DELETE | `/api/family/relation/{relationId}` | 删除关系 |

---

### 二、成员生命周期事件时间轴

#### 数据库设计
新增表 `hm_life_event`：
- `event_id`: 事件唯一标识
- `user_id`: 所属用户ID
- `member_id`: 成员ID
- `event_type`: 事件类型（birth/birthday/wedding/anniversary/death/graduation/first_job/other）
- `event_title`: 事件标题
- `event_description`: 事件描述
- `event_date`: 事件日期
- `is_reminder`: 是否需要提醒
- `reminder_days_before`: 提前多少天提醒
- `photos`: 照片Hash数组

#### 核心特性
- 时间轴排序展示
- 支持按年限筛选
- 与拥抱提醒系统联动

#### API 接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/life-event/timeline?years=5` | 获取时间轴 |
| GET | `/api/life-event/list` | 获取事件列表 |
| GET | `/api/life-event/member/{memberId}` | 获取指定成员的所有事件 |
| GET | `/api/life-event/{eventId}` | 获取事件详情 |
| POST | `/api/life-event` | 添加事件 |
| PUT | `/api/life-event/{eventId}` | 更新事件 |
| DELETE | `/api/life-event/{eventId}` | 删除事件 |

---

### 三、基于关系链的拥抱提醒推荐

#### 核心逻辑
1. **事件驱动提醒**：从生命周期事件中提取需要提醒的日期
2. **节日自动识别**：动态计算母亲节（5月第二个周日）、父亲节（6月第三个周日）
3. **关系匹配**：自动匹配对应关系的家庭成员（如母亲节 → 关系为"母亲"的成员）
4. **个性化消息**：根据关系类型和事件类型生成温馨提示
5. **紧急程度分级**：
   - `today`: 当天
   - `urgent`: 3天内
   - `upcoming`: 7天内
   - `normal`: 30天内
6. **兜底提醒**：无特殊事件时，推荐日常拥抱

#### 消息模板示例
| 事件类型 | 消息示例 |
|----------|----------|
| 生日 | 今天是妈妈的生日，给妈妈一个拥抱吧！ |
| 结婚纪念日 | 今天是爸妈的结婚纪念日，别忘了表达爱意哦！ |
| 母亲节 | 今天是母亲节，给妈妈一个深情的拥抱吧！ |
| 父亲节 | 今天是父亲节，给爸爸一个温暖的拥抱吧！ |
| 诞辰纪念 | 今天是爷爷的诞辰纪念日，表达你的思念吧！ |
| 日常 | 今天也别忘了给妈妈一个温暖的拥抱哦！ |

#### API 接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/hug-reminder/today` | 获取今日提醒 |
| GET | `/api/hug-reminder/upcoming?days=30` | 获取未来N天的提醒 |
| GET | `/api/hug-reminder/urgent` | 获取最紧急的提醒 |

---

## 新增文件清单

### 后端 (Java + Spring Boot + MyBatis)

#### 实体类 (Entity)
- [FamilyRelation.java](back/src/main/java/com/hugmom/back/entity/FamilyRelation.java) - 家庭成员关系实体
- [LifeEvent.java](back/src/main/java/com/hugmom/back/entity/LifeEvent.java) - 生命周期事件实体
- [HugReminder.java](back/src/main/java/com/hugmom/back/entity/HugReminder.java) - 拥抱提醒实体

#### Mapper 层
- [FamilyRelationMapper.java](back/src/main/java/com/hugmom/back/mapper/FamilyRelationMapper.java) - 关系Mapper接口
- [FamilyRelationMapper.xml](back/src/main/resources/mapper/FamilyRelationMapper.xml) - 关系SQL映射
- [LifeEventMapper.java](back/src/main/java/com/hugmom/back/mapper/LifeEventMapper.java) - 事件Mapper接口
- [LifeEventMapper.xml](back/src/main/resources/mapper/LifeEventMapper.xml) - 事件SQL映射

#### Service 层
- [FamilyRelationService.java](back/src/main/java/com/hugmom/back/service/FamilyRelationService.java) - 关系服务接口
- [FamilyRelationServiceImpl.java](back/src/main/java/com/hugmom/back/service/impl/FamilyRelationServiceImpl.java) - 关系服务实现
- [LifeEventService.java](back/src/main/java/com/hugmom/back/service/LifeEventService.java) - 事件服务接口
- [LifeEventServiceImpl.java](back/src/main/java/com/hugmom/back/service/impl/LifeEventServiceImpl.java) - 事件服务实现
- [HugReminderService.java](back/src/main/java/com/hugmom/back/service/HugReminderService.java) - 提醒服务接口
- [HugReminderServiceImpl.java](back/src/main/java/com/hugmom/back/service/impl/HugReminderServiceImpl.java) - 提醒服务实现

#### Controller 层
- [FamilyRelationController.java](back/src/main/java/com/hugmom/back/controller/FamilyRelationController.java) - 关系控制器
- [LifeEventController.java](back/src/main/java/com/hugmom/back/controller/LifeEventController.java) - 事件控制器
- [HugReminderController.java](back/src/main/java/com/hugmom/back/controller/HugReminderController.java) - 提醒控制器

#### 数据库
- [schema.sql](back/database/schema.sql) - 新增2张表及测试数据

### 前端 (微信小程序 + TypeScript)

#### 类型定义
- [index.d.ts](front/types/index.d.ts) - 新增 FamilyRelation、RelationGraph、LifeEvent、HugReminder 等类型

#### API 接口
- [api.ts](front/utils/api.ts) - 新增所有后端接口对应的前端调用方法

---

## 验证结果

✅ 后端代码全部编译通过，所有新增的实体类、Mapper、Service、Controller 均已成功编译为 class 文件。

---

## 关系类型反向映射表

| 正向关系 | 反向关系 |
|----------|----------|
| father (父) | son (子) |
| mother (母) | daughter (女) |
| son (子) | father (父) |
| daughter (女) | mother (母) |
| spouse (配偶) | spouse (配偶) |
| sibling (兄弟姊妹) | sibling (兄弟姊妹) |
| grandfather (祖父) | grandson (孙子) |
| grandmother (祖母) | granddaughter (孙女) |
| grandson (孙子) | grandfather (祖父) |
| granddaughter (孙女) | grandmother (祖母) |
| uncle (叔伯) | nephew (侄甥) |
| aunt (姑姨) | niece (侄女) |
| nephew (侄甥) | uncle (叔伯) |
| niece (侄女) | aunt (姑姨) |
| other (其他) | other (其他) |
