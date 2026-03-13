package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import xyz.playedu.exam.domain.PaperQu;
import xyz.playedu.exam.dto.PaperQuDTO;
import xyz.playedu.exam.dto.PaperQuDetailDTO;
import xyz.playedu.exam.mapper.PaperQuMapper;
import xyz.playedu.exam.service.PaperQuService;

import java.util.List;

@Service
public class PaperQuServiceImpl extends ServiceImpl<PaperQuMapper, PaperQu> implements PaperQuService {

    @Override
    public List<PaperQuDTO> listByPaper(String paperId) {
        return getBaseMapper().listByPaper(paperId);
    }

    @Override
    public PaperQu findByKey(String paperId, String quId) {
        return getOne(new LambdaQueryWrapper<PaperQu>().eq(PaperQu::getPaperId, paperId).eq(PaperQu::getQuId, quId));
    }

    @Override
    public void updateByKey(PaperQu qu) {
        lambdaUpdate()
                .eq(PaperQu::getPaperId, qu.getPaperId())
                .eq(PaperQu::getQuId, qu.getQuId())
                .set(PaperQu::getAnswered, qu.getAnswered())
                .set(PaperQu::getAnswer, qu.getAnswer())
                .set(PaperQu::getIsRight, qu.getIsRight())
                .update();
    }

    @Override
    public int sumObjective(String paperId) {
        return getBaseMapper().sumObjective(paperId);
    }

    @Override
    public List<PaperQuDetailDTO> listForPaperResult(String paperId) {
        return getBaseMapper().listForPaperResult(paperId);
    }
}
