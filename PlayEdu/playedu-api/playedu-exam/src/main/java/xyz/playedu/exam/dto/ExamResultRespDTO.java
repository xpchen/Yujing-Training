package xyz.playedu.exam.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ExamResultRespDTO {
    private String id;
    private Integer userId;
    private String examId;
    private String title;
    private Integer totalTime;
    private Integer userTime;
    private Integer totalScore;
    private Integer qualifyScore;
    private Integer objScore;
    private Integer subjScore;
    private Integer userScore;
    private Boolean hasSaq;
    private Integer state;
    private Date createTime;
    private Date updateTime;
    private List<PaperQuDetailDTO> quList;
}
