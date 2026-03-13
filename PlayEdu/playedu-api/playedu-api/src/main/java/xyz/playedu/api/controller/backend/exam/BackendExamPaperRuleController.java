/*
 * Copyright (C) 2023 杭州白书科技有限公司
 */
package xyz.playedu.api.controller.backend.exam;

import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.playedu.common.types.JsonResponse;
import xyz.playedu.exam.dto.PaperRuleDTO;
import xyz.playedu.exam.dto.PaperRuleDetailDTO;
import xyz.playedu.exam.service.PaperRuleService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/backend/v1/exam/paper-rule")
public class BackendExamPaperRuleController {

    @Autowired
    private PaperRuleService paperRuleService;

    @GetMapping("/index")
    public JsonResponse index(@RequestParam HashMap<String, Object> params) {
        int page = MapUtils.getInteger(params, "page", 1);
        int size = MapUtils.getInteger(params, "size", 10);
        String title = MapUtils.getString(params, "title");
        var result = paperRuleService.paging(page, size, title);
        Map<String, Object> data = new HashMap<>();
        data.put("data", result.getData());
        data.put("total", result.getTotal());
        return JsonResponse.data(data);
    }

    @PostMapping("/save")
    public JsonResponse save(@RequestBody PaperRuleDetailDTO req) {
        paperRuleService.save(req);
        return JsonResponse.success();
    }

    @PostMapping("/delete")
    public JsonResponse delete(@RequestBody Map<String, List<String>> body) {
        List<String> ids = body != null ? body.get("ids") : null;
        if (ids != null && !ids.isEmpty()) {
            paperRuleService.removeByIds(ids);
        }
        return JsonResponse.success();
    }

    @GetMapping("/detail")
    public JsonResponse detail(@RequestParam String id) {
        PaperRuleDetailDTO dto = paperRuleService.detail(id);
        return JsonResponse.data(dto);
    }

    @GetMapping("/list")
    public JsonResponse list() {
        List<PaperRuleDTO> list = paperRuleService.list().stream()
                .map(r -> {
                    PaperRuleDTO dto = new PaperRuleDTO();
                    org.springframework.beans.BeanUtils.copyProperties(r, dto);
                    return dto;
                }).toList();
        return JsonResponse.data(list);
    }
}
