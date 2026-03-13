package xyz.playedu.exam.dto;

import lombok.Data;

@Data
public class PaperRuleDTO {
    private String id;
    private String title;
    private Integer subjScore;
    private Integer objScore;
    private Integer totalScore;
    private Integer totalTime;
    private String remark;
    private String code;
    private Integer state;
    private Integer qualifyScore;
}
