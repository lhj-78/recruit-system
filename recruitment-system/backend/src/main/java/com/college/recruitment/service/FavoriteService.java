package com.college.recruitment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.college.recruitment.common.BusinessException;
import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Favorite;
import com.college.recruitment.mapper.FavoriteMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;

    public FavoriteService(FavoriteMapper favoriteMapper) {
        this.favoriteMapper = favoriteMapper;
    }

    public List<Favorite> myFavorites() {
        return favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getJobseekerId, requireJobseeker())
                .orderByDesc(Favorite::getCreatedAt));
    }

    public Favorite add(Long jobId) {
        Long jobseekerId = requireJobseeker();
        if (jobId == null) throw new BusinessException(400, "缺少职位ID");
        Favorite existed = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getJobseekerId, jobseekerId)
                .eq(Favorite::getJobId, jobId));
        if (existed != null) return existed;
        Favorite f = new Favorite();
        f.setJobseekerId(jobseekerId);
        f.setJobId(jobId);
        f.setCreatedAt(LocalDateTime.now());
        favoriteMapper.insert(f);
        return f;
    }

    public void remove(Long jobId) {
        Long jobseekerId = requireJobseeker();
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getJobseekerId, jobseekerId)
                .eq(Favorite::getJobId, jobId));
    }

    private Long requireJobseeker() {
        if (!"jobseeker".equals(UserContext.getRole())) {
            throw new BusinessException(403, "仅求职者可操作收藏");
        }
        return UserContext.getUserId();
    }
}
