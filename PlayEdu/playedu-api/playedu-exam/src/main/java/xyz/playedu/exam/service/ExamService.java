package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.exam.domain.Exam;
import xyz.playedu.exam.dto.ExamDTO;
import xyz.playedu.exam.dto.ExamFilter;
import xyz.playedu.exam.dto.ExamRespDTO;
import xyz.playedu.common.types.paginate.PaginationResult;

import java.util.List;

public interface ExamService extends IService<Exam> {

    void save(ExamDTO reqDTO);

    PaginationResult<ExamRespDTO> paging(int page, int size, ExamFilter filter);

    /** 学员端可参加考试列表（state=1、open=true、在时间范围内） */
    List<ExamRespDTO> listAvailableForFrontend();
}
