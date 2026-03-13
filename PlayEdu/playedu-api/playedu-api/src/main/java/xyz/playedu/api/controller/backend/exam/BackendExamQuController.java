/*
 * Copyright (C) 2023 杭州白书科技有限公司
 */
package xyz.playedu.api.controller.backend.exam;

import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.playedu.common.types.JsonResponse;
import xyz.playedu.exam.dto.QuDTO;
import xyz.playedu.exam.dto.QuDetailDTO;
import xyz.playedu.exam.dto.QuFilter;
import xyz.playedu.exam.service.QuService;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/backend/v1/exam/qu")
public class BackendExamQuController {

    @Autowired
    private QuService quService;

    @GetMapping("/index")
    public JsonResponse index(@RequestParam HashMap<String, Object> params) {
        int page = MapUtils.getInteger(params, "page", 1);
        int size = MapUtils.getInteger(params, "size", 10);
        Integer quType = MapUtils.getInteger(params, "qu_type");
        String content = MapUtils.getString(params, "content");
        String repoIdsStr = MapUtils.getString(params, "repo_ids");
        QuFilter filter = new QuFilter();
        filter.setQuType(quType);
        filter.setContent(content);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(repoIdsStr)) {
            filter.setRepoIds(Arrays.stream(repoIdsStr.split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList()));
        }
        var result = quService.paging(page, size, filter);
        Map<String, Object> data = new HashMap<>();
        data.put("data", result.getData());
        data.put("total", result.getTotal());
        return JsonResponse.data(data);
    }

    @PostMapping("/save")
    public JsonResponse save(@RequestBody QuDetailDTO req) {
        quService.save(req);
        return JsonResponse.success();
    }

    @PostMapping("/delete")
    public JsonResponse delete(@RequestBody Map<String, List<String>> body) {
        List<String> ids = body != null ? body.get("ids") : null;
        if (ids != null && !ids.isEmpty()) {
            quService.removeByIds(ids);
        }
        return JsonResponse.success();
    }

    @GetMapping("/detail")
    public JsonResponse detail(@RequestParam String id) {
        QuDetailDTO dto = quService.detail(id);
        return JsonResponse.data(dto);
    }
}
