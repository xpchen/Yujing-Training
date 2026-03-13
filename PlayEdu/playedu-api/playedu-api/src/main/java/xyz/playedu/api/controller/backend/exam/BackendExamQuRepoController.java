/*
 * Copyright (C) 2023 杭州白书科技有限公司
 */
package xyz.playedu.api.controller.backend.exam;

import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.playedu.common.types.JsonResponse;
import xyz.playedu.exam.domain.QuRepo;
import xyz.playedu.exam.dto.QuRepoDTO;
import xyz.playedu.exam.service.QuRepoService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/backend/v1/exam/qu-repo")
public class BackendExamQuRepoController {

    @Autowired
    private QuRepoService quRepoService;

    @GetMapping("/index")
    public JsonResponse index(@RequestParam HashMap<String, Object> params) {
        int page = MapUtils.getInteger(params, "page", 1);
        int size = MapUtils.getInteger(params, "size", 10);
        String title = MapUtils.getString(params, "title");
        var result = quRepoService.paging(page, size, title);
        Map<String, Object> data = new HashMap<>();
        data.put("data", result.getData());
        data.put("total", result.getTotal());
        return JsonResponse.data(data);
    }

    @PostMapping("/save")
    public JsonResponse save(@RequestBody QuRepoDTO req) {
        QuRepo entity = new QuRepo();
        org.springframework.beans.BeanUtils.copyProperties(req, entity);
        quRepoService.saveOrUpdate(entity);
        Map<String, Object> data = new HashMap<>();
        data.put("id", entity.getId());
        return JsonResponse.data(data);
    }

    @PostMapping("/delete")
    public JsonResponse delete(@RequestBody Map<String, List<String>> body) {
        List<String> ids = body != null ? body.get("ids") : null;
        if (ids != null && !ids.isEmpty()) {
            quRepoService.removeByIds(ids);
        }
        return JsonResponse.success();
    }

    @GetMapping("/detail")
    public JsonResponse detail(@RequestParam String id) {
        QuRepo entity = quRepoService.getById(id);
        if (entity == null) {
            return JsonResponse.error("题库不存在");
        }
        QuRepoDTO dto = new QuRepoDTO();
        org.springframework.beans.BeanUtils.copyProperties(entity, dto);
        return JsonResponse.data(dto);
    }

    @GetMapping("/list")
    public JsonResponse list() {
        List<QuRepoDTO> list = quRepoService.list().stream()
                .map(r -> {
                    QuRepoDTO dto = new QuRepoDTO();
                    org.springframework.beans.BeanUtils.copyProperties(r, dto);
                    return dto;
                }).collect(Collectors.toList());
        return JsonResponse.data(list);
    }
}
