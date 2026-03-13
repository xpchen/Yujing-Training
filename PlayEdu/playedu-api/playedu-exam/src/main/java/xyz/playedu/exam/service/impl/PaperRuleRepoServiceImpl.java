package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import xyz.playedu.exam.domain.PaperRuleRepo;
import xyz.playedu.exam.dto.PaperRuleRepoDTO;
import xyz.playedu.exam.mapper.PaperRuleRepoMapper;
import xyz.playedu.exam.service.PaperRuleRepoService;

import java.util.ArrayList;
import java.util.List;

@Service
public class PaperRuleRepoServiceImpl extends ServiceImpl<PaperRuleRepoMapper, PaperRuleRepo> implements PaperRuleRepoService {

    @Override
    public List<PaperRuleRepo> listByRule(String ruleId) {
        return lambdaQuery().eq(PaperRuleRepo::getRuleId, ruleId).list();
    }

    @Override
    public void saveAll(String ruleId, List<PaperRuleRepoDTO> repoList) {
        remove(new LambdaQueryWrapper<PaperRuleRepo>().eq(PaperRuleRepo::getRuleId, ruleId));
        if (!CollectionUtils.isEmpty(repoList)) {
            List<PaperRuleRepo> list = new ArrayList<>();
            for (PaperRuleRepoDTO dto : repoList) {
                PaperRuleRepo ref = new PaperRuleRepo();
                BeanUtils.copyProperties(dto, ref);
                ref.setRuleId(ruleId);
                list.add(ref);
            }
            saveBatch(list);
        }
    }
}
