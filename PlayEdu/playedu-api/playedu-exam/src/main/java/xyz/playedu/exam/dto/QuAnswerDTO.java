package xyz.playedu.exam.dto;

import lombok.Data;

@Data
public class QuAnswerDTO {
    private String id;
    private String quId;
    private Boolean isRight;
    private String content;
    private String image;
    private String analysis;
}
