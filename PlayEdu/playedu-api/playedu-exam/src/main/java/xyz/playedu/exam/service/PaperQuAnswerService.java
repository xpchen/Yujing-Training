package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.exam.domain.PaperQuAnswer;
import xyz.playedu.exam.dto.PaperQuAnswerExtDTO;

import java.util.List;

public interface PaperQuAnswerService extends IService<PaperQuAnswer> {

    List<PaperQuAnswerExtDTO> listForExam(String paperId, String quId);

    List<PaperQuAnswer> listForFill(String paperId, String quId);
}
