package xyz.playedu.exam.dto;

import lombok.Data;

import java.util.Date;

@Data
public class QuDTO {
    private String id;
    private Integer quType;
    private String content;
    private String image;
    private String video;
    private Date createTime;
    private Date updateTime;
    private String remark;
    private String analysis;
}
