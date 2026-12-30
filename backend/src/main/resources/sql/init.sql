-- =============================================================
-- 基于多端协同的大学生心理健康辅助服务系统 初始化脚本
-- 数据库：mental_health  MySQL 8.x  utf8mb4
-- 说明：按技术设计文档第 5 章创建全部 23 张表并写入初始数据
-- 密码均使用 BCrypt 加密存储
-- =============================================================

CREATE DATABASE IF NOT EXISTS mental_health DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mental_health;

-- -------------------------------------------------------------
-- 1. sys_user 用户表（学生/心理服务人员/管理员统一存储）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    real_name   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名（可选）',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    gender      TINYINT      DEFAULT 0 COMMENT '0未知 1男 2女',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    student_no  VARCHAR(30)  DEFAULT NULL COMMENT '学号（学生）',
    college     VARCHAR(100) DEFAULT NULL COMMENT '学院（学生）',
    grade       VARCHAR(20)  DEFAULT NULL COMMENT '年级（学生）',
    status      TINYINT      DEFAULT 1 COMMENT '0禁用 1正常',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- -------------------------------------------------------------
-- 2. sys_role 角色表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_name   VARCHAR(50) NOT NULL COMMENT '角色名',
    role_code   VARCHAR(30) NOT NULL COMMENT '角色编码（STUDENT/COUNSELOR/ADMIN）',
    description VARCHAR(255) DEFAULT NULL COMMENT '描述',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- -------------------------------------------------------------
-- 3. sys_user_role 用户角色关联表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- -------------------------------------------------------------
-- 4. sys_permission 权限表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    perm_name  VARCHAR(50)  NOT NULL COMMENT '权限名',
    perm_code  VARCHAR(100) NOT NULL COMMENT '权限编码（如 student:mood:add）',
    perm_type  TINYINT      DEFAULT 1 COMMENT '1菜单 2按钮/接口',
    parent_id  BIGINT       DEFAULT 0 COMMENT '父权限ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_perm_code (perm_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- -------------------------------------------------------------
-- 5. sys_role_permission 角色权限关联表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    id            BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_id       BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_perm (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- -------------------------------------------------------------
-- 6. mood_checkin 心情打卡表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS mood_checkin;
CREATE TABLE mood_checkin (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id       BIGINT        NOT NULL COMMENT '学生ID',
    mood          TINYINT       DEFAULT NULL COMMENT '心情（1很差 2较差 3一般 4较好 5很好，数值越大情绪越好）',
    emotion_tags  VARCHAR(100)  DEFAULT NULL COMMENT '情绪标签（逗号分隔）',
    stress_level  TINYINT       DEFAULT NULL COMMENT '压力程度（1-5）',
    sleep_hours   DECIMAL(3,1)  DEFAULT NULL COMMENT '睡眠时长（小时）',
    study_status  TINYINT       DEFAULT NULL COMMENT '学习状态（1-5，数值越大越好）',
    description   VARCHAR(500)  DEFAULT NULL COMMENT '文字描述',
    checkin_date  DATE          NOT NULL COMMENT '打卡日期',
    create_time   DATETIME      DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_date (user_id, checkin_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心情打卡表';

-- -------------------------------------------------------------
-- 7. scale 心理测评量表表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS scale;
CREATE TABLE scale (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '量表ID',
    name            VARCHAR(100) NOT NULL COMMENT '量表名称',
    type            TINYINT      DEFAULT 1 COMMENT '1趣味测评 2专业测评',
    description     TEXT         COMMENT '量表说明',
    question_count  INT          DEFAULT 0 COMMENT '题目数量',
    level           TINYINT      DEFAULT 1 COMMENT '适用层级（1入门 2进阶）',
    status          TINYINT      DEFAULT 1 COMMENT '0下架 1上架',
    create_time     DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心理测评量表表';

-- -------------------------------------------------------------
-- 8. scale_question 测评题目表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS scale_question;
CREATE TABLE scale_question (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '题目ID',
    scale_id    BIGINT       NOT NULL COMMENT '所属量表ID',
    question_no INT          DEFAULT NULL COMMENT '题号',
    content     VARCHAR(500) NOT NULL COMMENT '题目内容',
    options     TEXT         COMMENT '选项JSON',
    sort        INT          DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id),
    KEY idx_scale (scale_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测评题目表';

-- -------------------------------------------------------------
-- 9. assessment_record 测评记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS assessment_record;
CREATE TABLE assessment_record (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    user_id     BIGINT   NOT NULL COMMENT '学生ID',
    scale_id    BIGINT   NOT NULL COMMENT '量表ID',
    total_score INT      DEFAULT 0 COMMENT '总分',
    risk_level  TINYINT  DEFAULT 1 COMMENT '风险分层（1正常 2需要关注 3建议专业支持 4建议联系专业机构）',
    result_text TEXT     COMMENT '结果文字说明',
    create_time DATETIME DEFAULT NULL COMMENT '测评时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id),
    KEY idx_scale (scale_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测评记录表';

-- -------------------------------------------------------------
-- 10. assessment_answer 测评答案表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS assessment_answer;
CREATE TABLE assessment_answer (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    record_id   BIGINT      NOT NULL COMMENT '测评记录ID',
    question_id BIGINT      NOT NULL COMMENT '题目ID',
    answer      VARCHAR(10) DEFAULT NULL COMMENT '所选选项（A/B/C/D）',
    score       INT         DEFAULT 0 COMMENT '该题得分',
    PRIMARY KEY (id),
    KEY idx_record (record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测评答案表';

-- -------------------------------------------------------------
-- 11. knowledge_category 心理知识分类表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS knowledge_category;
CREATE TABLE knowledge_category (
    id   BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名',
    sort INT         DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心理知识分类表';

-- -------------------------------------------------------------
-- 12. knowledge 心理知识表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS knowledge;
CREATE TABLE knowledge (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '知识ID',
    category_id BIGINT       DEFAULT NULL COMMENT '分类ID',
    title       VARCHAR(200) NOT NULL COMMENT '标题',
    content     LONGTEXT     COMMENT '正文',
    cover       VARCHAR(255) DEFAULT NULL COMMENT '封面图',
    author      VARCHAR(50)  DEFAULT NULL COMMENT '作者/来源',
    tags        VARCHAR(200) DEFAULT NULL COMMENT '标签（用于推荐匹配）',
    view_count  INT          DEFAULT 0 COMMENT '浏览量',
    status      TINYINT      DEFAULT 0 COMMENT '0待审核 1已发布 2下架',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='心理知识表';

-- -------------------------------------------------------------
-- 13. self_help_tool 自助工具表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS self_help_tool;
CREATE TABLE self_help_tool (
    id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '工具ID',
    name      VARCHAR(100) NOT NULL COMMENT '工具名',
    type      TINYINT      DEFAULT 1 COMMENT '1放松训练 2呼吸训练 3白噪音 4减压文章',
    content   TEXT         COMMENT '文字内容/引导语',
    audio_url VARCHAR(255) DEFAULT NULL COMMENT '音频URL',
    duration  INT          DEFAULT 0 COMMENT '时长（秒）',
    tags      VARCHAR(200) DEFAULT NULL COMMENT '标签（用于推荐匹配）',
    status    TINYINT      DEFAULT 1 COMMENT '0下架 1上架',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自助工具表';

-- -------------------------------------------------------------
-- 14. recommendation 推荐记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS recommendation;
CREATE TABLE recommendation (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id       BIGINT       NOT NULL COMMENT '学生ID',
    resource_type TINYINT      NOT NULL COMMENT '1知识 2自助工具 3咨询服务',
    resource_id   BIGINT       NOT NULL COMMENT '资源ID',
    reason        VARCHAR(255) DEFAULT NULL COMMENT '推荐理由',
    create_time   DATETIME     DEFAULT NULL COMMENT '推荐时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐记录表';

-- -------------------------------------------------------------
-- 15. help_request 求助记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS help_request;
CREATE TABLE help_request (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL COMMENT '学生ID',
    type        TINYINT      DEFAULT 1 COMMENT '类型 1紧急求助 2意见反馈',
    content     VARCHAR(500) NOT NULL COMMENT '求助/反馈内容',
    contact     VARCHAR(100) DEFAULT NULL COMMENT '联系方式',
    status      TINYINT      DEFAULT 0 COMMENT '0待处理 1处理中 2已处理',
    handler_id  BIGINT       DEFAULT NULL COMMENT '处理人（心理服务人员ID）',
    create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求助记录表';

-- -------------------------------------------------------------
-- 16. appointment 咨询预约表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS appointment;
CREATE TABLE appointment (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '预约ID',
    user_id          BIGINT       NOT NULL COMMENT '学生ID',
    counselor_id     BIGINT       NOT NULL COMMENT '心理服务人员ID',
    appointment_time DATETIME     NOT NULL COMMENT '预约时间',
    reason           VARCHAR(500) DEFAULT NULL COMMENT '预约原因',
    status           TINYINT      DEFAULT 0 COMMENT '0待确认 1已确认 2已完成 3已取消',
    cancel_reason    VARCHAR(255) DEFAULT NULL COMMENT '取消原因',
    create_time      DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id),
    KEY idx_counselor (counselor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='咨询预约表';

-- -------------------------------------------------------------
-- 17. consultation_record 咨询记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS consultation_record;
CREATE TABLE consultation_record (
    id              BIGINT   NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    appointment_id  BIGINT   NOT NULL COMMENT '关联预约ID',
    user_id         BIGINT   NOT NULL COMMENT '学生ID',
    counselor_id    BIGINT   NOT NULL COMMENT '心理服务人员ID',
    service_process TEXT     COMMENT '服务过程记录',
    summary         TEXT     COMMENT '咨询小结',
    create_time     DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id),
    KEY idx_counselor (counselor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='咨询记录表';

-- -------------------------------------------------------------
-- 18. follow_up 回访表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS follow_up;
CREATE TABLE follow_up (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    consultation_id BIGINT       NOT NULL COMMENT '关联咨询记录ID',
    user_id         BIGINT       NOT NULL COMMENT '学生ID',
    counselor_id    BIGINT       NOT NULL COMMENT '心理服务人员ID',
    follow_up_time  DATETIME     DEFAULT NULL COMMENT '回访时间',
    content         VARCHAR(500) DEFAULT NULL COMMENT '回访内容',
    status          TINYINT      DEFAULT 0 COMMENT '0待回访 1已回访',
    PRIMARY KEY (id),
    KEY idx_counselor (counselor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回访表';

-- -------------------------------------------------------------
-- 19. data_authorization 数据授权表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS data_authorization;
CREATE TABLE data_authorization (
    id             BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id        BIGINT   NOT NULL COMMENT '学生ID',
    counselor_id   BIGINT   NOT NULL COMMENT '心理服务人员ID',
    data_type      TINYINT  NOT NULL COMMENT '1测评数据 2打卡数据 3心理健康档案',
    authorized     TINYINT  DEFAULT 0 COMMENT '0未授权 1已授权',
    authorize_time DATETIME DEFAULT NULL COMMENT '授权时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_counselor_type (user_id, counselor_id, data_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据授权表';

-- -------------------------------------------------------------
-- 20. content_review 内容审核表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS content_review;
CREATE TABLE content_review (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    content_type   TINYINT      NOT NULL COMMENT '1知识 2自助工具 3量表',
    content_id     BIGINT       NOT NULL COMMENT '内容ID',
    status         TINYINT      DEFAULT 0 COMMENT '0待审核 1通过 2驳回',
    reviewer_id    BIGINT       DEFAULT NULL COMMENT '审核人（管理员）',
    review_comment VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
    review_time    DATETIME     DEFAULT NULL COMMENT '审核时间',
    PRIMARY KEY (id),
    KEY idx_content (content_type, content_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容审核表';

-- -------------------------------------------------------------
-- 21. system_log 系统日志表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS system_log;
CREATE TABLE system_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       DEFAULT NULL COMMENT '操作人ID',
    action      VARCHAR(100) NOT NULL COMMENT '操作动作',
    detail      VARCHAR(500) DEFAULT NULL COMMENT '操作详情',
    ip          VARCHAR(50)  DEFAULT NULL COMMENT 'IP地址',
    create_time DATETIME     DEFAULT NULL COMMENT '操作时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统日志表';

-- -------------------------------------------------------------
-- 22. sys_config 系统配置表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_config;
CREATE TABLE sys_config (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    config_key    VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value  TEXT         COMMENT '配置值',
    description   VARCHAR(255) DEFAULT NULL COMMENT '说明',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- -------------------------------------------------------------
-- 23. consultation_message 咨询留言表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS consultation_message;
CREATE TABLE consultation_message (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    consultation_id BIGINT       NOT NULL COMMENT '关联咨询记录ID',
    user_id         BIGINT       DEFAULT NULL COMMENT '留言人ID（学生）',
    counselor_id    BIGINT       DEFAULT NULL COMMENT '回复人ID（心理服务人员）',
    content         VARCHAR(500) NOT NULL COMMENT '留言/回复内容',
    msg_type        TINYINT      DEFAULT 1 COMMENT '1学生留言 2心理服务人员回复',
    is_read         TINYINT      DEFAULT 0 COMMENT '0未读 1已读（接收方视角）',
    create_time     DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_consultation (consultation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='咨询留言表';

-- -------------------------------------------------------------
-- 24. ai_chat_session AI对话会话表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS ai_chat_session;
CREATE TABLE ai_chat_session (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT      NOT NULL COMMENT '学生ID',
    title       VARCHAR(100) DEFAULT NULL COMMENT '会话标题（取首条消息前20字）',
    created_at  DATETIME    DEFAULT NULL COMMENT '创建时间',
    updated_at  DATETIME    DEFAULT NULL COMMENT '最后更新时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话会话表';

-- -------------------------------------------------------------
-- 25. ai_chat_message AI对话消息表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS ai_chat_message;
CREATE TABLE ai_chat_message (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    session_id  BIGINT       NOT NULL COMMENT '所属会话ID',
    user_id     BIGINT       NOT NULL COMMENT '学生ID',
    role        VARCHAR(20)  NOT NULL COMMENT '角色 user/assistant',
    content     TEXT         COMMENT '消息内容',
    created_at  DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_session (session_id),
    KEY idx_user_date (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话消息表';

-- -------------------------------------------------------------
-- 26. ai_plan AI成长计划表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS ai_plan;
CREATE TABLE ai_plan (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL COMMENT '学生ID',
    risk_level  TINYINT      DEFAULT NULL COMMENT '生成时参考的风险等级1-4',
    goal        VARCHAR(500) DEFAULT NULL COMMENT '计划目标',
    cycle_days  INT          DEFAULT 14 COMMENT '计划周期（天）',
    status      TINYINT      DEFAULT 0 COMMENT '0进行中 1已完成 2已废弃',
    created_at  DATETIME     DEFAULT NULL COMMENT '创建时间',
    updated_at  DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI成长计划表';

-- -------------------------------------------------------------
-- 27. ai_plan_item 成长计划条目表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS ai_plan_item;
CREATE TABLE ai_plan_item (
    id                      BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    plan_id                 BIGINT       NOT NULL COMMENT '所属计划ID',
    day_num                 INT          NOT NULL COMMENT '第几天',
    phase                   VARCHAR(50)  DEFAULT NULL COMMENT '阶段（觉察/行动/巩固等）',
    action                  VARCHAR(500) DEFAULT NULL COMMENT '具体行动内容',
    recommend_knowledge_id  BIGINT       DEFAULT NULL COMMENT '推荐的科普文章ID',
    recommend_tool_id       BIGINT       DEFAULT NULL COMMENT '推荐的自助工具ID',
    is_completed            TINYINT      DEFAULT 0 COMMENT '0未完成 1已完成',
    completed_at            DATETIME     DEFAULT NULL COMMENT '完成时间',
    PRIMARY KEY (id),
    KEY idx_plan (plan_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成长计划条目表';

-- -------------------------------------------------------------
-- 28. tool_use_record 自助工具使用记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS tool_use_record;
CREATE TABLE tool_use_record (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL COMMENT '学生ID',
    tool_id     BIGINT       DEFAULT NULL COMMENT '自助工具ID',
    tool_name   VARCHAR(100) DEFAULT NULL COMMENT '工具名称（冗余便于统计）',
    duration    INT          DEFAULT 0 COMMENT '使用时长（秒）',
    create_time DATETIME     DEFAULT NULL COMMENT '使用时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自助工具使用记录表';

-- -------------------------------------------------------------
-- 29. knowledge_favorite 科普文章收藏表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS knowledge_favorite;
CREATE TABLE knowledge_favorite (
    id           BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id      BIGINT   NOT NULL COMMENT '学生ID',
    knowledge_id BIGINT   NOT NULL COMMENT '科普文章ID',
    create_time  DATETIME DEFAULT NULL COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_knowledge (user_id, knowledge_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科普文章收藏表';

-- -------------------------------------------------------------
-- 30. focus_student 重点关注学生表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS focus_student;
CREATE TABLE focus_student (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_id   BIGINT       NOT NULL COMMENT '被关注的学生ID',
    counselor_id BIGINT       NOT NULL COMMENT '标记的咨询师ID',
    reason       VARCHAR(255) DEFAULT NULL COMMENT '标记原因',
    source       TINYINT      DEFAULT 1 COMMENT '来源 1人工标记 2风险分级自动',
    status       TINYINT      DEFAULT 1 COMMENT '1关注中 2已移出',
    create_time  DATETIME     DEFAULT NULL COMMENT '标记时间',
    update_time  DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_counselor (student_id, counselor_id),
    KEY idx_counselor (counselor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='重点关注学生表';

-- -------------------------------------------------------------
-- 31. knowledge_view 浏览行为记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS knowledge_view;
CREATE TABLE knowledge_view (
    id           BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id      BIGINT   NOT NULL COMMENT '学生ID',
    knowledge_id BIGINT   NOT NULL COMMENT '浏览的科普文章ID',
    view_time    DATETIME DEFAULT NULL COMMENT '浏览时间',
    PRIMARY KEY (id),
    KEY idx_user_time (user_id, view_time),
    KEY idx_user_knowledge (user_id, knowledge_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科普文章浏览行为记录表';

-- =============================================================
-- 初始数据
-- =============================================================

-- 角色
INSERT INTO sys_role (id, role_name, role_code, description) VALUES
(1, '学生', 'STUDENT', '学生角色'),
(2, '心理服务人员', 'COUNSELOR', '心理服务人员角色'),
(3, '管理员', 'ADMIN', '管理员角色');

-- 权限（菜单 + 按钮/接口）
INSERT INTO sys_permission (id, perm_name, perm_code, perm_type, parent_id) VALUES
(1,  '心情打卡',     'student:mood:view',      1, 0),
(2,  '心情打卡提交', 'student:mood:add',       2, 1),
(3,  '心理测评',     'student:scale:view',     1, 0),
(4,  '测评提交',     'student:scale:add',      2, 3),
(5,  '心理知识',     'student:knowledge:view', 1, 0),
(6,  '自助工具',     'student:tool:view',      1, 0),
(7,  '个性化推荐',   'student:recommend:view', 1, 0),
(8,  '咨询预约',     'student:appointment:add',1, 0),
(9,  '我的咨询',     'student:consultation:view', 1, 0),
(10, '求助',         'student:help:add',       1, 0),
(11, '数据授权',     'student:authorization:view', 1, 0),
(12, '心理健康档案', 'student:archive:view',   1, 0),
(13, '预约管理',     'counselor:appointment:view', 1, 0),
(14, '预约确认',     'counselor:appointment:confirm', 2, 13),
(15, '咨询服务',     'counselor:consultation:add', 1, 0),
(16, '学生数据查看', 'counselor:student:view', 1, 0),
(17, '回访管理',     'counselor:followup:view', 1, 0),
(18, '求助处理',     'counselor:help:handle', 1, 0),
(19, '服务统计',     'counselor:stats:view',  1, 0),
(20, '用户管理',     'admin:user:view',        1, 0),
(21, '用户增删改',   'admin:user:edit',        2, 20),
(22, '量表管理',     'admin:scale:view',       1, 0),
(23, '量表增删改',   'admin:scale:edit',       2, 22),
(24, '知识管理',     'admin:knowledge:view',   1, 0),
(25, '内容审核',     'admin:review:view',      1, 0),
(26, '数据统计',     'admin:stats:view',       1, 0),
(27, '系统配置',     'admin:config:view',      1, 0),
(28, '权限管理',     'admin:role:view',        1, 0),
(29, '系统日志',     'admin:log:view',         1, 0);

-- 角色权限：管理员拥有全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 3, id FROM sys_permission;

-- 角色权限：心理服务人员
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(2, 13), (2, 14), (2, 15), (2, 16), (2, 17), (2, 18), (2, 19);

-- 角色权限：学生
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12);

-- 种子账号（密码均为 BCrypt 加密）
-- 管理员：admin / admin123
-- 心理服务人员：counselor / 123456
-- 学生：student / 123456
INSERT INTO sys_user (id, username, password, nickname, real_name, gender, phone, email, student_no, college, grade, status, create_time, update_time) VALUES
(1, 'admin',     '$2b$12$3dMZAVUEQ2VHBG2z8WpB2O0lt7Chup5EovpJAyhw4AVXQue/NmXLW',    '系统管理员', '系统管理员', 0, '13800000001', 'admin@mentalhealth.com', NULL, NULL, NULL, 1, NOW(), NOW()),
(2, 'counselor', '$2b$12$61KebtOsiCOHliMrmiz5eejm4VUgl0ghoRno4okACr3V/k9zJqa6q',    '心理服务人员', '心理咨询师', 0, '13800000002', 'counselor@mentalhealth.com', NULL, NULL, NULL, 1, NOW(), NOW()),
(3, 'student',   '$2b$12$61KebtOsiCOHliMrmiz5eejm4VUgl0ghoRno4okACr3V/k9zJqa6q', '张三', '张三', 0, '13800000003', 'student@mentalhealth.com', '202200001', '计算机学院', '2022级', 1, NOW(), NOW());

INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 3), (2, 2), (3, 1);

-- 系统配置（服务配置项，默认值）
INSERT INTO sys_config (config_key, config_value, description) VALUES
('service.open',       'true',                          '咨询服务是否开放'),
('service.time_slots', '["09:00-12:00","14:00-17:00"]', '可预约时间段（JSON数组）'),
('service.duration',   '50',                            '单次咨询时长（分钟）'),
('service.daily_limit','20',                            '每日可预约上限'),
('service.remind_days','3',                             '回访提醒天数'),
('recommend.w1',       '0.3',                           '推荐权重：测评风险信号E（最近一次测评风险层级归一化）'),
('recommend.w2',       '0.3',                           '推荐权重：情绪状态信号S（近7天心情均值反向归一化）'),
('recommend.w3',       '0.2',                           '推荐权重：自助参与信号T（打卡频率与平均压力）'),
('recommend.w4',       '0.2',                           '推荐权重：偏好匹配信号P（情绪标签与文章标签命中）'),
-- AI 对话配置（api-key 留空，由管理员在后台填写；其余为默认值）
('ai.enabled',        'true',                           'AI对话启用开关'),
('ai.base-url',       'https://tokenhub.tencentmaas.com/v1', 'AI对话API地址(OpenAI兼容，腾讯云TokenHub)'),
('ai.model',          'deepseek/deepseek-flash',        'AI对话模型(腾讯云TokenHub，非推理中文快模型，避免英文推理链与长时间等待)'),
('ai.daily-limit',    '1000000',                        'AI每日对话上限'),
('ai.max-token',      '4096',                           'AI单次回复最大token(推理模型需留足额度生成正文)'),
('ai.timeout',        '30',                             'AI请求超时秒数');

-- 心理知识分类
INSERT INTO knowledge_category (id, name, sort) VALUES
(1, '情绪管理', 1),
(2, '压力应对', 2),
(3, '人际关系', 3),
(4, '睡眠健康', 4);

-- 心理知识（示例，status=1 已发布）
INSERT INTO knowledge (id, category_id, title, content, author, tags, view_count, status, create_time) VALUES
(1, 1, '认识情绪：情绪没有好坏之分', '情绪是我们对内外刺激的自然反应，没有绝对的好坏。学会识别、接纳并表达情绪，是情绪管理的第一步。\n\n## 情绪的三个层次\n\n- **初级情绪**：由具体事件直接触发，反应快、时间短。例：被同学误解时的一阵烦躁。\n- **次级情绪**：由初级情绪衍生，往往指向未被满足的需要。例：因为"被忽视"而感到的失落。\n- **深层需要**：藏在次级情绪之下，是真正需要照顾的部分。例："我需要被重视、被看见"。\n\n多数时候，我们被"次级情绪"牵着走，反复消耗自己。找到深层需要，情绪才真正被安放。\n\n## 日常调节的四个动作\n\n- **命名**：给情绪贴一个准确的标签，如"我现在是失落，不是生气"。命名本身就能降低杏仁核的激活。\n- **归位**：确认情绪出现在哪个身体部位（胸口发紧、手心出汗），把注意力放在感受上而不是事件上。\n- **表达**：用"我感觉……因为……我希望……"的句式说出口，避免指责性的"你总是……"。\n- **记录**：连续两周记录情绪触发点与应对方式，你会看到自己的固定模式。\n\n## 行动建议\n\n今天可以做一个微小的练习：在情绪升起时，先深呼吸三次，再用"我感到……"开头写下当时的感受。哪怕只有一句话，也比压下去更好。', '心理健康中心', '情绪,调节,认知', 128, 1, NOW()),
(2, 1, '情绪来临时，先别急着压下去', '很多人把情绪当成需要消除的敌人，越是"不能有情绪"，情绪越反弹。真正有效的做法是先接住它，再决定要不要处理。\n\n## 为什么"压下去"不管用\n\n- **压抑需要消耗心力**：表面平静，内部的生理唤醒（心跳快、肌肉紧）依然在消耗心理资源。\n- **压抑会延迟爆发**：被压住的情绪往往在更不合适的时机、以更大的强度出现。\n- **压抑削弱自我认知**：长期不承认的情绪，会让你越来越难分清"我真的生气"和"我只是累了"。\n\n## 接住情绪的三步法\n\n- **停一下**：察觉"我正在起情绪"，把这句话在心里默念一遍。这一步叫正念觉察。\n- **允许它**：给情绪一个许可——"我现在很生气，这是正常的"。抵抗越少，消散越快。\n- **选择方向**：情绪本身不含行动指令，决定"我要做什么"的是你，不是情绪。\n\n## 什么时候该求助\n\n如果某种情绪持续两周以上无法缓解，明显影响到睡眠、饮食、学业或人际关系，或者出现伤害自己的念头，请及时联系学校心理咨询中心或专业医疗机构。求助不是失败，是有效的自我照护。\n\n## 行动建议\n\n今天情绪波动时，试着把"我不该这样"换成"我现在就是这样"。改变从允许开始。', '心理健康中心', '情绪,接纳,自助', 96, 1, NOW()),
(3, 2, '压力应对的四个实用技巧', '面对学业与生活压力，可以尝试以下四个实用技巧。它们不需要额外工具，也不需要一次全做到。\n\n## 一、合理规划时间\n\n- **先分清紧急与重要**：用四象限法把任务归类，优先处理"重要且紧急"的事。\n- **给任务留缓冲**：预计时间打八折，剩下的余量用来应对意外。\n- **拆解大目标**：把"写完论文"拆成"查文献 / 列提纲 / 写初稿 / 改格式"，每一步都控制在 90 分钟内。\n\n## 二、坚持适度运动\n\n- 每周 **三次以上、每次 20 分钟以上** 的中等强度运动即可产生减压效果。\n- 运动不必是健身房：快走、骑行、跳绳、爬楼梯同样有效。\n- 规律比强度更重要，长期中断的影响大于单次强度不足。\n\n## 三、练习正念呼吸\n\n- 每天固定一个时段，练习 **3 分钟** 即可，不需要长时间冥想。\n- 方法：坐直，闭眼，注意力放在鼻尖的气息上；走神时温和地把注意力带回来。\n- 关键不是"不走神"，而是发现走神后把注意力带回来的那个动作本身。\n\n## 四、主动寻求支持\n\n- 压力超出自我调节范围时，向可信任的人说出来，本身就是一种有效的减压。\n- 可以是同学、辅导员、心理咨询师，也可以是家人。\n- 求助时尽量具体地说出"我现在遇到了什么、我需要什么"，比"我很难受"更容易得到有效回应。\n\n## 行动建议\n\n这四项不必同时开始。建议先选**时间规划**这一项，连续执行一周，再加入第二项。一次改变一个习惯，成功率更高。', '心理健康中心', '压力,应对,时间管理', 154, 1, NOW()),
(4, 2, '考试焦虑：从紧张到可用的状态', '适度紧张能提升专注力，但过度焦虑会占用工作记忆，让明明会做的题做不出来。以下方法帮你在考试前把状态调回来。\n\n## 认识焦虑的信号\n\n- **身体层面**：心跳加快、手心出汗、呼吸变浅、坐立不安。\n- **思维层面**：反复出现"考不好怎么办""别人都复习完了"等灾难化想象。\n- **行为层面**：拖延、回避、频繁看手机、失眠。\n\n认出信号，就能把它当作"状态提示"而不是"能力判决"。\n\n## 考前一周的调整\n\n- **拆解复习目标**：把"复习整本书"拆成每日 2-3 个具体章节，每完成一项就划掉。\n- **做整卷模拟**：每周至少一次限时整卷，让身体提前熟悉考场的紧张强度。\n- **保证睡眠底线**：即使某天没复习好，也要保证入睡时间稳定。睡眠对记忆巩固的作用大于多复习两小时。\n\n## 考场中的应急方法\n\n- **4-7-8 呼吸**：吸气 4 秒、屏息 7 秒、呼气 8 秒，重复 4 轮。约 76 秒，能快速降低生理唤醒。\n- **五感着陆**：说出你看到的 5 样东西、听到的 4 种声音、触摸到的 3 种触感。这能把注意力从灾难化想象拉回当下。\n- **转换焦点**：把"我一定不能考砸"换成"我只需要专注这一道题"，把压力降到可控范围。\n\n## 关于"考不好"的恐惧\n\n一次考试的结果不能定义你的能力，更不能定义你的价值。允许自己紧张，然后继续做题——这本身就是一种可迁移的能力。\n\n## 行动建议\n\n在下次考试前，完整练习一次 4-7-8 呼吸。把它变成肌肉记忆，考场上才调用得出来。', '心理健康中心', '压力,考试,焦虑', 173, 1, NOW()),
(5, 3, '边界感：让关系舒服的隐形规则', '很多人际困扰，根源不是"对方不喜欢我"，而是没有边界——要么过度付出，要么无法拒绝。边界感是关系可持续的基础。\n\n## 什么是健康的边界\n\n- **我负责我的感受与选择**：别人的情绪是别人的课题，不必替他消化。\n- **你负责你的部分**：答应的事做到，没做到就提前说明。\n- **彼此都有拒绝的权利**：拒绝一件事，不等于否定一个人。\n\n## 三个常见困境\n\n- **过度付出型**：用付出来换取关系的稳定，结果是积累委屈与怨恨。\n- **讨好型**：习惯先满足对方，事后才表达自己的需求，长期下来会自我消耗。\n- **回避型**：一旦感到压力就回避沟通，关系问题被反复放大。\n\n## 建立边界的具体说法\n\n- "这件事我暂时做不了，但下周三可以。"\n- "我理解你的感受，不过我需要一点时间想想。"\n- "我愿意帮你，但我这周自己的任务也很满。"\n\n关键在于**明确、简短、不需要过多解释**。解释越多，越容易变成请求。\n\n## 边界不是冷漠\n\n有边界的关系反而更长久，因为对方不必猜测你的底线，也不必担心被无边界地消耗。\n\n## 行动建议\n\n从一个小练习开始：这周至少有一次，说出一次你真实但平时会咽回去的偏好。哪怕只是"我想自己待一会儿"。', '心理健康中心', '人际,边界,沟通', 88, 1, NOW()),
(6, 3, '如何提出一个有效的请求', '同样一件事，说法不同，对方回应的可能性差别很大。有效的请求能让需求被真正听见。\n\n## 为什么"你能不能……"效果不好\n\n- **问题式表达**：容易被听成"你要不要"，而不是"我希望"。\n- **模糊化**："你能不能有点担当"这类表述让对方猜。\n- **情绪先行**：先抱怨一通，对方会先处理你的情绪，而不是你的需求。\n\n## 一个可复用的结构\n\n用 **"当……的时候，我希望……，你愿意……吗？"** 三段式：\n\n- 当我们一起做小组作业时，\n- 我希望每周能提前确定分工，\n- 你愿意在前一天把进度发给我吗？\n\n它把情境、具体期待和请求都讲清楚了，对方不需要猜。\n\n## 提升回应率的四个细节\n\n- **具体到行为**："多陪陪我"不如"这周约一次 40 分钟的散步"。\n- **给出选项**："你周三还是周五有空？"比"你有空吗"更容易得到回答。\n- **允许拒绝**："如果不方便也没关系"，让对方不用有负担地答应。\n- **选对时机**：不在对方忙碌或情绪激动时提重要请求。\n\n## 关系是双向的\n\n学会提请求，也学会倾听对方的请求。健康的关系里，两个人都能开口。\n\n## 行动建议\n\n用上面的三段式，为一件你一直想说但没说的事写出一句完整的话。写下来，就已经完成了一半。', '心理健康中心', '人际,沟通,表达', 74, 1, NOW()),
(7, 4, '睡眠质量比睡眠时长更重要', '躺了八小时却依然疲惫，往往是睡眠结构出了问题。对大学生来说，改善睡眠的关键不在于"躺够多久"，而在于睡眠的规律性与连续性。\n\n## 睡眠质量的三个判断\n\n- **入睡时间**：躺下后 30 分钟内入睡，说明节律基本正常。\n- **夜间觉醒**：频繁醒来、醒后难以再入睡，提示睡眠被过度中断。\n- **晨起状态**：起床后感觉恢复了精力，而不是像没充上电。\n\n## 五个可执行的改善动作\n\n- **固定起床时间**：比固定入睡时间更有效。周末也别赖床超过 1 小时，生物钟靠"起床点"校准。\n- **早晨见光**：起床后 30 分钟内接触自然光 15 分钟以上，能有效前移昼夜节律。\n- **睡前 1 小时离开屏幕**：蓝光抑制褪黑素分泌，同时刷手机会持续唤醒大脑。\n- **只在床上做睡觉的事**：不在床上学习、工作或刷手机，让大脑重新建立"床 = 睡觉"的联结。\n- **咖啡因半衰期约 5 小时**：下午 2 点后避免咖啡与浓茶，否则影响深睡比例。\n\n## 常见误区\n\n- **误区一：躺很久就能补回睡眠**。补觉会造成睡眠相位紊乱，第二晚更难入睡。\n- **误区二：失眠时一直躺着**。超过 20 分钟仍清醒，就起身做件安静的事，有困意再回床。\n- **误区三：周末睡懒觉**。这会造成"社交时差"，周一像熬了个通宵。\n\n## 行动建议\n\n本周只做一件事：**固定起床时间**。连续执行七天，其他问题会跟着改善。', '心理健康中心', '睡眠,作息,习惯', 142, 1, NOW()),
(8, 4, '睡前仪式：让大脑知道"该睡了"', '大脑不会自己进入睡眠，它需要一套明确的"入睡信号"。睡前仪式的意义，就是把一连串固定动作与睡眠绑定起来。\n\n## 为什么仪式有效\n\n- **条件反射**：重复的动作组合会逐步触发身体的放松反应。\n- **降低不确定性**：睡前不再纠结"今晚能不能睡着"，减少对睡眠本身的焦虑。\n- **切断唤醒源**：仪式中的每一步都是低刺激的，大脑不会被重新激活。\n\n## 一套 30 分钟的睡前流程\n\n- **第 25 分钟 · 收尾**：结束学习与工作，写下明天的三件要事，把未完成的担忧"卸载"到纸上。\n- **第 20 分钟 · 洗漱与整理**：固定顺序完成，让身体进入日常惯性。\n- **第 10 分钟 · 放松练习**：4-7-8 呼吸，或渐进式肌肉放松。\n- **第 5 分钟 · 环境准备**：调暗灯光，拉好窗帘，把手机放在够不着的地方。\n- **第 0 分钟 · 上床**：只做睡觉的事，不再看时间。\n\n## 躺着 20 分钟还没睡着怎么办\n\n- **起身做安静的事**：阅读纸质书、听舒缓音频都可以，灯光保持昏暗。\n- **不要看时间**：反复看时钟会强化"睡不着"的焦虑。\n- **有困意再回床**：床只用来睡觉，不用来焦虑。\n\n## 适合长期熬夜的学生吗\n\n如果作息长期颠倒，不要强行立刻调整。建议**每 2-3 天提前 15 分钟**起床，让节律缓慢前移，强行调整往往会反弹。\n\n## 行动建议\n\n今晚开始，为自己设计一个不超过三步的睡前仪式，并坚持一周。简单到能坚持，才有效。', '心理健康中心', '睡眠,放松,习惯', 67, 1, NOW());

-- 自助工具（示例）
INSERT INTO self_help_tool (name, type, content, duration, tags, status) VALUES
('渐进式肌肉放松训练', 1, '通过依次收紧与放松身体各部位肌肉，达到全身放松的效果。请按引导语练习。', 600, '放松,减压', 1),
('4-7-8 呼吸法', 2, '吸气4秒，屏息7秒，呼气8秒，重复4轮，可有效平复紧张情绪。', 120, '呼吸,放松', 1),
('白噪音：雨声', 3, '自然雨声白噪音，适合学习与睡眠场景。', 1800, '白噪音,睡眠', 1);

-- 量表与题目（趣味测评：压力趣味测试，3 题示例；专业测评：心理压力自评量表 2 题示例）
INSERT INTO scale (id, name, type, description, question_count, level, status, create_time) VALUES
(1, '压力趣味小测试', 1, '通过轻松的小问题快速了解你的压力状态，结果仅供参考。', 3, 1, 1, NOW()),
(2, '心理压力自评量表', 2, '专业压力自评量表，用于辅助筛查压力水平，结果需结合专业评估。', 2, 2, 1, NOW());

INSERT INTO scale_question (scale_id, question_no, content, options, sort) VALUES
(1, 1, '最近一周，你是否经常感到烦躁？', '[{"label":"A","text":"从不","score":1},{"label":"B","text":"偶尔","score":2},{"label":"C","text":"经常","score":3},{"label":"D","text":"总是","score":4}]', 1),
(1, 2, '你是否常常觉得时间不够用？', '[{"label":"A","text":"从不","score":1},{"label":"B","text":"偶尔","score":2},{"label":"C","text":"经常","score":3},{"label":"D","text":"总是","score":4}]', 2),
(1, 3, '你是否容易因为小事而情绪波动？', '[{"label":"A","text":"从不","score":1},{"label":"B","text":"偶尔","score":2},{"label":"C","text":"经常","score":3},{"label":"D","text":"总是","score":4}]', 3),
(2, 1, '近两周你是否感到精神紧张、难以放松？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"轻度","score":2},{"label":"C","text":"中度","score":3},{"label":"D","text":"重度","score":4}]', 1),
(2, 2, '近两周你是否经常感到疲劳、缺乏活力？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"轻度","score":2},{"label":"C","text":"中度","score":3},{"label":"D","text":"重度","score":4}]', 2);

-- 内容审核（示例：一条待审核的知识）
INSERT INTO content_review (content_type, content_id, status, review_comment) VALUES
(1, 2, 0, '待审核');

-- =============================================================
-- 补充量表（专业量表 2 种 + 趣味测评 1 种）与演示数据
-- =============================================================

INSERT INTO scale (id, name, type, description, question_count, level, status, create_time) VALUES
(3, '抑郁情绪自评量表', 2, '面向抑郁情绪的标准化自评量表，用于早期筛查，结果需结合专业评估，不作诊断。', 5, 2, 1, NOW()),
(4, '焦虑状态自评量表', 2, '面向焦虑情绪的标准化自评量表，辅助识别紧张程度与焦虑水平。', 4, 2, 1, NOW()),
(5, '性格与压力趣味测评', 1, '通过趣味题目了解性格倾向与压力来源，结果仅供自我参考。', 4, 1, 1, NOW());

INSERT INTO scale_question (scale_id, question_no, content, options, sort) VALUES
(3, 1, '最近两周，你是否经常感到情绪低落、沮丧？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"偶尔","score":2},{"label":"C","text":"经常","score":3},{"label":"D","text":"几乎一直","score":4}]', 1),
(3, 2, '最近两周，你是否对原本感兴趣的事情失去兴趣？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"偶尔","score":2},{"label":"C","text":"经常","score":3},{"label":"D","text":"几乎一直","score":4}]', 1),
(3, 3, '你是否觉得自己的精力比以往明显不足？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"偶尔","score":2},{"label":"C","text":"经常","score":3},{"label":"D","text":"几乎一直","score":4}]', 1),
(3, 4, '你晚上是否经常入睡困难或早醒？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"偶尔","score":2},{"label":"C","text":"经常","score":3},{"label":"D","text":"几乎一直","score":4}]', 1),
(3, 5, '你是否常常感到自我评价偏低、对自己不满意？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"偶尔","score":2},{"label":"C","text":"经常","score":3},{"label":"D","text":"几乎一直","score":4}]', 1),
(4, 1, '最近两周，你是否经常感到紧张、难以放松？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"轻度","score":2},{"label":"C","text":"中度","score":3},{"label":"D","text":"重度","score":4}]', 1),
(4, 2, '你是否经常因为小事感到心慌或心跳加速？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"轻度","score":2},{"label":"C","text":"中度","score":3},{"label":"D","text":"重度","score":4}]', 1),
(4, 3, '面对公开场合或重要任务，你是否明显感到不安？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"轻度","score":2},{"label":"C","text":"中度","score":3},{"label":"D","text":"重度","score":4}]', 1),
(4, 4, '你是否难以控制担忧情绪，反复思考令你担心的事？', '[{"label":"A","text":"没有","score":1},{"label":"B","text":"轻度","score":2},{"label":"C","text":"中度","score":3},{"label":"D","text":"重度","score":4}]', 1),
(5, 1, '考试或deadline临近时，你通常属于哪种状态？', '[{"label":"A","text":"先完成再休息","score":1},{"label":"B","text":"边做边调整","score":2},{"label":"C","text":"容易拖延到最后","score":3},{"label":"D","text":"压力很大但说不出原因","score":4}]', 1),
(5, 2, '面对团队任务，你更倾向于？', '[{"label":"A","text":"主动承担","score":1},{"label":"B","text":"按分工完成","score":2},{"label":"C","text":"希望有人安排","score":3},{"label":"D","text":"尽量回避","score":4}]', 1),
(5, 3, '当情绪低落时，你更可能？', '[{"label":"A","text":"和好友聊聊","score":1},{"label":"B","text":"自己调整","score":2},{"label":"C","text":"转移注意力","score":3},{"label":"D","text":"什么都不想做","score":4}]', 1),
(5, 4, '一周里你通常有几天能规律作息？', '[{"label":"A","text":"6-7 天","score":1},{"label":"B","text":"5 天左右","score":2},{"label":"C","text":"3-4 天","score":3},{"label":"D","text":"几乎没有","score":4}]', 1);

-- 演示学生（张三，id=3）近 7 天心情打卡
INSERT INTO mood_checkin (user_id, mood, emotion_tags, stress_level, sleep_hours, study_status, description, checkin_date, create_time) VALUES
(3, 3, '考试,紧张', 3, 6.5, 3, '复习节奏有点赶，压力中等。', DATE_SUB(CURDATE(), INTERVAL 6 DAY), NOW()),
(3, 2, '低落,失眠', 4, 5.5, 2, '晚上总想着项目没做完，睡得不太好。', DATE_SUB(CURDATE(), INTERVAL 5 DAY), NOW()),
(3, 3, '紧张', 3, 6.0, 3, '上午小组讨论有点紧张，但顺利完成了。', DATE_SUB(CURDATE(), INTERVAL 4 DAY), NOW()),
(3, 4, '开心,放松', 2, 7.5, 4, '和朋友一起运动，心情好了很多。', DATE_SUB(CURDATE(), INTERVAL 3 DAY), NOW()),
(3, 3, '焦虑,考试', 3, 6.0, 3, '又要测验了，状态一般。', DATE_SUB(CURDATE(), INTERVAL 2 DAY), NOW()),
(3, 2, '低落,压力', 4, 5.0, 2, '连续几天效率低，情绪有点低落。', DATE_SUB(CURDATE(), INTERVAL 1 DAY), NOW()),
(3, 3, '压力,紧张', 3, 6.5, 3, '今天做了心理测评，结果让我重新认识了自己的状态。', CURDATE(), NOW());

-- 演示测评记录（得分率决定四级风险分层：<0.3 L1 / <0.6 L2 / <0.8 L3 / >=0.8 L4）
INSERT INTO assessment_record (user_id, scale_id, total_score, risk_level, result_text, create_time) VALUES
(3, 3, 16, 3, '你的测评结果提示近期情绪状态偏低，建议结合自助工具调整作息，并考虑预约咨询。', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 5, 7, 2, '你的压力主要来源于任务安排与作息不规律，属于常见情况，可通过时间管理与放松训练改善。', DATE_SUB(NOW(), INTERVAL 6 DAY));

INSERT INTO assessment_answer (record_id, question_id, answer, score) VALUES
(1, 13, 'C', 3), (1, 14, 'C', 3), (1, 15, 'D', 4), (1, 16, 'C', 3), (1, 17, 'C', 3),
(2, 21, 'B', 2), (2, 22, 'B', 2), (2, 23, 'C', 3), (2, 24, 'A', 1);

-- 演示预约与咨询闭环
INSERT INTO appointment (user_id, counselor_id, appointment_time, reason, status, create_time) VALUES
(3, 2, DATE_ADD(NOW(), INTERVAL 2 DAY), '最近情绪偏低，想和老师聊聊压力来源。', 0, NOW()),
(3, 2, DATE_SUB(NOW(), INTERVAL 7 DAY), '睡眠质量不好，希望做一次咨询。', 2, DATE_SUB(NOW(), INTERVAL 9 DAY));

INSERT INTO consultation_record (appointment_id, user_id, counselor_id, service_process, summary, create_time) VALUES
(2, 3, 2, '通过在线咨询与学生沟通近况，学生自述近期入睡困难、注意力不集中。',
 '情绪偏低主要与连续熬夜和任务压力相关，建议规律作息、每日打卡，并配合 4-7-8 呼吸法放松。', DATE_SUB(NOW(), INTERVAL 7 DAY));

INSERT INTO consultation_message (consultation_id, user_id, counselor_id, content, msg_type, is_read, create_time) VALUES
(1, 3, NULL, '老师好，这几天总是睡不好，注意力也没法集中。', 1, 1, DATE_SUB(NOW(), INTERVAL 7 DAY)),
(1, NULL, 2, '了解了，我们先从规律作息和放松练习开始，我这边也会持续跟进你的状态。', 2, 1, DATE_SUB(NOW(), INTERVAL 7 DAY));

INSERT INTO follow_up (consultation_id, user_id, counselor_id, follow_up_time, content, status) VALUES
(1, 3, 2, DATE_ADD(NOW(), INTERVAL 3 DAY), '回访重点关注：了解近一周睡眠与情绪变化，必要时安排面谈。', 0);

-- 演示数据授权（学生已授权咨询师查看测评与打卡数据）
INSERT INTO data_authorization (user_id, counselor_id, data_type, authorized, authorize_time) VALUES
(3, 2, 1, 1, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(3, 2, 2, 1, DATE_SUB(NOW(), INTERVAL 6 DAY));

-- 演示求助与意见反馈（type=1 紧急求助 / type=2 意见反馈）
INSERT INTO help_request (user_id, type, content, contact, status, handler_id, create_time) VALUES
(3, 1, '这两天压力比较大，希望老师能给我一些建议。', '13800000003', 1, 2, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 2, '建议在科普文章里增加“考试周专题”，并把趋势图支持导出图片。', '13800000003', 0, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 演示 AI 对话与成长计划
INSERT INTO ai_chat_session (user_id, title, created_at, updated_at) VALUES
(3, '最近压力很大想聊聊', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO ai_chat_message (session_id, user_id, role, content, created_at) VALUES
(1, 3, 'user', '最近压力很大，晚上总是睡不好，有什么建议吗？', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1, 3, 'assistant', '听起来你这段时间确实承受了不少压力。睡前可以试试 4-7-8 呼吸法，吸 4 秒、屏息 7 秒、呼气 8 秒，重复 4 轮；同时把每天的任务拆成小块，先完成最重要的那件。你的情绪记录我也会关注，如果持续低落，建议和咨询师预约一次面对面交流。', DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO ai_plan (user_id, risk_level, goal, cycle_days, status, created_at, updated_at) VALUES
(3, 3, '在 14 天内逐步稳定情绪状态：规律作息、每日记录情绪、完成两次放松练习，并主动预约一次咨询。', 14, 0, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO ai_plan_item (plan_id, day_num, phase, action, recommend_knowledge_id, recommend_tool_id, is_completed, completed_at) VALUES
(1, 1, '觉察', '完成今日心情打卡，记录情绪标签与压力水平', NULL, NULL, 1, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1, 2, '觉察', '阅读《认识情绪：情绪没有好坏之分》，理解情绪的三个层次', 1, NULL, 0, NULL),
(1, 3, '行动', '练习 4-7-8 呼吸法 4 轮，记录放松后的主观感受', NULL, 2, 0, NULL),
(1, 5, '行动', '完成一次心理压力自评量表，对比一周前的结果', NULL, NULL, 0, NULL),
(1, 7, '巩固', '与咨询师预约一次面对面咨询，梳理近期压力来源', NULL, NULL, 0, NULL),
(1, 14, '巩固', '复盘两周情绪趋势曲线，写下三件有效的应对方法', 2, NULL, 0, NULL);

-- 演示推荐记录、收藏、工具使用与重点关注
INSERT INTO recommendation (user_id, resource_type, resource_id, reason, create_time) VALUES
(3, 1, 1, '基于您的测评风险与近期情绪状态，为您推荐以下心理知识', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 1, 2, '基于您的测评风险与近期情绪状态，为您推荐以下心理知识', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 2, 2, '结合您近期的压力水平，为您推荐以下自助工具', DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO knowledge_favorite (user_id, knowledge_id, create_time) VALUES
(3, 1, DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 演示浏览行为记录（作为推荐 P 信号的浏览偏好输入）
INSERT INTO knowledge_view (user_id, knowledge_id, view_time) VALUES
(3, 1, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(3, 2, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3, 1, DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO tool_use_record (user_id, tool_id, tool_name, duration, create_time) VALUES
(3, 2, '4-7-8 呼吸法', 240, DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO focus_student (student_id, counselor_id, reason, source, status, create_time, update_time) VALUES
(3, 2, '连续一周情绪打卡偏低，测评结果提示风险等级 L3，需持续跟进', 1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

-- =============================================================
-- 初始化完成
-- =============================================================
