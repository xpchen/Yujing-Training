package xyz.playedu.exam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import xyz.playedu.exam.domain.PaperQuAnswer;
import xyz.playedu.exam.dto.PaperQuAnswerExtDTO;

import java.util.List;

public interface PaperQuAnswerMapper extends BaseMapper<PaperQuAnswer> {

    List<PaperQuAnswerExtDTO> listForExam(@Param("paperId") String paperId, @Param("quId") String quId);
}
