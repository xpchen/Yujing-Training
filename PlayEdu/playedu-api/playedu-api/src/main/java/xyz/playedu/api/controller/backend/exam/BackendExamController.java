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
import xyz.playedu.exam.dto.ExamDTO;
import xyz.playedu.exam.dto.ExamFilter;
import xyz.playedu.exam.dto.ExamRespDTO;
import xyz.playedu.exam.domain.Exam;
import xyz.playedu.exam.service.ExamService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/backend/v1/exam/exam")
public class BackendExamController {

    @Autowired
    private ExamService examService;

    @GetMapping("/index")
    public JsonResponse index(@RequestParam HashMap<String, Object> params) {
        int page = MapUtils.getInteger(params, "page", 1);
        int size = MapUtils.getInteger(params, "size", 10);
        String title = MapUtils.getString(params, "title");
        Integer state = MapUtils.getInteger(params, "state");
        ExamFilter filter = new ExamFilter();
        filter.setTitle(title);
        filter.setState(state);
        var result = examService.paging(page, size, filter);
        Map<String, Object> data = new HashMap<>();
        data.put("data", result.getData());
        data.put("total", result.getTotal());
        return JsonResponse.data(data);
    }

    @PostMapping("/save")
    public JsonResponse save(@RequestBody ExamDTO req) {
        examService.save(req);
        return JsonResponse.success();
    }

    @PostMapping("/delete")
    public JsonResponse delete(@RequestBody Map<String, List<String>> body) {
        List<String> ids = body != null ? body.get("ids") : null;
        if (ids != null && !ids.isEmpty()) {
            examService.removeByIds(ids);
        }
        return JsonResponse.success();
    }

    @GetMapping("/detail")
    public JsonResponse detail(@RequestParam String id) {
        Exam exam = examService.getById(id);
        if (exam == null) {
            return JsonResponse.error("考试不存在");
        }
        ExamDTO dto = new ExamDTO();
        org.springframework.beans.BeanUtils.copyProperties(exam, dto);
        return JsonResponse.data(dto);
    }
}
