/*
 * Copyright (C) 2023 杭州白书科技有限公司
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package xyz.playedu.api.controller.backend.exam;

import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.playedu.common.types.JsonResponse;
import xyz.playedu.exam.domain.Paper;
import xyz.playedu.exam.dto.*;
import xyz.playedu.exam.dto.request.PaperAnswerDTO;
import xyz.playedu.exam.dto.request.PaperCreateReqDTO;
import xyz.playedu.exam.dto.request.PaperQuQueryDTO;
import xyz.playedu.exam.service.PaperService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/backend/v1/exam/paper")
public class BackendExamPaperController {

    @Autowired
    private PaperService paperService;

    @GetMapping("/index")
    public JsonResponse index(@RequestParam HashMap<String, Object> params) {
        int page = MapUtils.getInteger(params, "page", 1);
        int size = MapUtils.getInteger(params, "size", 10);
        String examId = MapUtils.getString(params, "exam_id");
        Integer userId = MapUtils.getInteger(params, "user_id");
        PaperFilter filter = new PaperFilter();
        filter.setExamId(examId);
        filter.setUserId(userId);
        var result = paperService.paging(page, size, filter);
        Map<String, Object> data = new HashMap<>();
        data.put("data", result.getData());
        data.put("total", result.getTotal());
        return JsonResponse.data(data);
    }

    @PostMapping("/create-paper")
    public JsonResponse createPaper(@RequestBody PaperCreateReqDTO req) {
        Integer userId = req.getUserId();
        if (userId == null) {
            return JsonResponse.error("请指定学员");
        }
        String paperId = paperService.createPaper(userId, req.getExamId());
        Map<String, Object> data = new HashMap<>();
        data.put("id", paperId);
        return JsonResponse.data(data);
    }

    @GetMapping("/paper-detail")
    public JsonResponse paperDetail(@RequestParam String id) {
        ExamDetailRespDTO dto = paperService.paperDetail(id);
        return JsonResponse.data(dto);
    }

    @PostMapping("/qu-detail")
    public JsonResponse quDetail(@RequestBody PaperQuQueryDTO req) {
        PaperQuDetailDTO dto = paperService.findQuDetail(req.getPaperId(), req.getQuId());
        return JsonResponse.data(dto);
    }

    @PostMapping("/fill-answer")
    public JsonResponse fillAnswer(@RequestBody PaperAnswerDTO req) {
        paperService.fillAnswer(req);
        return JsonResponse.success();
    }

    @PostMapping("/hand-exam")
    public JsonResponse handExam(@RequestBody Map<String, String> body) {
        String id = body != null ? body.get("id") : null;
        if (id == null) {
            return JsonResponse.error("试卷ID不能为空");
        }
        paperService.handExam(id);
        return JsonResponse.success();
    }

    @GetMapping("/paper-result")
    public JsonResponse paperResult(@RequestParam String id) {
        ExamResultRespDTO dto = paperService.paperResult(id);
        return JsonResponse.data(dto);
    }

    @PostMapping("/delete")
    public JsonResponse delete(@RequestBody Map<String, List<String>> body) {
        List<String> ids = body != null ? body.get("ids") : null;
        if (ids != null && !ids.isEmpty()) {
            paperService.removeByIds(ids);
        }
        return JsonResponse.success();
    }

    @GetMapping("/detail")
    public JsonResponse detail(@RequestParam String id) {
        Paper paper = paperService.getById(id);
        if (paper == null) {
            return JsonResponse.error("试卷不存在");
        }
        PaperDTO dto = new PaperDTO();
        org.springframework.beans.BeanUtils.copyProperties(paper, dto);
        return JsonResponse.data(dto);
    }
}
