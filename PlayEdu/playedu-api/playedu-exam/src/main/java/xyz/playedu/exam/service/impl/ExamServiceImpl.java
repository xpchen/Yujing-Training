package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import xyz.playedu.common.types.paginate.PaginationResult;
import xyz.playedu.exam.domain.Exam;
import xyz.playedu.exam.dto.ExamDTO;
import xyz.playedu.exam.dto.ExamFilter;
import xyz.playedu.exam.dto.ExamRespDTO;
import xyz.playedu.exam.mapper.ExamMapper;
import xyz.playedu.exam.service.ExamService;
import xyz.playedu.exam.domain.PaperRule;
import xyz.playedu.exam.service.PaperRuleService;

import java.util.List;

@Service
public class ExamServiceImpl extends ServiceImpl<ExamMapper, Exam> implements ExamService {

    @Autowired
    private PaperRuleService paperRuleService;

    @Override
    public void save(ExamDTO reqDTO) {
        Exam entity = new Exam();
        BeanUtils.copyProperties(reqDTO, entity);
        if (StringUtils.isBlank(reqDTO.getId())) {
            PaperRule rule = paperRuleService.getById(reqDTO.getRuleId());
            if (rule == null) {
                throw new RuntimeException("考试规则不存在！");
            }
            entity.setObjScore(rule.getObjScore());
            entity.setSubjScore(rule.getSubjScore());
            entity.setTotalScore(rule.getTotalScore());
            entity.setTotalTime(rule.getTotalTime());
            entity.setQualifyScore(rule.getQualifyScore());
        }
        saveOrUpdate(entity);
    }

    @Override
    public PaginationResult<ExamRespDTO> paging(int page, int size, ExamFilter filter) {
        if (filter == null) {
            filter = new ExamFilter();
        }
        filter.setPageStart((page - 1) * size);
        filter.setPageSize(size);
        PaginationResult<ExamRespDTO> result = new PaginationResult<>();
        result.setData(getBaseMapper().paging(filter));
        result.setTotal(getBaseMapper().pagingCount(filter));
        return result;
    }

    @Override
    public List<ExamRespDTO> listAvailableForFrontend() {
        return getBaseMapper().listAvailable();
    }

}
