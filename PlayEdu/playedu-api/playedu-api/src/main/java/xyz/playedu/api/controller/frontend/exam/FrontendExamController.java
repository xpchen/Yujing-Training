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
package xyz.playedu.api.controller.frontend.exam;

import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.playedu.common.service.FrontendAuthService;
import xyz.playedu.common.types.JsonResponse;
import xyz.playedu.exam.dto.*;
import xyz.playedu.exam.dto.request.PaperAnswerDTO;
import xyz.playedu.exam.dto.request.PaperCreateReqDTO;
import xyz.playedu.exam.dto.request.PaperQuQueryDTO;
import xyz.playedu.exam.service.ExamService;
import xyz.playedu.exam.service.PaperService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/exam")
public class FrontendExamController {

    @Autowired
    private PaperService paperService;

    @Autowired
    private ExamService examService;

    @Autowired
    private FrontendAuthService authService;

    /** 学员端可参加考试列表 */
    @GetMapping("/list")
    public JsonResponse list() {
        if (!authService.check()) {
            return JsonResponse.error("请先登录", 401);
        }
        List<ExamRespDTO> list = examService.listAvailableForFrontend();
        return JsonResponse.data(list);
    }

    @GetMapping("/paper/index")
    public JsonResponse paperIndex(@RequestParam HashMap<String, Object> params) {
        if (!authService.check()) {
            return JsonResponse.error("请先登录", 401);
        }
        Integer userId = authService.userId();
        int page = MapUtils.getInteger(params, "page", 1);
        int size = MapUtils.getInteger(params, "size", 10);
        String examId = MapUtils.getString(params, "exam_id");
        PaperFilter filter = new PaperFilter();
        filter.setExamId(examId);
        filter.setUserId(userId);
        var result = paperService.paging(page, size, filter);
        Map<String, Object> data = new HashMap<>();
        data.put("data", result.getData());
        data.put("total", result.getTotal());
        return JsonResponse.data(data);
    }

    @PostMapping("/paper/create-paper")
    public JsonResponse createPaper(@RequestBody PaperCreateReqDTO req) {
        if (!authService.check()) {
            return JsonResponse.error("请先登录", 401);
        }
        Integer userId = authService.userId();
        String paperId = paperService.createPaper(userId, req.getExamId());
        Map<String, Object> data = new HashMap<>();
        data.put("id", paperId);
        return JsonResponse.data(data);
    }

    @GetMapping("/paper/paper-detail")
    public JsonResponse paperDetail(@RequestParam String id) {
        if (!authService.check()) {
            return JsonResponse.error("请先登录", 401);
        }
        Integer userId = authService.userId();
        ExamDetailRespDTO dto = paperService.paperDetail(id);
        if (dto.getUserId() != null && !dto.getUserId().equals(userId)) {
            return JsonResponse.error("无权限查看该试卷", 403);
        }
        return JsonResponse.data(dto);
    }

    @PostMapping("/paper/qu-detail")
    public JsonResponse quDetail(@RequestBody PaperQuQueryDTO req) {
        if (!authService.check()) {
            return JsonResponse.error("请先登录", 401);
        }
        PaperQuDetailDTO dto = paperService.findQuDetail(req.getPaperId(), req.getQuId());
        return JsonResponse.data(dto);
    }

    @PostMapping("/paper/fill-answer")
    public JsonResponse fillAnswer(@RequestBody PaperAnswerDTO req) {
        if (!authService.check()) {
            return JsonResponse.error("请先登录", 401);
        }
        paperService.fillAnswer(req);
        return JsonResponse.success();
    }

    @PostMapping("/paper/hand-exam")
    public JsonResponse handExam(@RequestBody Map<String, String> body) {
        if (!authService.check()) {
            return JsonResponse.error("请先登录", 401);
        }
        String id = body != null ? body.get("id") : null;
        if (id == null) {
            return JsonResponse.error("试卷ID不能为空");
        }
        paperService.handExam(id);
        return JsonResponse.success();
    }

    @GetMapping("/paper/paper-result")
    public JsonResponse paperResult(@RequestParam String id) {
        if (!authService.check()) {
            return JsonResponse.error("请先登录", 401);
        }
        Integer userId = authService.userId();
        ExamResultRespDTO dto = paperService.paperResult(id);
        if (dto.getUserId() != null && !dto.getUserId().equals(userId)) {
            return JsonResponse.error("无权限查看该试卷", 403);
        }
        return JsonResponse.data(dto);
    }
}
