package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import xyz.playedu.exam.domain.QuAnswer;
import xyz.playedu.exam.dto.QuAnswerDTO;
import xyz.playedu.exam.mapper.QuAnswerMapper;
import xyz.playedu.exam.service.QuAnswerService;

import java.util.List;

@Service
public class QuAnswerServiceImpl extends ServiceImpl<QuAnswerMapper, QuAnswer> implements QuAnswerService {

    @Override
    public List<QuAnswer> listAnswerByRandom(String quId) {
        return lambdaQuery().eq(QuAnswer::getQuId, quId).last(" ORDER BY RAND() ").list();
    }

    @Override
    public void saveAll(String quId, List<QuAnswerDTO> answerList) {
        remove(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<QuAnswer>().eq(QuAnswer::getQuId, quId));
        if (org.springframework.util.CollectionUtils.isEmpty(answerList)) return;
        List<QuAnswer> list = new java.util.ArrayList<>();
        for (QuAnswerDTO dto : answerList) {
            QuAnswer a = new QuAnswer();
            org.springframework.beans.BeanUtils.copyProperties(dto, a);
            a.setQuId(quId);
            list.add(a);
        }
        saveBatch(list);
    }
}
