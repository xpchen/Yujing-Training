package xyz.playedu.exam.service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.playedu.exam.domain.QuRepoRef;

import java.util.List;

public interface QuRepoRefService extends IService<QuRepoRef> {

    void saveAll(String quId, Integer quType, List<String> repoIds);

    List<String> listByQu(String quId);

    /** 根据题库ID列表查询题目ID列表（用于题目分页筛选） */
    List<String> listQuIdsByRepoIds(List<String> repoIds);
}
