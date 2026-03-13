# playedu-exam 考试模块

考试能力已合并进 PlayEdu，与 PlayEdu 共用用户体系（users.id 为考生 ID）。

## 数据库初始化

在 PlayEdu 使用的 MySQL 库中执行：

```bash
mysql -u your_user -p your_database < playedu-exam/src/main/resources/db/schema-exam.sql
```

或在客户端中执行 `playedu-exam/src/main/resources/db/schema-exam.sql` 中的 SQL。

- 会创建表：el_exam, el_paper, el_paper_rule, el_paper_rule_repo, el_paper_qu, el_paper_qu_answer, el_qu, el_qu_answer, el_qu_repo, el_qu_repo_ref, el_qu_tag, el_qu_tag_ref, el_user_wrong_book
- 会创建视图：v_el_paper（关联 users 表取姓名）
- el_paper.user_id、el_user_wrong_book.user_id 为 INT，对应 PlayEdu 的 users.id

## 模块结构

- `domain`：实体（Exam, Paper, PaperRule, Qu, QuRepo, UserWrongBook 等）
- `mapper`：MyBatis-Plus BaseMapper 接口
- Service、Controller 在阶段二实现

## 阶段二（已完成）

- **Service**：ExamService、PaperService、PaperRuleService、PaperRuleRepoService、QuService、QuAnswerService、PaperQuService、PaperQuAnswerService、PaperVService、UserWrongBookService；userId 统一为 Integer（PlayEdu users.id）
- **Backend**：`/backend/v1/exam/exam`（考试 CRUD、分页）、`/backend/v1/exam/paper`（答卷分页、创建试卷、详情、题目详情、填答案、交卷、成绩）
- **Frontend**：`/api/v1/exam/paper/*`（学员端：我的答卷列表、创建试卷、答题、交卷、查看成绩），使用 FrontendAuthService 获取当前学员 ID

## 阶段三（已完成）

- **组卷规则**：PaperRuleDetailDTO（含 repoList）、PaperRuleService.paging/save/detail、PaperRuleRepoService.saveAll；`/backend/v1/exam/paper-rule`（分页、保存、删除、详情、列表）
- **题库**：QuRepoService.paging、QuRepoDTO；`/backend/v1/exam/qu-repo`（分页、保存、删除、详情、列表）
- **题目**：QuDetailDTO/QuAnswerDTO、QuRepoRefService（saveAll、listByQu、listQuIdsByRepoIds）、QuAnswerService.saveAll、QuService.save/detail/paging；`/backend/v1/exam/qu`（分页、保存、删除、详情）
