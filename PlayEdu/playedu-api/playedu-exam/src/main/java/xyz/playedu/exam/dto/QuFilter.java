package xyz.playedu.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuFilter {
    private Integer quType;
    private String content;
    private List<String> repoIds;
    private Integer pageStart;
    private Integer pageSize;
}
