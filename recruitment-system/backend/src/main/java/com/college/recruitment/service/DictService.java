package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.college.recruitment.common.BusinessException;
import com.college.recruitment.entity.Dict;
import com.college.recruitment.mapper.DictMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class DictService {

    private final DictMapper dictMapper;

    public DictService(DictMapper dictMapper) {
        this.dictMapper = dictMapper;
    }

    public List<Dict> list(String dictType, String status) {
        LambdaQueryWrapper<Dict> qw = new LambdaQueryWrapper<>();
        if (dictType != null && !dictType.isBlank()) qw.eq(Dict::getDictType, dictType);
        if (status != null && !status.isBlank()) qw.eq(Dict::getStatus, status);
        qw.orderByAsc(Dict::getSort).orderByAsc(Dict::getId);
        return dictMapper.selectList(qw);
    }

    public Dict create(Map<String, Object> body) {
        String dictType = str(body.get("dictType"));
        String dictCode = str(body.get("dictCode"));
        String dictLabel = str(body.get("dictLabel"));
        if (dictType == null || dictType.isBlank()
                || dictCode == null || dictCode.isBlank()
                || dictLabel == null || dictLabel.isBlank()) {
            throw new BusinessException(400, "字典类型、编码、显示名不能为空");
        }
        Long existed = dictMapper.selectCount(new LambdaQueryWrapper<Dict>()
                .eq(Dict::getDictType, dictType)
                .eq(Dict::getDictCode, dictCode));
        if (existed > 0) throw new BusinessException(409, "该字典项已存在");
        Dict d = new Dict();
        d.setDictType(dictType);
        d.setDictCode(dictCode);
        d.setDictLabel(dictLabel);
        d.setSort(body.get("sort") != null ? Integer.parseInt(String.valueOf(body.get("sort"))) : 0);
        d.setStatus(body.get("status") != null ? str(body.get("status")) : "active");
        d.setCreatedAt(LocalDateTime.now());
        dictMapper.insert(d);
        return d;
    }

    public Dict update(Long id, Map<String, Object> body) {
        Dict d = dictMapper.selectById(id);
        if (d == null) throw new BusinessException(404, "字典项不存在");
        if (body.get("dictType") != null) d.setDictType(str(body.get("dictType")));
        if (body.get("dictCode") != null) d.setDictCode(str(body.get("dictCode")));
        if (body.get("dictLabel") != null) d.setDictLabel(str(body.get("dictLabel")));
        if (body.get("sort") != null) d.setSort(Integer.parseInt(String.valueOf(body.get("sort"))));
        if (body.get("status") != null) d.setStatus(str(body.get("status")));
        dictMapper.updateById(d);
        return d;
    }

    public void delete(Long id) {
        if (dictMapper.selectById(id) == null) throw new BusinessException(404, "字典项不存在");
        dictMapper.deleteById(id);
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
