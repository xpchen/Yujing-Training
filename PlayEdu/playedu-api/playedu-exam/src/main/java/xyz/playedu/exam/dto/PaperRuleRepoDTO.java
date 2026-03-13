package xyz.playedu.exam.dto;

import lombok.Data;

@Data
public class PaperRuleRepoDTO {
    private String id;
    private String ruleId;
    private String repoId;
    private Integer radioCount;
    private Integer radioScore;
    private Integer multiCount;
    private Integer multiScore;
    private Integer judgeCount;
    private Integer judgeScore;
    private Integer saqCount;
    private Integer saqScore;
}
