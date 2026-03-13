-- PlayEdu 考试模块表结构（源自 yf-exam-lite，user_id 改为 INT 对应 users.id）
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- el_exam
DROP TABLE IF EXISTS `el_exam`;
CREATE TABLE `el_exam` (
  `id` varchar(64) NOT NULL COMMENT 'ID',
  `title` varchar(255) NOT NULL COMMENT '考试名称',
  `content` varchar(255) NOT NULL DEFAULT '' COMMENT '考试描述',
  `open` tinyint(3) NOT NULL DEFAULT 1 COMMENT '是否公开',
  `password` varchar(255) NOT NULL DEFAULT '' COMMENT '口令密码',
  `state` int(11) NOT NULL DEFAULT 1 COMMENT '状态',
  `rule_id` varchar(64) NOT NULL DEFAULT '' COMMENT '考试规则ID',
  `time_limit` tinyint(3) NOT NULL DEFAULT 0 COMMENT '是否限时',
  `start_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
  `end_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '结束时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `subj_score` int(11) NOT NULL DEFAULT 0 COMMENT '主观题分数',
  `obj_score` int(11) NOT NULL DEFAULT 0 COMMENT '客观题分数',
  `total_score` int(11) NOT NULL DEFAULT 0 COMMENT '总分数',
  `total_time` int(11) NOT NULL DEFAULT 0 COMMENT '总时长(分钟)',
  `qualify_score` int(11) NOT NULL DEFAULT 0 COMMENT '及格分数',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试';

-- el_paper（user_id 对应 PlayEdu users.id）
DROP TABLE IF EXISTS `el_paper`;
CREATE TABLE `el_paper` (
  `id` varchar(64) NOT NULL COMMENT '试卷ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID(对应users.id)',
  `exam_id` varchar(64) NOT NULL COMMENT '考试ID',
  `title` varchar(255) NOT NULL DEFAULT '' COMMENT '考试标题',
  `total_time` int(11) NOT NULL DEFAULT 0 COMMENT '考试时长(分钟)',
  `user_time` int(11) NOT NULL DEFAULT 0 COMMENT '用户答题时长',
  `total_score` int(11) NOT NULL DEFAULT 0 COMMENT '试卷总分',
  `qualify_score` int(11) NOT NULL DEFAULT 0 COMMENT '及格分',
  `obj_score` int(11) NOT NULL DEFAULT 0 COMMENT '客观分',
  `subj_score` int(11) NOT NULL DEFAULT 0 COMMENT '主观分',
  `user_score` int(11) NOT NULL DEFAULT 0 COMMENT '用户得分',
  `has_saq` tinyint(3) NOT NULL DEFAULT 0 COMMENT '是否包含简答题',
  `state` int(11) NOT NULL DEFAULT 1 COMMENT '试卷状态',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_exam_id` (`exam_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答卷';

-- el_paper_rule
DROP TABLE IF EXISTS `el_paper_rule`;
CREATE TABLE `el_paper_rule` (
  `id` varchar(64) NOT NULL COMMENT '规则ID',
  `title` varchar(255) NOT NULL DEFAULT '' COMMENT '规则名称',
  `subj_score` int(11) NOT NULL DEFAULT 0 COMMENT '主观题分数',
  `obj_score` int(11) NOT NULL DEFAULT 0 COMMENT '客观题分数',
  `total_score` int(11) NOT NULL DEFAULT 0 COMMENT '总分',
  `total_time` int(11) NOT NULL DEFAULT 0 COMMENT '时长(分钟)',
  `remark` varchar(255) NOT NULL DEFAULT '' COMMENT '备注',
  `code` varchar(64) NOT NULL DEFAULT '' COMMENT '规则编号',
  `state` int(11) NOT NULL DEFAULT 0 COMMENT '状态',
  `qualify_score` int(11) NOT NULL DEFAULT 0 COMMENT '合格分数线',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组卷规则';

-- el_paper_rule_repo
DROP TABLE IF EXISTS `el_paper_rule_repo`;
CREATE TABLE `el_paper_rule_repo` (
  `id` varchar(64) NOT NULL COMMENT 'ID',
  `rule_id` varchar(64) NOT NULL COMMENT '规则ID',
  `repo_id` varchar(64) NOT NULL COMMENT '题库ID',
  `radio_count` int(11) NOT NULL DEFAULT 0,
  `radio_score` int(11) NOT NULL DEFAULT 0,
  `multi_count` int(11) NOT NULL DEFAULT 0,
  `multi_score` int(11) NOT NULL DEFAULT 0,
  `judge_count` int(11) NOT NULL DEFAULT 0,
  `judge_score` int(11) NOT NULL DEFAULT 0,
  `saq_count` int(11) NOT NULL DEFAULT 0,
  `saq_score` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='规则-题库';

-- el_paper_qu
DROP TABLE IF EXISTS `el_paper_qu`;
CREATE TABLE `el_paper_qu` (
  `id` varchar(64) NOT NULL COMMENT 'ID',
  `paper_id` varchar(64) NOT NULL COMMENT '试卷ID',
  `qu_id` varchar(64) NOT NULL COMMENT '题目ID',
  `qu_type` int(11) NOT NULL COMMENT '题目类型',
  `answered` tinyint(3) NOT NULL DEFAULT 0 COMMENT '是否已答',
  `answer` varchar(5000) NOT NULL DEFAULT '' COMMENT '主观答案',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '问题排序',
  `score` int(11) NOT NULL DEFAULT 0 COMMENT '单题分值',
  `actual_score` int(11) NOT NULL DEFAULT 0 COMMENT '实际得分(主观题)',
  `is_right` tinyint(3) NOT NULL DEFAULT 0 COMMENT '是否答对',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_paper_id` (`paper_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答卷题目';

-- el_paper_qu_answer
DROP TABLE IF EXISTS `el_paper_qu_answer`;
CREATE TABLE `el_paper_qu_answer` (
  `id` varchar(64) NOT NULL COMMENT 'ID',
  `paper_id` varchar(64) NOT NULL COMMENT '试卷ID',
  `answer_id` varchar(64) NOT NULL COMMENT '回答项ID',
  `qu_id` varchar(64) NOT NULL COMMENT '题目ID',
  `is_right` tinyint(3) NOT NULL DEFAULT 0 COMMENT '是否正确项',
  `checked` tinyint(3) NOT NULL DEFAULT 0 COMMENT '是否选中',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `abc` varchar(64) NOT NULL DEFAULT '' COMMENT '选项标签',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答卷题目选项';

-- el_qu
DROP TABLE IF EXISTS `el_qu`;
CREATE TABLE `el_qu` (
  `id` varchar(64) NOT NULL COMMENT '题目ID',
  `qu_type` int(11) NOT NULL COMMENT '题目类型',
  `content` text NOT NULL COMMENT '题目内容',
  `image` varchar(500) NOT NULL DEFAULT '',
  `video` varchar(500) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(255) NOT NULL DEFAULT '',
  `analysis` text COMMENT '整题解析',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目';

-- el_qu_answer
DROP TABLE IF EXISTS `el_qu_answer`;
CREATE TABLE `el_qu_answer` (
  `id` varchar(64) NOT NULL COMMENT '答案ID',
  `qu_id` varchar(64) NOT NULL COMMENT '问题ID',
  `is_right` tinyint(3) NOT NULL DEFAULT 0 COMMENT '是否正确',
  `content` varchar(5000) NOT NULL DEFAULT '' COMMENT '答案内容',
  `image` varchar(500) NOT NULL DEFAULT '',
  `analysis` varchar(5000) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_qu_id` (`qu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目选项';

-- el_qu_repo
DROP TABLE IF EXISTS `el_qu_repo`;
CREATE TABLE `el_qu_repo` (
  `id` varchar(64) NOT NULL COMMENT '题库ID',
  `code` varchar(255) NOT NULL DEFAULT '' COMMENT '题库编号',
  `title` varchar(255) NOT NULL COMMENT '题库名称',
  `remark` varchar(255) NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库';

-- el_qu_repo_ref
DROP TABLE IF EXISTS `el_qu_repo_ref`;
CREATE TABLE `el_qu_repo_ref` (
  `id` varchar(64) NOT NULL,
  `qu_id` varchar(64) NOT NULL COMMENT '试题ID',
  `repo_id` varchar(64) NOT NULL COMMENT '归属题库ID',
  `qu_type` int(11) NOT NULL DEFAULT 0 COMMENT '题目类型',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_repo_id` (`repo_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试题-题库';

-- el_qu_tag
DROP TABLE IF EXISTS `el_qu_tag`;
CREATE TABLE `el_qu_tag` (
  `id` varchar(64) NOT NULL COMMENT 'ID',
  `tag_type` int(11) DEFAULT 0 COMMENT '标签类型',
  `tag_name` varchar(255) NOT NULL DEFAULT '' COMMENT '标签名称',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目标签';

-- el_qu_tag_ref
DROP TABLE IF EXISTS `el_qu_tag_ref`;
CREATE TABLE `el_qu_tag_ref` (
  `id` varchar(64) NOT NULL COMMENT 'ID',
  `qu_id` varchar(64) NOT NULL COMMENT '题目ID',
  `tag_id` varchar(64) NOT NULL COMMENT '标签ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目-标签';

-- el_user_wrong_book（user_id 对应 PlayEdu users.id）
DROP TABLE IF EXISTS `el_user_wrong_book`;
CREATE TABLE `el_user_wrong_book` (
  `id` varchar(64) NOT NULL COMMENT 'ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID(对应users.id)',
  `qu_id` varchar(64) NOT NULL COMMENT '题目ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `wrong_count` int(11) NOT NULL DEFAULT 0 COMMENT '错误次数',
  `title` varchar(255) NOT NULL DEFAULT '' COMMENT '题目标题',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '错题序号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='错题本';

-- 视图：答卷与用户姓名（关联 PlayEdu users 表）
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

SET FOREIGN_KEY_CHECKS = 1;
