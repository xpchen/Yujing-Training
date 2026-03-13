package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.common.types.paginate.PaginationResult;
import xyz.playedu.exam.domain.Qu;
import xyz.playedu.exam.dto.QuDetailDTO;
import xyz.playedu.exam.dto.QuDTO;
import xyz.playedu.exam.dto.QuFilter;

import java.util.List;

public interface QuService extends IService<Qu> {

    List<Qu> listByRandom(String repoId, Integer quType, List<String> excludes, Integer size);

    void save(QuDetailDTO reqDTO);

    QuDetailDTO detail(String id);

    PaginationResult<QuDTO> paging(int page, int size, QuFilter filter);
}
