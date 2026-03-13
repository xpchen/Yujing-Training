package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import xyz.playedu.exam.domain.QuRepoRef;
import xyz.playedu.exam.mapper.QuRepoRefMapper;
import xyz.playedu.exam.service.QuRepoRefService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuRepoRefServiceImpl extends ServiceImpl<QuRepoRefMapper, QuRepoRef> implements QuRepoRefService {

    @Override
    public void saveAll(String quId, Integer quType, List<String> repoIds) {
        remove(new LambdaQueryWrapper<QuRepoRef>().eq(QuRepoRef::getQuId, quId));
        if (!CollectionUtils.isEmpty(repoIds)) {
            List<QuRepoRef> list = new ArrayList<>();
            for (String repoId : repoIds) {
                QuRepoRef ref = new QuRepoRef();
                ref.setQuId(quId);
                ref.setRepoId(repoId);
                ref.setQuType(quType);
                list.add(ref);
            }
            saveBatch(list);
        }
    }

    @Override
    public List<String> listByQu(String quId) {
        return lambdaQuery().eq(QuRepoRef::getQuId, quId)
                .list().stream().map(QuRepoRef::getRepoId).collect(Collectors.toList());
    }

    @Override
    public List<String> listQuIdsByRepoIds(List<String> repoIds) {
        if (CollectionUtils.isEmpty(repoIds)) return new ArrayList<>();
        return lambdaQuery().in(QuRepoRef::getRepoId, repoIds)
                .list().stream().map(QuRepoRef::getQuId).distinct().collect(Collectors.toList());
    }
}
