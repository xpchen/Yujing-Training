package xyz.playedu.exam.dto;

import lombok.Data;

import java.util.Date;

@Data
public class QuRepoDTO {
    private String id;
    private String code;
    private String title;
    private String remark;
    private Date createTime;
    private Date updateTime;
}
