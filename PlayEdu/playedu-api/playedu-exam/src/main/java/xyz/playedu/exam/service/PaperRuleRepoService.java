package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.exam.domain.PaperRuleRepo;
import xyz.playedu.exam.dto.PaperRuleRepoDTO;

import java.util.List;

public interface PaperRuleRepoService extends IService<PaperRuleRepo> {

    List<PaperRuleRepo> listByRule(String ruleId);

    /** 保存规则下全部题库配置（先删后增） */
    void saveAll(String ruleId, List<PaperRuleRepoDTO> repoList);
}
