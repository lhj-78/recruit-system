package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.entity.Dict;
import com.college.recruitment.service.DictService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dicts")
public class DictController {

    private final DictService dictService;

    public DictController(DictService dictService) {
        this.dictService = dictService;
    }

    @GetMapping
    public Result<List<Dict>> list(@RequestParam(required = false) String dictType,
                                   @RequestParam(required = false) String status) {
        return Result.ok(dictService.list(dictType, status));
    }

    @PostMapping
    public Result<Dict> create(@RequestBody Map<String, Object> body) {
        return Result.ok(dictService.create(body));
    }

    @PutMapping("/{id}")
    public Result<Dict> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return Result.ok(dictService.update(id, body));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dictService.delete(id);
        return Result.ok();
    }
}
