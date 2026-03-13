package xyz.playedu.exam.dto;

import lombok.Data;

@Data
public class ExamFilter {
    private String title;
    private Integer state;
    private Integer pageStart;
    private Integer pageSize;
}
