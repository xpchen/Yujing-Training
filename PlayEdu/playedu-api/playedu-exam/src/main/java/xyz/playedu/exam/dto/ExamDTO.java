package xyz.playedu.exam.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ExamDTO {
    private String id;
    private String title;
    private String content;
    private Boolean open;
    private String password;
    private Integer state;
    private String ruleId;
    private Boolean timeLimit;
    private Date startTime;
    private Date endTime;
    private Integer subjScore;
    private Integer objScore;
    private Integer totalScore;
    private Integer totalTime;
    private Integer qualifyScore;
}
