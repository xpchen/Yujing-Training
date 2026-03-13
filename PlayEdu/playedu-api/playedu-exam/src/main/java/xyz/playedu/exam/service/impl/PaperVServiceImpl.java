package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import xyz.playedu.exam.domain.PaperV;
import xyz.playedu.exam.mapper.PaperVMapper;
import xyz.playedu.exam.service.PaperVService;

@Service
public class PaperVServiceImpl extends ServiceImpl<PaperVMapper, PaperV> implements PaperVService {}
