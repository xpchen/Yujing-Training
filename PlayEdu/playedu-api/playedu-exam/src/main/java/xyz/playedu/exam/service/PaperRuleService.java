package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.common.types.paginate.PaginationResult;
import xyz.playedu.exam.domain.PaperRule;
import xyz.playedu.exam.dto.PaperRuleDTO;
import xyz.playedu.exam.dto.PaperRuleDetailDTO;

public interface PaperRuleService extends IService<PaperRule> {

    PaginationResult<PaperRuleDTO> paging(int page, int size, String title);

    void save(PaperRuleDetailDTO reqDTO);

    PaperRuleDetailDTO detail(String id);
}
