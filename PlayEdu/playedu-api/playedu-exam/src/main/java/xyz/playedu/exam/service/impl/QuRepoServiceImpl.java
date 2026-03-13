package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import xyz.playedu.common.types.paginate.PaginationResult;
import xyz.playedu.exam.domain.QuRepo;
import xyz.playedu.exam.dto.QuRepoDTO;
import xyz.playedu.exam.mapper.QuRepoMapper;
import xyz.playedu.exam.service.QuRepoService;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuRepoServiceImpl extends ServiceImpl<QuRepoMapper, QuRepo> implements QuRepoService {

    @Override
    public PaginationResult<QuRepoDTO> paging(int page, int size, String title) {
        LambdaQueryWrapper<QuRepo> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(QuRepo::getTitle, title);
        }
        wrapper.orderByDesc(QuRepo::getId);
        Page<QuRepo> p = page(new Page<>(page, size), wrapper);
        List<QuRepoDTO> list = p.getRecords().stream().map(r -> {
            QuRepoDTO dto = new QuRepoDTO();
            BeanUtils.copyProperties(r, dto);
            return dto;
        }).collect(Collectors.toList());
        PaginationResult<QuRepoDTO> result = new PaginationResult<>();
        result.setData(list);
        result.setTotal(p.getTotal());
        return result;
    }
}
