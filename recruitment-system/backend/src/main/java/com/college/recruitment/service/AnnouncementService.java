package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.college.recruitment.common.BusinessException;
import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Announcement;
import com.college.recruitment.mapper.AnnouncementMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    public AnnouncementService(AnnouncementMapper announcementMapper) {
        this.announcementMapper = announcementMapper;
    }

    public List<Announcement> list() {
        return announcementMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .orderByDesc(Announcement::getCreatedAt));
    }

    public Announcement create(String title, String content) {
        if (title == null || title.isBlank() || content == null || content.isBlank()) {
            throw new BusinessException(400, "标题与内容不能为空");
        }
        Announcement a = new Announcement();
        a.setTitle(title);
        a.setContent(content);
        a.setPublisherId(UserContext.getUserId());
        a.setStatus("published");
        a.setCreatedAt(LocalDateTime.now());
        announcementMapper.insert(a);
        return a;
    }

    public Announcement update(Long id, String title, String content) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null) throw new BusinessException(404, "公告不存在");
        if (title != null) a.setTitle(title);
        if (content != null) a.setContent(content);
        announcementMapper.updateById(a);
        return a;
    }

    public void delete(Long id) {
        announcementMapper.deleteById(id);
    }
}
