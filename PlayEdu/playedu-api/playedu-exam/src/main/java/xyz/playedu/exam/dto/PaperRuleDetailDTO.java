package xyz.playedu.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class PaperRuleDetailDTO extends PaperRuleDTO {
    /** 规则关联的题库配置列表（单选/多选数量与分值） */
    private List<PaperRuleRepoDTO> repoList;
}
