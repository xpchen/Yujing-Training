package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.common.types.paginate.PaginationResult;
import xyz.playedu.exam.domain.Paper;
import xyz.playedu.exam.dto.*;
import xyz.playedu.exam.dto.request.PaperAnswerDTO;

public interface PaperService extends IService<Paper> {

    /** 为学员创建试卷，userId 为 PlayEdu users.id */
    String createPaper(Integer userId, String examId);

    ExamDetailRespDTO paperDetail(String paperId);

    ExamResultRespDTO paperResult(String paperId);

    PaperQuDetailDTO findQuDetail(String paperId, String quId);

    void fillAnswer(PaperAnswerDTO reqDTO);

    void handExam(String paperId);

    PaginationResult<PaperPagingRespDTO> paging(int page, int size, PaperFilter filter);
}
