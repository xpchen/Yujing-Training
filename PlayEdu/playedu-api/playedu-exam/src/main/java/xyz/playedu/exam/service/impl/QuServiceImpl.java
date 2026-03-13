package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import xyz.playedu.common.types.paginate.PaginationResult;
import xyz.playedu.exam.domain.Qu;
import xyz.playedu.exam.dto.QuAnswerDTO;
import xyz.playedu.exam.dto.QuDTO;
import xyz.playedu.exam.dto.QuDetailDTO;
import xyz.playedu.exam.dto.QuFilter;
import xyz.playedu.exam.mapper.QuMapper;
import xyz.playedu.exam.service.QuAnswerService;
import xyz.playedu.exam.service.QuRepoRefService;
import xyz.playedu.exam.service.QuService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuServiceImpl extends ServiceImpl<QuMapper, Qu> implements QuService {

    @Autowired
    private QuAnswerService quAnswerService;
    @Autowired
    private QuRepoRefService quRepoRefService;

    @Override
    public List<Qu> listByRandom(String repoId, Integer quType, List<String> excludes, Integer size) {
        return getBaseMapper().listByRandom(repoId, quType, excludes, size);
    }

    @Override
    public void save(QuDetailDTO reqDTO) {
        Qu qu = new Qu();
        BeanUtils.copyProperties(reqDTO, qu);
        saveOrUpdate(qu);
        quAnswerService.saveAll(qu.getId(), reqDTO.getAnswerList() != null ? reqDTO.getAnswerList() : new ArrayList<>());
        quRepoRefService.saveAll(qu.getId(), qu.getQuType(), reqDTO.getRepoIds() != null ? reqDTO.getRepoIds() : new ArrayList<>());
    }

    @Override
    public QuDetailDTO detail(String id) {
        Qu qu = getById(id);
        QuDetailDTO dto = new QuDetailDTO();
        if (qu != null) {
            BeanUtils.copyProperties(qu, dto);
            List<QuAnswerDTO> answers = quAnswerService.listAnswerByRandom(id).stream().map(a -> {
                QuAnswerDTO adto = new QuAnswerDTO();
                BeanUtils.copyProperties(a, adto);
                return adto;
            }).collect(Collectors.toList());
            dto.setAnswerList(answers);
            dto.setRepoIds(quRepoRefService.listByQu(id));
        }
        return dto;
    }

    @Override
    public PaginationResult<QuDTO> paging(int page, int size, QuFilter filter) {
        if (filter == null) filter = new QuFilter();
        LambdaQueryWrapper<Qu> wrapper = new LambdaQueryWrapper<>();
        if (filter.getQuType() != null) wrapper.eq(Qu::getQuType, filter.getQuType());
        if (StringUtils.isNotBlank(filter.getContent())) wrapper.like(Qu::getContent, filter.getContent());
        if (!CollectionUtils.isEmpty(filter.getRepoIds())) {
            List<String> quIds = quRepoRefService.listQuIdsByRepoIds(filter.getRepoIds());
            if (quIds.isEmpty()) {
                PaginationResult<QuDTO> empty = new PaginationResult<>();
                empty.setData(new ArrayList<>());
                empty.setTotal(0L);
                return empty;
            }
            wrapper.in(Qu::getId, quIds);
        }
        wrapper.orderByDesc(Qu::getId);
        Page<Qu> p = page(new Page<>(page, size), wrapper);
        List<QuDTO> list = p.getRecords().stream().map(r -> {
            QuDTO dto = new QuDTO();
            BeanUtils.copyProperties(r, dto);
            return dto;
        }).collect(Collectors.toList());
        PaginationResult<QuDTO> result = new PaginationResult<>();
        result.setData(list);
        result.setTotal(p.getTotal());
        return result;
    }
}
