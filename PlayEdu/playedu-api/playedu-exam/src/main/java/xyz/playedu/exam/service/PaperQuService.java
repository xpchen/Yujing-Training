package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.exam.domain.PaperQu;
import xyz.playedu.exam.dto.PaperQuDTO;
import xyz.playedu.exam.dto.PaperQuDetailDTO;

import java.util.List;

public interface PaperQuService extends IService<PaperQu> {

    List<PaperQuDTO> listByPaper(String paperId);

    PaperQu findByKey(String paperId, String quId);

    void updateByKey(PaperQu qu);

    int sumObjective(String paperId);

    List<PaperQuDetailDTO> listForPaperResult(String paperId);
}
