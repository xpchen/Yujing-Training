package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.exam.domain.QuAnswer;
import xyz.playedu.exam.dto.QuAnswerDTO;

import java.util.List;

public interface QuAnswerService extends IService<QuAnswer> {

    List<QuAnswer> listAnswerByRandom(String quId);

    void saveAll(String quId, List<QuAnswerDTO> answerList);
}
