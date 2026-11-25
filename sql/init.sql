-- ============================================
-- 风电场建设工程进度管理平台 数据库初始化脚本
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS wind_power DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wind_power;

-- ============================================
-- 1. 系统管理相关表
-- ============================================

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(SHA-256加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像路径',
    status TINYINT DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除(0-正常 1-删除)'
) COMMENT '用户表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
    description VARCHAR(200) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除(0-正常 1-删除)'
) COMMENT '角色表';

-- 菜单权限表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID(0表示顶级)',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(50) COMMENT '图标名称',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    menu_type TINYINT DEFAULT 1 COMMENT '菜单类型(0-目录 1-菜单 2-按钮)',
    permission VARCHAR(100) COMMENT '权限标识',
    visible TINYINT DEFAULT 1 COMMENT '是否可见(0-隐藏 1-显示)',
    status TINYINT DEFAULT 1 COMMENT '状态(0-禁用 1-启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '菜单权限表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    UNIQUE KEY uk_user_role (user_id, role_id)
) COMMENT '用户角色关联表';

-- 角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) COMMENT '角色菜单关联表';

-- 操作日志表
DROP TABLE IF EXISTS sys_log;
CREATE TABLE sys_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation VARCHAR(200) COMMENT '操作描述',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间'
) COMMENT '操作日志表';

-- ============================================
-- 2. 业务相关表
-- ============================================

-- 项目表
DROP TABLE IF EXISTS biz_project;
CREATE TABLE biz_project (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_name VARCHAR(200) NOT NULL COMMENT '项目名称',
    project_code VARCHAR(50) NOT NULL UNIQUE COMMENT '项目编号',
    province VARCHAR(50) COMMENT '省',
    city VARCHAR(50) COMMENT '市',
    district VARCHAR(50) COMMENT '区',
    address VARCHAR(500) COMMENT '详细地址',
    capacity DECIMAL(10,2) COMMENT '装机容量(MW)',
    turbine_count INT COMMENT '风机数量',
    plan_start_date DATE COMMENT '计划开工日期',
    plan_end_date DATE COMMENT '计划竣工日期',
    actual_start_date DATE COMMENT '实际开工日期',
    actual_end_date DATE COMMENT '实际竣工日期',
    manager_id BIGINT COMMENT '项目负责人ID',
    description TEXT COMMENT '项目描述',
    status TINYINT DEFAULT 0 COMMENT '状态(0-未开工 1-施工中 2-已竣工 3-已验收)',
    progress DECIMAL(5,2) DEFAULT 0.00 COMMENT '项目进度(%)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除(0-正常 1-删除)'
) COMMENT '项目表';

-- 项目成员表
DROP TABLE IF EXISTS biz_project_member;
CREATE TABLE biz_project_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role VARCHAR(50) COMMENT '成员角色',
    join_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    UNIQUE KEY uk_project_user (project_id, user_id)
) COMMENT '项目成员表';

-- 施工阶段表
DROP TABLE IF EXISTS biz_stage;
CREATE TABLE biz_stage (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '所属项目ID',
    stage_name VARCHAR(100) NOT NULL COMMENT '阶段名称',
    description VARCHAR(500) COMMENT '阶段描述',
    plan_start_date DATE COMMENT '计划开始日期',
    plan_end_date DATE COMMENT '计划结束日期',
    actual_start_date DATE COMMENT '实际开始日期',
    actual_end_date DATE COMMENT '实际结束日期',
    weight DECIMAL(5,2) DEFAULT 0.00 COMMENT '权重占比(%)',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    status TINYINT DEFAULT 0 COMMENT '状态(0-未开始 1-进行中 2-已完成 3-已延期)',
    progress DECIMAL(5,2) DEFAULT 0.00 COMMENT '阶段进度(%)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除(0-正常 1-删除)'
) COMMENT '施工阶段表';

-- 阶段模板表
DROP TABLE IF EXISTS biz_stage_template;
CREATE TABLE biz_stage_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    stage_name VARCHAR(100) NOT NULL COMMENT '阶段名称',
    description VARCHAR(500) COMMENT '阶段描述',
    sort_order INT DEFAULT 0 COMMENT '排序号'
) COMMENT '阶段模板表';

-- 任务表
DROP TABLE IF EXISTS biz_task;
CREATE TABLE biz_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    stage_id BIGINT NOT NULL COMMENT '所属阶段ID',
    project_id BIGINT NOT NULL COMMENT '所属项目ID',
    task_name VARCHAR(200) NOT NULL COMMENT '任务名称',
    description TEXT COMMENT '任务描述',
    assignee_id BIGINT COMMENT '负责人ID',
    plan_start_date DATE COMMENT '计划开始日期',
    plan_end_date DATE COMMENT '计划结束日期',
    actual_start_date DATE COMMENT '实际开始日期',
    actual_end_date DATE COMMENT '实际结束日期',
    priority TINYINT DEFAULT 1 COMMENT '优先级(0-低 1-中 2-高)',
    status TINYINT DEFAULT 0 COMMENT '状态(0-待处理 1-进行中 2-已完成 3-已逾期)',
    progress DECIMAL(5,2) DEFAULT 0.00 COMMENT '完成百分比(%)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除(0-正常 1-删除)'
) COMMENT '任务表';

-- 进度填报表
DROP TABLE IF EXISTS biz_progress;
CREATE TABLE biz_progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    stage_id BIGINT NOT NULL COMMENT '阶段ID',
    reporter_id BIGINT NOT NULL COMMENT '填报人ID',
    work_description TEXT COMMENT '工作描述',
    percentage DECIMAL(5,2) COMMENT '完成百分比(%)',
    report_date DATE COMMENT '填报日期',
    status TINYINT DEFAULT 0 COMMENT '审批状态(0-待审批 1-已通过 2-已驳回)',
    approve_by BIGINT COMMENT '审批人ID',
    approve_time DATETIME COMMENT '审批时间',
    reject_reason VARCHAR(500) COMMENT '驳回原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除(0-正常 1-删除)'
) COMMENT '进度填报表';

-- 进度图片表
DROP TABLE IF EXISTS biz_progress_image;
CREATE TABLE biz_progress_image (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    progress_id BIGINT NOT NULL COMMENT '进度填报ID',
    image_url VARCHAR(500) NOT NULL COMMENT '图片路径',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '进度图片表';

-- 问题记录表
DROP TABLE IF EXISTS biz_issue;
CREATE TABLE biz_issue (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    stage_id BIGINT COMMENT '阶段ID',
    title VARCHAR(200) NOT NULL COMMENT '问题标题',
    description TEXT COMMENT '问题描述',
    issue_type TINYINT DEFAULT 4 COMMENT '问题类型(0-质量问题 1-安全隐患 2-设备故障 3-天气影响 4-其他)',
    severity TINYINT DEFAULT 1 COMMENT '严重程度(0-轻微 1-一般 2-严重)',
    reporter_id BIGINT COMMENT '上报人ID',
    handler_id BIGINT COMMENT '处理人ID',
    solution TEXT COMMENT '处理方案',
    status TINYINT DEFAULT 0 COMMENT '状态(0-待处理 1-处理中 2-已解决 3-已关闭)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除(0-正常 1-删除)'
) COMMENT '问题记录表';

-- 问题图片表
DROP TABLE IF EXISTS biz_issue_image;
CREATE TABLE biz_issue_image (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    issue_id BIGINT NOT NULL COMMENT '问题ID',
    image_url VARCHAR(500) NOT NULL COMMENT '图片路径',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '问题图片表';

-- 通知表
DROP TABLE IF EXISTS biz_notification;
CREATE TABLE biz_notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT COMMENT '通知内容',
    type VARCHAR(50) COMMENT '通知类型(task-任务 progress-进度 issue-问题)',
    related_id BIGINT COMMENT '关联业务ID',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读(0-未读 1-已读)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '通知表';

-- ============================================
-- 3. 插入测试数据
-- ============================================

-- ---------- 角色数据 ----------
INSERT INTO sys_role (id, role_name, role_key, description, status, create_time, create_by) VALUES
(1, '系统管理员', 'admin', '系统最高权限管理员，可管理所有功能', 1, '2026-01-05 09:00:00', 'system'),
(2, '项目经理', 'manager', '负责项目创建、进度审批和人员管理', 1, '2026-01-05 09:05:00', 'system'),
(3, '施工人员', 'worker', '负责任务执行、进度填报和问题上报', 1, '2026-01-05 09:10:00', 'system');

-- ---------- 用户数据 (密码均为123456的SHA-256) ----------
INSERT INTO sys_user (id, username, password, real_name, phone, email, avatar, status, create_time, create_by) VALUES
(1, 'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '管理员', '13800000001', 'admin@windpower.com', NULL, 1, '2026-01-05 10:00:00', 'system'),
(2, 'zhangwei', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '张伟', '13800000002', 'zhangwei@windpower.com', NULL, 1, '2026-01-08 14:30:00', 'admin'),
(3, 'liming', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李明', '13800000003', 'liming@windpower.com', NULL, 1, '2026-01-10 09:15:00', 'admin'),
(4, 'wangfang', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王芳', '13800000004', 'wangfang@windpower.com', NULL, 1, '2026-01-12 11:20:00', 'admin'),
(5, 'liuyang', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '刘洋', '13800000005', 'liuyang@windpower.com', NULL, 1, '2026-01-13 08:45:00', 'admin'),
(6, 'chenxin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '陈鑫', '13800000006', 'chenxin@windpower.com', NULL, 1, '2026-01-14 15:30:00', 'admin'),
(7, 'zhaojun', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '赵军', '13800000007', 'zhaojun@windpower.com', NULL, 1, '2026-01-15 10:00:00', 'admin'),
(8, 'huanghe', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '黄河', '13800000008', 'huanghe@windpower.com', NULL, 1, '2026-01-16 13:20:00', 'admin');

-- ---------- 用户角色关联 ----------
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),  -- admin -> 系统管理员
(2, 2),  -- zhangwei -> 项目经理
(3, 2),  -- liming -> 项目经理
(4, 3),  -- wangfang -> 施工人员
(5, 3),  -- liuyang -> 施工人员
(6, 3),  -- chenxin -> 施工人员
(7, 3),  -- zhaojun -> 施工人员
(8, 3);  -- huanghe -> 施工人员

-- ---------- 菜单数据 ----------
INSERT INTO sys_menu (id, parent_id, menu_name, path, component, icon, sort_order, menu_type, permission, visible) VALUES
-- 顶级菜单
(1,  0, '工作台',     '/dashboard',    'dashboard/Dashboard',     'Odometer',     1, 1, NULL, 1),
(2,  0, '项目管理',   '/project',      NULL,                      'Folder',       2, 0, NULL, 1),
(3,  0, '施工管理',   '/task',         NULL,                      'SetUp',        3, 0, NULL, 1),
(4,  0, '进度管理',   '/progress',     NULL,                      'TrendCharts',  4, 0, NULL, 1),
(5,  0, '问题管理',   '/issue',        NULL,                      'Warning',      5, 0, NULL, 1),
(6,  0, '数据可视化', '/chart',        NULL,                      'DataAnalysis', 6, 0, NULL, 1),
(7,  0, '消息中心',   '/notification', 'notification/Notification','Bell',        7, 1, NULL, 1),
(8,  0, '系统管理',   '/system',       NULL,                      'Setting',      8, 0, NULL, 1),
-- 项目管理子菜单
(21, 2, '项目列表',   'list',          'project/ProjectList',     'List',         1, 1, 'project:list', 1),
-- 施工管理子菜单
(31, 3, '任务管理',   'list',          'task/TaskList',           'Tickets',      1, 1, 'task:list', 1),
(32, 3, '任务看板',   'board',         'task/TaskBoard',          'Grid',         2, 1, 'task:board', 1),
-- 进度管理子菜单
(41, 4, '进度填报',   'report',        'progress/ProgressReport', 'Edit',         1, 1, 'progress:report', 1),
(42, 4, '进度审批',   'approve',       'progress/ProgressApprove','Checked',      2, 1, 'progress:approve', 1),
-- 问题管理子菜单
(51, 5, '问题列表',   'list',          'issue/IssueList',         'Document',     1, 1, 'issue:list', 1),
-- 数据可视化子菜单
(61, 6, '甘特图',     'gantt',         'chart/Gantt',             'Calendar',     1, 1, 'chart:gantt', 1),
(62, 6, '统计报表',   'statistics',    'chart/Statistics',        'PieChart',     2, 1, 'chart:statistics', 1),
-- 系统管理子菜单
(81, 8, '用户管理',   'user',          'system/User',             'User',         1, 1, 'system:user', 1),
(82, 8, '角色管理',   'role',          'system/Role',             'UserFilled',   2, 1, 'system:role', 1),
(83, 8, '菜单管理',   'menu',          'system/Menu',             'Menu',         3, 1, 'system:menu', 0),
(84, 8, '操作日志',   'log',           'system/Log',              'Notebook',     4, 1, 'system:log', 1);

-- ---------- 角色菜单关联 ----------
-- 系统管理员拥有全部菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,21),(1,3),(1,31),(1,32),(1,4),(1,41),(1,42),
(1,5),(1,51),(1,6),(1,61),(1,62),(1,7),(1,8),(1,81),(1,82),(1,83),(1,84);
-- 项目经理菜单(无系统管理)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,1),(2,2),(2,21),(2,3),(2,31),(2,32),(2,4),(2,41),(2,42),
(2,5),(2,51),(2,6),(2,61),(2,62),(2,7);
-- 施工人员菜单(仅工作台、任务、进度填报、问题上报、消息)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3,1),(3,3),(3,31),(3,4),(3,41),(3,5),(3,51),(3,7);

-- ---------- 阶段模板数据 ----------
INSERT INTO biz_stage_template (id, stage_name, description, sort_order) VALUES
(1, '场地平整与道路施工', '包括进场道路修建、施工便道修建、吊装平台建设', 1),
(2, '基础施工', '包括风机基础开挖、钢筋绑扎、混凝土浇筑及养护', 2),
(3, '集电线路施工', '包括电缆沟开挖、电缆敷设、杆塔基础及架设', 3),
(4, '升压站建设', '包括主变基础施工、主变安装、配电装置安装', 4),
(5, '风机设备安装', '包括塔筒吊装、机舱安装、叶片安装', 5),
(6, '电气调试', '包括单机调试、场内并网调试、系统联调', 6),
(7, '竣工验收', '包括工程竣工验收、资料移交、正式运营移交', 7);

-- ---------- 项目数据 ----------
INSERT INTO biz_project (id, project_name, project_code, province, city, district, address, capacity, turbine_count, plan_start_date, plan_end_date, actual_start_date, manager_id, description, status, progress, create_time, create_by) VALUES
(1, '华北风电场一期工程', 'WP202601', '河北省', '张家口市', '崇礼区', '崇礼区北部山区风电场规划区域', 150.00, 30, '2026-02-15', '2026-12-31', '2026-02-18', 2, '华北地区大型陆上风电场建设项目，总装机容量150MW，采用5MW单机容量风力发电机组30台', 1, 46.50, '2026-02-01 09:30:00', 'admin'),
(2, '东海海上风电场二期工程', 'WP202602', '江苏省', '南通市', '如东县', '如东县东部近海海域', 200.00, 25, '2026-03-01', '2027-06-30', '2026-03-05', 2, '东海海上风电场二期工程，采用8MW大型海上风力发电机组25台，总装机容量200MW', 1, 22.00, '2026-02-05 14:00:00', 'admin'),
(3, '西部高原风电场项目', 'WP202603', '甘肃省', '酒泉市', '瓜州县', '瓜州县戈壁风电产业园区', 100.00, 20, '2026-06-01', '2027-03-31', NULL, 3, '西部高原戈壁地区风电场项目，利用高原风力资源，采用5MW机组20台', 0, 0.00, '2026-02-10 10:15:00', 'admin');

-- ---------- 项目成员 ----------
INSERT INTO biz_project_member (project_id, user_id, role, join_time) VALUES
(1, 2, '项目经理', '2026-02-01 09:30:00'),
(1, 4, '施工人员', '2026-02-10 08:00:00'),
(1, 5, '施工人员', '2026-02-10 08:00:00'),
(1, 6, '施工人员', '2026-02-12 09:00:00'),
(2, 2, '项目经理', '2026-02-05 14:00:00'),
(2, 7, '施工人员', '2026-02-20 08:30:00'),
(2, 8, '施工人员', '2026-02-20 08:30:00'),
(3, 3, '项目经理', '2026-02-10 10:15:00'),
(3, 4, '施工人员', '2026-02-15 09:00:00'),
(3, 5, '施工人员', '2026-02-15 09:00:00');

-- ---------- 施工阶段(项目1) ----------
INSERT INTO biz_stage (id, project_id, stage_name, description, plan_start_date, plan_end_date, actual_start_date, actual_end_date, weight, sort_order, status, progress, create_time) VALUES
(1,  1, '场地平整与道路施工', '进场道路、施工便道修建及吊装平台建设',   '2026-02-15', '2026-03-15', '2026-02-18', '2026-03-12', 10.00, 1, 2, 100.00, '2026-02-05 10:00:00'),
(2,  1, '基础施工',          '风机基础开挖、钢筋绑扎、混凝土浇筑养护', '2026-03-16', '2026-05-15', '2026-03-16', '2026-05-10', 20.00, 2, 2, 100.00, '2026-02-05 10:05:00'),
(3,  1, '集电线路施工',      '电缆沟开挖、电缆敷设、杆塔基础及架设',   '2026-05-01', '2026-07-15', '2026-05-05', NULL,         15.00, 3, 1, 70.00,  '2026-02-05 10:10:00'),
(4,  1, '升压站建设',        '主变基础施工、主变安装、配电装置安装',     '2026-06-01', '2026-08-31', '2026-06-05', NULL,         15.00, 4, 1, 40.00,  '2026-02-05 10:15:00'),
(5,  1, '风机设备安装',      '塔筒吊装、机舱安装、叶片安装',           '2026-07-01', '2026-10-31', NULL,         NULL,         25.00, 5, 0, 0.00,   '2026-02-05 10:20:00'),
(6,  1, '电气调试',          '单机调试、场内并网调试、系统联调',         '2026-10-01', '2026-11-30', NULL,         NULL,         10.00, 6, 0, 0.00,   '2026-02-05 10:25:00'),
(7,  1, '竣工验收',          '工程竣工验收、资料移交、正式运营移交',     '2026-12-01', '2026-12-31', NULL,         NULL,         5.00,  7, 0, 0.00,   '2026-02-05 10:30:00');

-- ---------- 施工阶段(项目2) ----------
INSERT INTO biz_stage (id, project_id, stage_name, description, plan_start_date, plan_end_date, actual_start_date, actual_end_date, weight, sort_order, status, progress, create_time) VALUES
(8,  2, '场地平整与道路施工', '海上施工平台搭建及航道规划',             '2026-03-01', '2026-04-15', '2026-03-05', '2026-04-10', 10.00, 1, 2, 100.00, '2026-02-10 09:00:00'),
(9,  2, '基础施工',          '单桩基础打桩及导管架安装',               '2026-04-01', '2026-07-31', '2026-04-05', NULL,         20.00, 2, 1, 60.00,  '2026-02-10 09:05:00'),
(10, 2, '集电线路施工',      '海底电缆敷设及接驳',                     '2026-07-01', '2026-09-30', NULL,         NULL,         15.00, 3, 0, 0.00,   '2026-02-10 09:10:00'),
(11, 2, '升压站建设',        '海上升压站安装及调试',                   '2026-08-01', '2026-11-30', NULL,         NULL,         15.00, 4, 0, 0.00,   '2026-02-10 09:15:00'),
(12, 2, '风机设备安装',      '海上风机吊装及安装',                     '2026-10-01', '2027-03-31', NULL,         NULL,         25.00, 5, 0, 0.00,   '2026-02-10 09:20:00'),
(13, 2, '电气调试',          '海上风机调试及并网',                     '2027-03-01', '2027-05-31', NULL,         NULL,         10.00, 6, 0, 0.00,   '2026-02-10 09:25:00'),
(14, 2, '竣工验收',          '海上风电场整体验收及移交',               '2027-06-01', '2027-06-30', NULL,         NULL,         5.00,  7, 0, 0.00,   '2026-02-10 09:30:00');

-- ---------- 任务数据(项目1-阶段1: 场地平整，已完成) ----------
INSERT INTO biz_task (id, stage_id, project_id, task_name, description, assignee_id, plan_start_date, plan_end_date, actual_start_date, actual_end_date, priority, status, progress, create_time, create_by) VALUES
(1,  1, 1, '进场道路清理平整', '清理施工区域进场道路，保证大型设备运输通行', 4, '2026-02-15', '2026-02-25', '2026-02-18', '2026-02-24', 2, 2, 100.00, '2026-02-12 09:00:00', 'zhangwei'),
(2,  1, 1, '施工便道修建',     '修建风电场内部各机位间施工便道',           5, '2026-02-20', '2026-03-05', '2026-02-21', '2026-03-03', 1, 2, 100.00, '2026-02-12 09:10:00', 'zhangwei'),
(3,  1, 1, '吊装平台建设',     '建设各风机机位吊装平台及临时堆场',         6, '2026-03-01', '2026-03-15', '2026-03-02', '2026-03-12', 2, 2, 100.00, '2026-02-12 09:20:00', 'zhangwei');

-- ---------- 任务数据(项目1-阶段2: 基础施工，已完成) ----------
INSERT INTO biz_task (id, stage_id, project_id, task_name, description, assignee_id, plan_start_date, plan_end_date, actual_start_date, actual_end_date, priority, status, progress, create_time, create_by) VALUES
(4,  2, 1, '风机基础开挖',     '按照设计图纸进行30台风机基础开挖',         4, '2026-03-16', '2026-04-05', '2026-03-16', '2026-04-02', 2, 2, 100.00, '2026-03-10 08:30:00', 'zhangwei'),
(5,  2, 1, '钢筋笼制作安装',   '制作钢筋笼并吊装至基础坑内',             5, '2026-03-25', '2026-04-20', '2026-03-26', '2026-04-18', 2, 2, 100.00, '2026-03-10 08:40:00', 'zhangwei'),
(6,  2, 1, '混凝土浇筑',       '对30台风机基础进行混凝土浇筑',             6, '2026-04-10', '2026-05-05', '2026-04-12', '2026-05-03', 2, 2, 100.00, '2026-03-10 08:50:00', 'zhangwei'),
(7,  2, 1, '基础养护',         '混凝土浇筑后进行养护，确保强度达标',       4, '2026-05-01', '2026-05-15', '2026-05-01', '2026-05-10', 1, 2, 100.00, '2026-03-10 09:00:00', 'zhangwei');

-- ---------- 任务数据(项目1-阶段3: 集电线路，进行中) ----------
INSERT INTO biz_task (id, stage_id, project_id, task_name, description, assignee_id, plan_start_date, plan_end_date, actual_start_date, actual_end_date, priority, status, progress, create_time, create_by) VALUES
(8,  3, 1, '电缆沟开挖',       '按照线路规划开挖集电线路电缆沟',           4, '2026-05-01', '2026-05-25', '2026-05-05', '2026-05-22', 1, 2, 100.00, '2026-04-25 10:00:00', 'zhangwei'),
(9,  3, 1, '电缆敷设',         '在电缆沟内敷设35kV集电线路电缆',          5, '2026-05-20', '2026-06-20', '2026-05-22', NULL,         2, 1, 80.00,  '2026-04-25 10:10:00', 'zhangwei'),
(10, 3, 1, '杆塔基础施工',     '架空集电线路杆塔基础浇筑',               6, '2026-06-01', '2026-06-30', '2026-06-03', NULL,         1, 1, 50.00,  '2026-04-25 10:20:00', 'zhangwei'),
(11, 3, 1, '杆塔架设',         '架空集电线路杆塔组立及挂线',             4, '2026-06-20', '2026-07-15', NULL,         NULL,         1, 0, 0.00,   '2026-04-25 10:30:00', 'zhangwei');

-- ---------- 任务数据(项目1-阶段4: 升压站，进行中) ----------
INSERT INTO biz_task (id, stage_id, project_id, task_name, description, assignee_id, plan_start_date, plan_end_date, actual_start_date, actual_end_date, priority, status, progress, create_time, create_by) VALUES
(12, 4, 1, '主变基础施工',     '升压站主变压器基础施工及设备间建设',       5, '2026-06-01', '2026-06-30', '2026-06-05', '2026-06-28', 2, 2, 100.00, '2026-05-25 14:00:00', 'zhangwei'),
(13, 4, 1, '主变安装',         '主变压器就位、接线及调试',               6, '2026-07-01', '2026-08-15', '2026-07-03', NULL,         2, 1, 30.00,  '2026-05-25 14:10:00', 'zhangwei'),
(14, 4, 1, '配电装置安装',     'GIS开关柜等配电装置安装接线',             4, '2026-07-15', '2026-08-31', NULL,         NULL,         1, 0, 0.00,   '2026-05-25 14:20:00', 'zhangwei');

-- ---------- 任务数据(项目2-阶段1: 场地平整，已完成) ----------
INSERT INTO biz_task (id, stage_id, project_id, task_name, description, assignee_id, plan_start_date, plan_end_date, actual_start_date, actual_end_date, priority, status, progress, create_time, create_by) VALUES
(15, 8, 2, '海上施工平台搭建', '搭建海上施工临时平台及物料转运站',         7, '2026-03-01', '2026-03-25', '2026-03-05', '2026-03-22', 2, 2, 100.00, '2026-02-25 09:00:00', 'zhangwei'),
(16, 8, 2, '施工航道规划标记', '规划施工船只航行路线并设置标识',           8, '2026-03-10', '2026-04-15', '2026-03-12', '2026-04-10', 1, 2, 100.00, '2026-02-25 09:10:00', 'zhangwei');

-- ---------- 任务数据(项目2-阶段2: 基础施工，进行中) ----------
INSERT INTO biz_task (id, stage_id, project_id, task_name, description, assignee_id, plan_start_date, plan_end_date, actual_start_date, actual_end_date, priority, status, progress, create_time, create_by) VALUES
(17, 9, 2, '单桩基础打桩',     '使用液压打桩锤进行海上单桩基础施工',       7, '2026-04-01', '2026-06-30', '2026-04-05', NULL,         2, 1, 70.00,  '2026-03-20 10:00:00', 'zhangwei'),
(18, 9, 2, '导管架安装',       '安装导管架过渡段连接单桩与风机塔筒',       8, '2026-05-01', '2026-07-31', '2026-05-05', NULL,         2, 1, 50.00,  '2026-03-20 10:10:00', 'zhangwei');

-- ---------- 进度填报数据 ----------
INSERT INTO biz_progress (id, task_id, project_id, stage_id, reporter_id, work_description, percentage, report_date, status, approve_by, approve_time, reject_reason, create_time) VALUES
-- 项目1已完成的任务进度
(1,  1, 1, 1, 4, '完成进场道路初步清理，清除路面障碍物约2公里', 40.00, '2026-02-20', 1, 2, '2026-02-20 17:00:00', NULL, '2026-02-20 16:30:00'),
(2,  1, 1, 1, 4, '进场道路路基碾压完成，路面碎石铺设进行中',     75.00, '2026-02-22', 1, 2, '2026-02-22 18:00:00', NULL, '2026-02-22 17:00:00'),
(3,  1, 1, 1, 4, '进场道路全部完工，通过通行测试',               100.00, '2026-02-24', 1, 2, '2026-02-24 17:30:00', NULL, '2026-02-24 16:45:00'),
(4,  2, 1, 1, 5, '施工便道线路规划完成，开始路基施工',           30.00, '2026-02-25', 1, 2, '2026-02-25 17:00:00', NULL, '2026-02-25 16:00:00'),
(5,  2, 1, 1, 5, '便道路基施工过半，部分路段已铺设碎石',         65.00, '2026-02-28', 1, 2, '2026-02-28 17:30:00', NULL, '2026-02-28 16:30:00'),
(6,  2, 1, 1, 5, '全部施工便道修建完成',                         100.00, '2026-03-03', 1, 2, '2026-03-03 18:00:00', NULL, '2026-03-03 17:00:00'),
(7,  3, 1, 1, 6, '吊装平台场地平整完成，开始基础处理',           35.00, '2026-03-05', 1, 2, '2026-03-05 17:00:00', NULL, '2026-03-05 16:00:00'),
(8,  3, 1, 1, 6, '吊装平台基础碾压完成，正在铺设钢板',           80.00, '2026-03-09', 1, 2, '2026-03-09 17:30:00', NULL, '2026-03-09 16:30:00'),
(9,  3, 1, 1, 6, '30台风机吊装平台全部建设完成',                 100.00, '2026-03-12', 1, 2, '2026-03-12 18:00:00', NULL, '2026-03-12 17:00:00'),
-- 项目1进行中的任务进度
(10, 9, 1, 3, 5, '35kV电缆开始铺设，完成第一段约3km',           40.00, '2026-06-01', 1, 2, '2026-06-01 17:00:00', NULL, '2026-06-01 16:30:00'),
(11, 9, 1, 3, 5, '电缆敷设持续推进，累计完成约6km',             60.00, '2026-06-10', 1, 2, '2026-06-10 17:30:00', NULL, '2026-06-10 16:30:00'),
(12, 9, 1, 3, 5, '电缆敷设完成约80%，剩余部分预计下周完成',     80.00, '2026-06-18', 1, 2, '2026-06-18 18:00:00', NULL, '2026-06-18 17:00:00'),
(13, 10, 1, 3, 6,'杆塔基础浇筑完成15个，进度50%',               50.00, '2026-06-15', 1, 2, '2026-06-15 17:00:00', NULL, '2026-06-15 16:30:00'),
(14, 13, 1, 4, 6,'主变压器运输到场，开始就位安装',               30.00, '2026-07-10', 1, 2, '2026-07-10 17:30:00', NULL, '2026-07-10 16:30:00'),
-- 待审批的进度
(15, 9, 1, 3, 5, '电缆敷设最后一段已完成接头制作，正在进行耐压试验', 85.00, '2026-04-08', 0, NULL, NULL, NULL, '2026-04-08 16:00:00'),
(16, 10, 1, 3, 6,'杆塔基础施工继续推进，累计完成18个',           55.00, '2026-04-09', 0, NULL, NULL, NULL, '2026-04-09 16:30:00'),
-- 被驳回的进度
(17, 17, 2, 9, 7,'单桩打桩作业进展顺利', 75.00, '2026-04-05', 2, 2, '2026-04-05 18:00:00', '缺少打桩深度记录数据，请补充后重新提交', '2026-04-05 16:00:00'),
-- 项目2进度
(18, 17, 2, 9, 7,'完成首批5根单桩基础施工，打桩深度均达设计要求', 35.00, '2026-04-15', 1, 2, '2026-04-15 17:00:00', NULL, '2026-04-15 16:00:00'),
(19, 17, 2, 9, 7,'累计完成14根单桩基础，施工质量检验合格',       70.00, '2026-05-20', 1, 2, '2026-05-20 17:30:00', NULL, '2026-05-20 16:30:00'),
(20, 18, 2, 9, 8,'首批导管架运输到位，开始安装作业',             25.00, '2026-05-10', 1, 2, '2026-05-10 17:00:00', NULL, '2026-05-10 16:00:00'),
(21, 18, 2, 9, 8,'累计完成12套导管架安装，水下灌浆连接正常',     50.00, '2026-06-15', 1, 2, '2026-06-15 18:00:00', NULL, '2026-06-15 17:00:00');

-- ---------- 问题记录数据 ----------
INSERT INTO biz_issue (id, project_id, stage_id, title, description, issue_type, severity, reporter_id, handler_id, solution, status, create_time, update_time) VALUES
(1, 1, 3, '集电线路路径与规划偏差', '实际电缆沟开挖过程中发现部分路段地下有岩石层，需要调整线路走向', 0, 1, 4, 5, '联系设计院进行线路优化调整，绕避岩石层区域', 2, '2026-03-18 10:30:00', '2026-03-22 16:00:00'),
(2, 1, 2, '基础施工裂缝问题', '第12号风机基础养护期间发现表面出现细微裂缝，需要评估结构安全', 0, 2, 6, 4, '经检测裂缝为表面收缩裂缝，不影响结构安全，已进行表面修补处理', 3, '2026-04-20 14:00:00', '2026-04-28 11:00:00'),
(3, 2, 9, '海上施工遇大风暂停', '近日海上风力达到7-8级，施工船只无法正常作业，打桩作业被迫暂停', 3, 2, 7, NULL, NULL, 0, '2026-04-02 08:00:00', '2026-04-02 08:00:00'),
(4, 1, 4, '升压站主变运输延迟', '供应商通知主变压器运输因超限运输审批延迟，预计推迟15天到场', 4, 1, 5, 6, '已与供应商沟通协调加急审批，同步调整施工计划', 2, '2026-03-25 09:00:00', '2026-04-01 15:00:00'),
(5, 1, 1, '道路边坡滑塌', '近期连续降雨导致进场道路部分边坡出现滑塌，影响设备运输', 1, 1, 4, 5, '已完成边坡修复加固工作，增设排水设施', 3, '2026-03-08 07:30:00', '2026-03-15 16:00:00'),
(6, 2, 8, '施工平台锈蚀检查', '海上施工平台部分钢结构出现锈蚀，需要进行防腐处理', 2, 0, 8, 7, '已进行除锈和重新涂装防腐涂层', 3, '2026-03-28 11:00:00', '2026-04-05 14:00:00');

-- ---------- 通知数据 ----------
INSERT INTO biz_notification (id, user_id, title, content, type, related_id, is_read, create_time) VALUES
(1,  4, '新任务指派', '您有一个新的任务【进场道路清理平整】已指派给您，请及时查看', 'task', 1, 1, '2026-02-12 09:00:00'),
(2,  5, '新任务指派', '您有一个新的任务【施工便道修建】已指派给您，请及时查看', 'task', 2, 1, '2026-02-12 09:10:00'),
(3,  6, '新任务指派', '您有一个新的任务【吊装平台建设】已指派给您，请及时查看', 'task', 3, 1, '2026-02-12 09:20:00'),
(4,  4, '进度审批通过', '您提交的【进场道路清理平整】进度填报已审批通过', 'progress', 1, 1, '2026-02-20 17:00:00'),
(5,  5, '进度审批通过', '您提交的【施工便道修建】进度填报已审批通过', 'progress', 4, 1, '2026-02-25 17:00:00'),
(6,  4, '新任务指派', '您有一个新的任务【电缆沟开挖】已指派给您，请及时查看', 'task', 8, 1, '2026-04-25 10:00:00'),
(7,  5, '新任务指派', '您有一个新的任务【电缆敷设】已指派给您，请及时查看', 'task', 9, 1, '2026-04-25 10:10:00'),
(8,  7, '进度审批驳回', '您提交的【单桩基础打桩】进度填报被驳回，原因：缺少打桩深度记录数据', 'progress', 17, 1, '2026-04-05 18:00:00'),
(9,  2, '问题上报通知', '施工人员王芳上报了一个新问题【集电线路路径与规划偏差】', 'issue', 1, 1, '2026-03-18 10:30:00'),
(10, 2, '问题上报通知', '施工人员陈鑫上报了一个新问题【基础施工裂缝问题】', 'issue', 2, 1, '2026-04-20 14:00:00'),
(11, 5, '进度审批通过', '您提交的【电缆敷设】进度填报(80%)已审批通过', 'progress', 12, 0, '2026-06-18 18:00:00'),
(12, 6, '进度审批通过', '您提交的【杆塔基础施工】进度填报(50%)已审批通过', 'progress', 13, 0, '2026-06-15 17:00:00'),
(13, 2, '问题上报通知', '施工人员赵军上报了一个新问题【海上施工遇大风暂停】', 'issue', 3, 0, '2026-04-02 08:00:00'),
(14, 4, '新任务指派', '您有一个新的任务【杆塔架设】已指派给您，请及时查看', 'task', 11, 0, '2026-04-25 10:30:00'),
(15, 6, '新任务指派', '您有一个新的任务【主变安装】已指派给您，请及时查看', 'task', 13, 0, '2026-05-25 14:10:00');

-- ---------- 操作日志数据 ----------
INSERT INTO sys_log (user_id, username, operation, method, params, ip, create_time) VALUES
(1, 'admin', '用户登录', 'POST', '/api/auth/login', '192.168.1.100', '2026-01-05 10:00:00'),
(1, 'admin', '新增用户: 张伟', 'POST', '/api/user', '192.168.1.100', '2026-01-08 14:30:00'),
(1, 'admin', '新增用户: 李明', 'POST', '/api/user', '192.168.1.100', '2026-01-10 09:15:00'),
(1, 'admin', '新增用户: 王芳', 'POST', '/api/user', '192.168.1.100', '2026-01-12 11:20:00'),
(1, 'admin', '新增用户: 刘洋', 'POST', '/api/user', '192.168.1.100', '2026-01-13 08:45:00'),
(1, 'admin', '新增用户: 陈鑫', 'POST', '/api/user', '192.168.1.100', '2026-01-14 15:30:00'),
(2, 'zhangwei', '用户登录', 'POST', '/api/auth/login', '192.168.1.101', '2026-02-01 09:00:00'),
(2, 'zhangwei', '新增项目: 华北风电场一期工程', 'POST', '/api/project', '192.168.1.101', '2026-02-01 09:30:00'),
(2, 'zhangwei', '新增项目: 东海海上风电场二期工程', 'POST', '/api/project', '192.168.1.101', '2026-02-05 14:00:00'),
(1, 'admin', '新增项目: 西部高原风电场项目', 'POST', '/api/project', '192.168.1.100', '2026-02-10 10:15:00'),
(2, 'zhangwei', '创建任务: 进场道路清理平整', 'POST', '/api/task', '192.168.1.101', '2026-02-12 09:00:00'),
(2, 'zhangwei', '审批通过进度填报', 'PUT', '/api/progress/approve', '192.168.1.101', '2026-02-20 17:00:00'),
(4, 'wangfang', '用户登录', 'POST', '/api/auth/login', '192.168.1.102', '2026-02-20 08:00:00'),
(4, 'wangfang', '提交进度填报', 'POST', '/api/progress', '192.168.1.102', '2026-02-20 16:30:00'),
(2, 'zhangwei', '审批通过进度填报', 'PUT', '/api/progress/approve', '192.168.1.101', '2026-03-03 18:00:00'),
(4, 'wangfang', '上报问题: 集电线路路径与规划偏差', 'POST', '/api/issue', '192.168.1.102', '2026-03-18 10:30:00'),
(3, 'liming', '用户登录', 'POST', '/api/auth/login', '192.168.1.103', '2026-03-20 09:00:00'),
(7, 'zhaojun', '用户登录', 'POST', '/api/auth/login', '192.168.1.104', '2026-04-01 08:30:00'),
(7, 'zhaojun', '上报问题: 海上施工遇大风暂停', 'POST', '/api/issue', '192.168.1.104', '2026-04-02 08:00:00'),
(2, 'zhangwei', '审批驳回进度填报', 'PUT', '/api/progress/approve', '192.168.1.101', '2026-04-05 18:00:00');
