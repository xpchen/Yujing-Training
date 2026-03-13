package xyz.playedu.exam.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("el_exam")
public class Exam implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    private String title;
    private String content;
    private Boolean open;
    private String password;
    private Integer state;

    @TableField("rule_id")
    private String ruleId;

    @TableField("time_limit")
    private Boolean timeLimit;

    @TableField("start_time")
    private Date startTime;

    @TableField("end_time")
    private Date endTime;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @TableField("subj_score")
    private Integer subjScore;

    @TableField("obj_score")
    private Integer objScore;

    @TableField("total_score")
    private Integer totalScore;

    @TableField("total_time")
    private Integer totalTime;

    @TableField("qualify_score")
    private Integer qualifyScore;
}
