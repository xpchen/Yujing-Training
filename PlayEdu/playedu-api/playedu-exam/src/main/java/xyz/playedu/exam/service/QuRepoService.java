package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.common.types.paginate.PaginationResult;
import xyz.playedu.exam.domain.QuRepo;
import xyz.playedu.exam.dto.QuRepoDTO;

public interface QuRepoService extends IService<QuRepo> {

    PaginationResult<QuRepoDTO> paging(int page, int size, String title);
}
