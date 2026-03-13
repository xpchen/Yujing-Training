package xyz.playedu.exam.dto;

import lombok.Data;

@Data
public class PaperQuAnswerExtDTO {
    private String id;
    private String paperId;
    private String answerId;
    private String quId;
    private Boolean isRight;
    private Boolean checked;
    private Integer sort;
    private String abc;
    private String content;
    private String image;
}
