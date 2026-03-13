package xyz.playedu.exam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import xyz.playedu.exam.domain.Exam;
import xyz.playedu.exam.dto.ExamFilter;
import xyz.playedu.exam.dto.ExamRespDTO;

import java.util.List;

public interface ExamMapper extends BaseMapper<Exam> {

    List<ExamRespDTO> paging(@Param("filter") ExamFilter filter);

    Long pagingCount(@Param("filter") ExamFilter filter);

    /** 学员端可参加考试列表 */
    List<ExamRespDTO> listAvailable();
}
