package xyz.playedu.exam.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ExamDetailRespDTO {
    private String id;
    private Integer userId;
    private String examId;
    private String title;
    private Integer totalTime;
    private Date createTime;
    private Integer userTime;
    private Integer totalScore;
    private Integer qualifyScore;
    private Integer objScore;
    private Integer subjScore;
    private Integer userScore;
    private Boolean hasSaq;
    private Integer state;
    private List<PaperQuDTO> radioList;
    private List<PaperQuDTO> multiList;
    /** 全部题目（含单选、多选、判断、简答），按 sort 排序 */
    private List<PaperQuDTO> quList;
}
