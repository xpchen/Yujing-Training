package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import xyz.playedu.common.types.paginate.PaginationResult;
import xyz.playedu.exam.domain.PaperRule;
import xyz.playedu.exam.domain.PaperRuleRepo;
import xyz.playedu.exam.dto.PaperRuleDTO;
import xyz.playedu.exam.dto.PaperRuleDetailDTO;
import xyz.playedu.exam.dto.PaperRuleRepoDTO;
import xyz.playedu.exam.mapper.PaperRuleMapper;
import xyz.playedu.exam.service.PaperRuleRepoService;
import xyz.playedu.exam.service.PaperRuleService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaperRuleServiceImpl extends ServiceImpl<PaperRuleMapper, PaperRule> implements PaperRuleService {

    @Autowired
    private PaperRuleRepoService paperRuleRepoService;

    @Override
    public PaginationResult<PaperRuleDTO> paging(int page, int size, String title) {
        LambdaQueryWrapper<PaperRule> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(PaperRule::getTitle, title);
        }
        wrapper.orderByDesc(PaperRule::getId);
        Page<PaperRule> p = page(new Page<>(page, size), wrapper);
        List<PaperRuleDTO> list = p.getRecords().stream().map(r -> {
            PaperRuleDTO dto = new PaperRuleDTO();
            BeanUtils.copyProperties(r, dto);
            return dto;
        }).collect(Collectors.toList());
        PaginationResult<PaperRuleDTO> result = new PaginationResult<>();
        result.setData(list);
        result.setTotal(p.getTotal());
        return result;
    }

    @Override
    public void save(PaperRuleDetailDTO reqDTO) {
        PaperRule rule = new PaperRule();
        BeanUtils.copyProperties(reqDTO, rule);
        saveOrUpdate(rule);
        paperRuleRepoService.saveAll(rule.getId(), reqDTO.getRepoList() != null ? reqDTO.getRepoList() : new ArrayList<>());
    }

    @Override
    public PaperRuleDetailDTO detail(String id) {
        PaperRule rule = getById(id);
        PaperRuleDetailDTO dto = new PaperRuleDetailDTO();
        if (rule != null) {
            BeanUtils.copyProperties(rule, dto);
            List<PaperRuleRepo> repos = paperRuleRepoService.listByRule(id);
            List<PaperRuleRepoDTO> repoList = repos.stream().map(r -> {
                PaperRuleRepoDTO rdto = new PaperRuleRepoDTO();
                BeanUtils.copyProperties(r, rdto);
                return rdto;
            }).collect(Collectors.toList());
            dto.setRepoList(repoList);
        }
        return dto;
    }
}
