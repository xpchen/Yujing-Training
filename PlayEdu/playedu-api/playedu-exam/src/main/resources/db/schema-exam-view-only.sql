-- 在 PlayEdu 首次启动（MigrationCheck 已创建 users 表）后执行
-- 创建视图：答卷与用户姓名
USE playedu;
DROP VIEW IF EXISTS `v_el_paper`;
CREATE VIEW `v_el_paper` AS
SELECT
  pp.id, pp.user_id, pp.exam_id, pp.title, pp.total_time, pp.user_time,
  pp.total_score, pp.qualify_score, pp.obj_score, pp.subj_score, pp.user_score,
  pp.has_saq, pp.state, pp.create_time, pp.update_time,
  u.name AS real_name,
  u.email AS user_name
FROM el_paper pp
LEFT JOIN users u ON pp.user_id = u.id;
