package xyz.playedu.exam.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("el_paper_rule_repo")
public class PaperRuleRepo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    @TableField("rule_id")
    private String ruleId;

    @TableField("repo_id")
    private String repoId;

    @TableField("radio_count")
    private Integer radioCount;

    @TableField("radio_score")
    private Integer radioScore;

    @TableField("multi_count")
    private Integer multiCount;

    @TableField("multi_score")
    private Integer multiScore;

    @TableField("judge_count")
    private Integer judgeCount;

    @TableField("judge_score")
    private Integer judgeScore;

    @TableField("saq_count")
    private Integer saqCount;

    @TableField("saq_score")
    private Integer saqScore;
}
