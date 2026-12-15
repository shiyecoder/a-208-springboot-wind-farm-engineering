# 基于SpringBoot+Vue的风电场建设工程进度管理平台的设计与开发

**项目编号** `A-208`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-208，基于SpringBoot+Vue的风电场建设工程进度管理平台的设计与开发」。具体材料以回复为准。

## 项目简介

风电场建设工程涉及多个施工阶段、多种设备安装及调试环节，工程周期长、参与方多、管理复杂度高。传统的纸质或 Excel 管理方式难以实时掌握工程进度、及时发现延期风险。本平台旨在为风电场建设提供一套数字化的工程进度管理解决方案，实现项目全生命周期的进度可视化管控。

为管理员提供统计、项目、角色、用户、标签、菜单等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **系统管理员**　管理用户、角色、系统配置，拥有全部权限。
- **项目经理**　创建/管理项目，制定计划，审批进度，查看统计报表。
- **施工人员**　填报每日施工进度、上传现场照片、提交问题反馈。
- 前端根据角色动态渲染侧边栏菜单。

#### 核心功能

**用户管理（管理员）**

用户列表（分页、按姓名/角色搜索）。新增用户（用户名、密码、真实姓名、手机号、角色分配）。

**个人中心**

查看/修改个人信息（姓名、手机号、邮箱）。修改密码（需输入旧密码验证）。

**项目信息管理**

- 项目列表（分页、按名称/状态筛选）。
- 风电场位置（省/市/区 + 详细地址）。
- 删除项目（仅未开工状态可删除）。
- **项目状态流转**　未开工 → 施工中 → 已竣工 → 已验收。

**项目详情**

展示项目下所有施工阶段及进度。展示项目整体完成百分比（进度条）。

编辑阶段信息（阶段名称、计划开始/结束日期、权重占比）。

**任务列表**

每个施工阶段下可创建多个具体任务。任务列表支持分页、按状态/负责人筛选。支持列表视图和看板视图切换。

- **任务状态**　待处理 → 进行中 → 已完成 → 已逾期。

**任务指派**

项目经理可将任务指派给施工人员。施工人员在"我的任务"中查看被指派的任务。任务指派后系统记录操作日志。

上传现场施工照片（支持多图上传，最多5张）。

审批通过后自动更新任务完成百分比。

**问题上报**

施工人员可上报施工中遇到的问题。问题类型（质量问题 / 安全隐患 / 设备故障 / 天气影响 / 其他）。

**问题处理**

- 项目经理查看问题列表（支持按类型/严重程度/状态筛选）。
- **问题状态流转**　待处理 → 处理中 → 已解决 → 已关闭。

**甘特图**

以甘特图形式展示项目各阶段及任务的时间安排。不同颜色区分阶段状态（未开始/进行中/已完成/已延期）。展示计划时间与实际时间的对比。

**统计报表**

- **项目进度统计**　各项目完成率排行。
- **任务统计**　已完成/进行中/已逾期任务数量饼图。
- **问题统计**　各类型问题数量统计、严重程度分布。
- **人员工作量统计**　各施工人员任务完成数量柱状图。

顶部导航栏显示未读消息数量角标。

**系统日志（管理员可查看）**

- 记录关键业务操作（新增/修改/删除项目、审批操作等）。
- 日志列表支持按操作类型、操作人、时间范围筛选。
- **日志包含**　操作人、操作类型、操作内容、IP 地址、操作时间。

系统用户统计（总用户数、在线用户数）。

我负责的项目数量及进度概览。

is_deleted — 逻辑删除标志（TINYINT，0=正常，1=删除）。

#### 系统设计

- **构建工具**　Maven（后端）+ Vite（前端）。

请求自上而下穿过各层，返回值再自下而上封装。跨域、登录态校验等横切逻辑放在拦截器 / 中间件中统一处理，避免在每个接口里重复编写。

## 界面截图

[![演示视频 00:24](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/01.jpg)
[![演示视频 00:26](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/02.jpg)

[![演示视频 00:42](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/03.jpg)
[![演示视频 01:20](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/04.jpg)

[![演示视频 01:41](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/05.jpg)
[![演示视频 02:00](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/06.jpg)

[![演示视频 02:51](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-208/10.jpg)

图片来自项目原始截图、演示视频截帧。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-208」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
