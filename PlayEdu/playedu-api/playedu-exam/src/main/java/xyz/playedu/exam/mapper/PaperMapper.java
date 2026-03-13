package xyz.playedu.exam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import xyz.playedu.exam.domain.Paper;
import xyz.playedu.exam.dto.PaperFilter;
import xyz.playedu.exam.dto.PaperPagingRespDTO;

import java.util.List;

public interface PaperMapper extends BaseMapper<Paper> {

    /** 分页查询，从视图 v_el_paper 取 real_name */
    List<PaperPagingRespDTO> paging(@Param("filter") PaperFilter filter);

    Long pagingCount(@Param("filter") PaperFilter filter);
}
