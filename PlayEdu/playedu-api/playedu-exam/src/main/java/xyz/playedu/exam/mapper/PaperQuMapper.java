package xyz.playedu.exam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import xyz.playedu.exam.domain.PaperQu;
import xyz.playedu.exam.dto.PaperQuDTO;
import xyz.playedu.exam.dto.PaperQuDetailDTO;

import java.util.List;

public interface PaperQuMapper extends BaseMapper<PaperQu> {

    List<PaperQuDTO> listByPaper(@Param("paperId") String paperId);

    int sumObjective(@Param("paperId") String paperId);

    List<PaperQuDetailDTO> listForPaperResult(@Param("paperId") String paperId);
}
