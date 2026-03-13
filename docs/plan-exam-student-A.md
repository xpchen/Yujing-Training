# 方案 A：学员端考试功能 — 细化计划

## 一、目标

在 **playedu-pc**（学员端）实现完整考试流程：**考试列表 → 开始/继续考试 → 答题 → 交卷 → 成绩查看**，后端在现有试卷接口基础上新增「可参加考试列表」接口。

---

## 二、现状与依赖

### 2.1 后端（playedu-api）

- **已有接口**（`/api/v1/exam`，需登录）：
  - `GET /paper/index`：答卷分页（支持 `exam_id`、`page`、`size`）
  - `POST /paper/create-paper`：创建试卷（body: `examId`）
  - `GET /paper/paper-detail`：试卷详情（含题目列表，param: `id`）
  - `POST /paper/qu-detail`：题目详情（body: `paperId`, `quId`）
  - `POST /paper/fill-answer`：保存答案（body: `PaperAnswerDTO`）
  - `POST /paper/hand-exam`：交卷（body: `id`）
  - `GET /paper/paper-result`：成绩/答卷结果（param: `id`）
- **缺失**：无「可参加考试列表」接口（按 state=开启、open、时间范围筛选）。
- **数据**：`el_exam` 含 `state`、`open`、`time_limit`、`start_time`、`end_time`、`total_time`、`qualify_score` 等，可供列表与规则展示。

### 2.2 学员端（playedu-pc）

- **技术栈**：React + Vite，路由在 `src/routes/index.tsx`，API 在 `src/api/`。
- **现状**：无 exam 模块（无 exam API、无考试相关路由与页面）。
- **布局**：`WithHeaderWithFooter` 下已有首页、课程、最近学习；需在此布局下增加「考试」入口与页面。

### 2.3 业务约定

- **可参加考试**：`state = 1`（开启）、`open = true`，若 `time_limit = true` 则当前时间在 `start_time`～`end_time` 之间。
- **试卷状态**：`PaperState.ING(0)` 考试中、`WAIT_OPT(1)` 待阅卷、`FINISHED(2)` 已完成；列表可据此显示「去考试 / 继续考试 / 查看成绩」。

---

## 三、后端改动（playedu-api）

### 3.1 新增「可参加考试列表」接口

| 步骤 | 内容 | 说明 |
|------|------|------|
| 1 | **ExamFilter** | 在 `playedu-exam` 的 `ExamFilter` 中增加 `Boolean timeLimit`、`Date now`（或由后端用 `new Date()`），用于 SQL 条件。 |
| 2 | **ExamMapper.xml** | 新增 `listAvailable` 查询：`state = 1`、`open = true`，若 `time_limit = true` 则 `now BETWEEN start_time AND end_time`；按 `start_time` 或 `create_time` 排序；返回字段与 `ExamRespDTO` 一致（至少含 id、title、content、timeLimit、startTime、endTime、totalTime、totalScore、qualifyScore）。 |
| 3 | **ExamMapper.java** | 声明 `List<ExamRespDTO> listAvailable(ExamFilter filter)`。 |
| 4 | **ExamService + Impl** | 新增 `List<ExamRespDTO> listAvailableForFrontend()`：构造 filter（state=1, open=true, timeLimit 不传或由 SQL 用 now），调用 mapper.listAvailable。 |
| 5 | **FrontendExamController** | 新增 `GET /api/v1/exam/list`：鉴权后调用 `examService.listAvailableForFrontend()`，返回 `JsonResponse.data(list)`。 |

**接口规范**：

- **GET** `/api/v1/exam/list`
- **鉴权**：需登录（与现有 `/api/v1/exam/*` 一致）。
- **响应**：`{ data: ExamRespDTO[] }`，无分页（列表数量可控时可先不分页，后续可加 page/size）。

---

## 四、学员端改动（playedu-pc）

### 4.1 API 层

| 步骤 | 内容 | 说明 |
|------|------|------|
| 1 | **src/api/exam.ts** | 新建：`listExams()` 调 `GET /api/v1/exam/list`；`paperIndex(params)`、`createPaper(examId)`、`paperDetail(id)`、`quDetail(paperId, quId)`、`fillAnswer(body)`、`handExam(paperId)`、`paperResult(id)` 对应现有后端接口。 |
| 2 | **src/api/index.ts** | 导出 `exam`。 |

### 4.2 路由与菜单

| 步骤 | 内容 | 说明 |
|------|------|------|
| 1 | **路由** | 在 `WithHeaderWithFooter` 下增加：`/exam` 考试列表、`/exam/paper/:paperId` 答题页（含交卷）、`/exam/result/:paperId` 成绩页。 |
| 2 | **导航** | 在首页或顶部导航中增加「考试」入口（与课程、最近学习同级），链接到 `/exam`。 |

### 4.3 页面与流程

| 步骤 | 页面/功能 | 说明 |
|------|-----------|------|
| 1 | **考试列表页** `/exam` | 调用 `exam.listExams()` 展示可参加考试；每条显示：标题、时间范围（若有）、总分/及格分、考试时长；根据 `paper/index?exam_id=xx` 判断该用户是否已有答卷及状态（ING/WAIT_OPT/FINISHED），展示「去考试」「继续考试」「查看成绩」按钮；「去考试」未创建试卷时先调 `createPaper(examId)` 再跳转答题页。 |
| 2 | **答题页** `/exam/paper/:paperId` | 调 `paperDetail(paperId)` 获取试卷信息与题目列表；展示倒计时（基于 `total_time` 或 end_time）；题目区：单选/多选/判断用选项，简答用文本框；可左侧题号导航、右侧答题卡；保存答案：选择题/判断题用 `fillAnswer({ paperId, quId, answers })`，简答用 `fillAnswer({ paperId, quId, answer })`；交卷按钮调 `handExam(paperId)`，确认后跳转成绩页。 |
| 3 | **成绩页** `/exam/result/:paperId` | 调 `paperResult(paperId)` 展示总分、及格分、是否及格、客观/主观得分（若有）；可展示每题正误与得分（按现有 DTO 结构）；提供「返回考试列表」链接。 |

### 4.4 交互与边界

- **登录**：所有 exam 接口需登录，未登录时跳转登录页（与现有 PrivateRoute 一致）。
- **权限**：仅能查看/操作自己的试卷（后端已校验 paper 的 userId）。
- **时间**：答题页若有时限，交卷时后端会按规则处理；前端尽量在到时后自动交卷（可选增强）。
- **重复进入**：同一考试可只允许一张进行中试卷，由「创建试卷」与 `paper/index` 状态决定；列表只展示「继续考试」或「查看成绩」避免重复创建。

---

## 五、实施顺序建议

1. **后端**：ExamFilter + ExamMapper(listAvailable) + ExamService.listAvailableForFrontend + FrontendExamController GET `/api/v1/exam/list`，联调返回可参加列表。
2. **前端 API + 路由**：`src/api/exam.ts`、路由与导航「考试」入口。
3. **考试列表页**：列表 + 根据 paper/index 显示状态 + 去考试/继续/查看成绩。
4. **答题页**：试卷详情、题目展示、保存答案、交卷、跳转成绩。
5. **成绩页**：展示成绩与错题/得分，返回列表。
6. **可选**：倒计时到时自动交卷、考试列表分页、密码考试（若后端支持）。

---

## 六、验收要点

- 学员登录后可在「考试」看到所有可参加的考试，且状态正确（未考/考试中/待阅卷/已完成）。
- 点击「去考试」或「继续考试」能进入答题页，保存答案后交卷可跳转成绩页。
- 成绩页正确显示总分、及格情况与题目得分。
- 仅能访问自己的试卷，未登录访问 exam 相关接口/页面会跳转登录。

---

## 七、涉及文件清单（便于实现时对照）

**后端**

- `playedu-exam`：`dto/ExamFilter.java`、`mapper/ExamMapper.java`、`resources/mapper/ExamMapper.xml`、`service/ExamService.java`、`service/impl/ExamServiceImpl.java`
- `playedu-api`：`controller/frontend/exam/FrontendExamController.java`（需注入 ExamService）

**学员端**

- `playedu-pc`：`src/api/exam.ts`、`src/api/index.ts`、`src/routes/index.tsx`、导航组件（如 header 或首页链接）、`src/pages/exam/list.tsx`、`src/pages/exam/paper.tsx`、`src/pages/exam/result.tsx`（及对应样式）

---

本计划可直接作为开发任务拆分与排期的依据；实现时按「五、实施顺序建议」逐步完成即可。

---

**后续计划**：方案 A 收尾（倒计时自动交卷、分页、密码考试）及下一阶段方向见 [下一段计划](plan-next.md)。
