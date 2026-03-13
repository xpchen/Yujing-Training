package xyz.playedu.exam.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import xyz.playedu.common.types.paginate.PaginationResult;
import xyz.playedu.exam.domain.*;
import xyz.playedu.exam.dto.*;
import xyz.playedu.exam.dto.request.PaperAnswerDTO;
import xyz.playedu.exam.enums.PaperState;
import xyz.playedu.exam.enums.QuType;
import xyz.playedu.exam.mapper.PaperMapper;
import xyz.playedu.exam.service.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class PaperServiceImpl extends ServiceImpl<PaperMapper, Paper> implements PaperService {

    private static final List<String> ABC = Arrays.asList("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z");

    @Autowired
    private ExamService examService;
    @Autowired
    private PaperRuleService paperRuleService;
    @Autowired
    private PaperRuleRepoService paperRuleRepoService;
    @Autowired
    private QuService quService;
    @Autowired
    private QuAnswerService quAnswerService;
    @Autowired
    private PaperQuService paperQuService;
    @Autowired
    private PaperQuAnswerService paperQuAnswerService;
    @Autowired
    private UserWrongBookService userWrongBookService;

    @Override
    public String createPaper(Integer userId, String examId) {
        Exam exam = examService.getById(examId);
        if (exam == null) {
            throw new RuntimeException("考试不存在！");
        }
        PaperRule rule = paperRuleService.getById(exam.getRuleId());
        if (rule == null) {
            throw new RuntimeException("考试规则不存在，请联系管理员！");
        }
        List<PaperQu> quList = generateQuListByRule(rule);
        if (CollectionUtils.isEmpty(quList)) {
            throw new RuntimeException("规则不正确，无对应的考题！");
        }
        return savePaper(userId, examId, rule, quList);
    }

    @Override
    public ExamDetailRespDTO paperDetail(String paperId) {
        ExamDetailRespDTO respDTO = new ExamDetailRespDTO();
        Paper paper = getById(paperId);
        if (paper == null) return respDTO;
        BeanUtils.copyProperties(paper, respDTO);
        List<PaperQuDTO> list = paperQuService.listByPaper(paperId);
        List<PaperQuDTO> radioList = new ArrayList<>();
        List<PaperQuDTO> multiList = new ArrayList<>();
        for (PaperQuDTO item : list) {
            if (QuType.RADIO == item.getQuType()) radioList.add(item);
            if (QuType.MULTI == item.getQuType()) multiList.add(item);
        }
        respDTO.setRadioList(radioList);
        respDTO.setMultiList(multiList);
        respDTO.setQuList(list);
        return respDTO;
    }

    @Override
    public ExamResultRespDTO paperResult(String paperId) {
        ExamResultRespDTO respDTO = new ExamResultRespDTO();
        Paper paper = getById(paperId);
        if (paper != null) {
            BeanUtils.copyProperties(paper, respDTO);
        }
        respDTO.setQuList(paperQuService.listForPaperResult(paperId));
        return respDTO;
    }

    @Override
    public PaperQuDetailDTO findQuDetail(String paperId, String quId) {
        PaperQuDetailDTO respDTO = new PaperQuDetailDTO();
        Qu qu = quService.getById(quId);
        if (qu == null) return respDTO;
        PaperQu paperQu = paperQuService.findByKey(paperId, quId);
        if (paperQu != null) BeanUtils.copyProperties(paperQu, respDTO);
        respDTO.setContent(qu.getContent());
        respDTO.setImage(qu.getImage());
        respDTO.setVideo(qu.getVideo());
        respDTO.setAnswerList(paperQuAnswerService.listForExam(paperId, quId));
        return respDTO;
    }

    @Override
    public void fillAnswer(PaperAnswerDTO reqDTO) {
        if ((reqDTO.getAnswers() == null || reqDTO.getAnswers().isEmpty()) && (reqDTO.getAnswer() == null || reqDTO.getAnswer().isBlank())) {
            return;
        }
        List<PaperQuAnswer> list = paperQuAnswerService.listForFill(reqDTO.getPaperId(), reqDTO.getQuId());
        boolean right = true;
        for (PaperQuAnswer item : list) {
            boolean checked = reqDTO.getAnswers() != null && reqDTO.getAnswers().contains(item.getId());
            item.setChecked(checked);
            if (Boolean.TRUE.equals(item.getIsRight()) != checked) right = false;
            paperQuAnswerService.updateById(item);
        }
        PaperQu qu = new PaperQu();
        qu.setPaperId(reqDTO.getPaperId());
        qu.setQuId(reqDTO.getQuId());
        qu.setAnswered(true);
        qu.setAnswer(reqDTO.getAnswer());
        qu.setIsRight(right);
        paperQuService.updateByKey(qu);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handExam(String paperId) {
        Paper paper = getById(paperId);
        if (paper == null) throw new RuntimeException("试卷不存在！");
        if (paper.getState() != null && paper.getState() != PaperState.ING) {
            throw new RuntimeException("试卷状态不正确！");
        }
        int objScore = paperQuService.sumObjective(paperId);
        paper.setObjScore(objScore);
        paper.setUserScore(objScore);
        paper.setSubjScore(0);
        paper.setState(Boolean.TRUE.equals(paper.getHasSaq()) ? PaperState.WAIT_OPT : PaperState.FINISHED);
        paper.setUpdateTime(new Date());
        int userTime = (int) ((System.currentTimeMillis() - paper.getCreateTime().getTime()) / 1000 / 60);
        paper.setUserTime(userTime);
        updateById(paper);
        List<PaperQuDTO> list = paperQuService.listByPaper(paperId);
        for (PaperQuDTO qu : list) {
            if (qu.getIsRight() != null && qu.getIsRight()) continue;
            userWrongBookService.addBook(paper.getUserId(), qu.getQuId());
        }
    }

    @Override
    public PaginationResult<PaperPagingRespDTO> paging(int page, int size, PaperFilter filter) {
        if (filter == null) filter = new PaperFilter();
        filter.setPageStart((page - 1) * size);
        filter.setPageSize(size);
        PaginationResult<PaperPagingRespDTO> result = new PaginationResult<>();
        result.setData(getBaseMapper().paging(filter));
        result.setTotal(getBaseMapper().pagingCount(filter));
        return result;
    }

    private List<PaperQu> generateQuListByRule(PaperRule rule) {
        List<PaperRuleRepo> list = paperRuleRepoService.listByRule(rule.getId());
        List<PaperQu> quList = new ArrayList<>();
        List<String> excludes = new ArrayList<>();
        excludes.add("none");
        for (PaperRuleRepo item : list) {
            if (item.getRadioCount() != null && item.getRadioCount() > 0) {
                List<Qu> radioList = quService.listByRandom(item.getRepoId(), QuType.RADIO, excludes, item.getRadioCount());
                for (Qu qu : radioList) {
                    quList.add(processPaperQu(item, qu));
                    excludes.add(qu.getId());
                }
            }
            if (item.getMultiCount() != null && item.getMultiCount() > 0) {
                List<Qu> multiList = quService.listByRandom(item.getRepoId(), QuType.MULTI, excludes, item.getMultiCount());
                for (Qu qu : multiList) {
                    quList.add(processPaperQu(item, qu));
                    excludes.add(qu.getId());
                }
            }
        }
        return quList;
    }

    private PaperQu processPaperQu(PaperRuleRepo repo, Qu qu) {
        PaperQu paperQu = new PaperQu();
        paperQu.setQuId(qu.getId());
        paperQu.setAnswered(false);
        paperQu.setIsRight(false);
        paperQu.setQuType(qu.getQuType());
        if (qu.getQuType() != null && qu.getQuType() == QuType.RADIO) {
            paperQu.setScore(repo.getRadioScore());
            paperQu.setActualScore(repo.getRadioScore());
        }
        if (qu.getQuType() != null && qu.getQuType() == QuType.MULTI) {
            paperQu.setScore(repo.getMultiScore());
            paperQu.setActualScore(repo.getMultiScore());
        }
        return paperQu;
    }

    private String savePaper(Integer userId, String examId, PaperRule rule, List<PaperQu> quList) {
        Paper paper = new Paper();
        paper.setExamId(examId);
        paper.setTitle(rule.getTitle());
        paper.setTotalScore(rule.getTotalScore());
        paper.setTotalTime(rule.getTotalTime());
        paper.setUserScore(0);
        paper.setUserId(userId);
        paper.setCreateTime(new Date());
        paper.setUpdateTime(new Date());
        paper.setQualifyScore(rule.getQualifyScore());
        paper.setState(PaperState.ING);
        paper.setHasSaq(false);
        save(paper);
        if (!CollectionUtils.isEmpty(quList)) {
            savePaperQu(paper.getId(), quList);
        }
        return paper.getId();
    }

    private void savePaperQu(String paperId, List<PaperQu> quList) {
        List<PaperQuAnswer> batchAnswerList = new ArrayList<>();
        int sort = 0;
        for (PaperQu item : quList) {
            item.setPaperId(paperId);
            item.setSort(sort);
            List<QuAnswer> answerList = quAnswerService.listAnswerByRandom(item.getQuId());
            if (!CollectionUtils.isEmpty(answerList)) {
                int ii = 0;
                for (QuAnswer answer : answerList) {
                    PaperQuAnswer pa = new PaperQuAnswer();
                    pa.setPaperId(paperId);
                    pa.setQuId(answer.getQuId());
                    pa.setAnswerId(answer.getId());
                    pa.setChecked(false);
                    pa.setSort(ii);
                    pa.setAbc(ABC.get(ii));
                    pa.setIsRight(answer.getIsRight());
                    batchAnswerList.add(pa);
                    ii++;
                }
            }
            sort++;
        }
        paperQuService.saveBatch(quList);
        paperQuAnswerService.saveBatch(batchAnswerList);
    }
}
