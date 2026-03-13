package xyz.playedu.exam.dto;

import lombok.Data;

@Data
public class PaperFilter {
    private String examId;
    /** 学员ID，后台可选；学员端必填为当前用户 */
    private Integer userId;
    private Integer pageStart;
    private Integer pageSize;
}
