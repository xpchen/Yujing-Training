package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import xyz.playedu.exam.domain.PaperQuAnswer;
import xyz.playedu.exam.dto.PaperQuAnswerExtDTO;
import xyz.playedu.exam.mapper.PaperQuAnswerMapper;
import xyz.playedu.exam.service.PaperQuAnswerService;

import java.util.List;

@Service
public class PaperQuAnswerServiceImpl extends ServiceImpl<PaperQuAnswerMapper, PaperQuAnswer> implements PaperQuAnswerService {

    @Override
    public List<PaperQuAnswerExtDTO> listForExam(String paperId, String quId) {
        return getBaseMapper().listForExam(paperId, quId);
    }

    @Override
    public List<PaperQuAnswer> listForFill(String paperId, String quId) {
        return lambdaQuery().eq(PaperQuAnswer::getPaperId, paperId).eq(PaperQuAnswer::getQuId, quId).list();
    }
}
