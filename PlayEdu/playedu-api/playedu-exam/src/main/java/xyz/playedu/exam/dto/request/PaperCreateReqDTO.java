package xyz.playedu.exam.dto.request;

import lombok.Data;

@Data
public class PaperCreateReqDTO {
    /** 学员ID，后台可为指定学员创建；学员端用当前登录用户 */
    private Integer userId;
    private String examId;
}
