package xyz.playedu.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class PaperQuDetailDTO {
    private String id;
    private String paperId;
    private String quId;
    private Integer quType;
    private Boolean answered;
    private String answer;
    private Integer sort;
    private Integer score;
    private Integer actualScore;
    private Boolean isRight;
    private String content;
    private String image;
    private String video;
    private List<PaperQuAnswerExtDTO> answerList;
}
