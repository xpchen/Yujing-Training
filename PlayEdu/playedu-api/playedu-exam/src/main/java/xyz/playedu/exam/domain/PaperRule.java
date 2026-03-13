package xyz.playedu.exam.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("el_paper_rule")
public class PaperRule implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    private String title;

    @TableField("subj_score")
    private Integer subjScore;

    @TableField("obj_score")
    private Integer objScore;

    @TableField("total_score")
    private Integer totalScore;

    @TableField("total_time")
    private Integer totalTime;

    private String remark;
    private String code;
    private Integer state;

    @TableField("qualify_score")
    private Integer qualifyScore;
}
