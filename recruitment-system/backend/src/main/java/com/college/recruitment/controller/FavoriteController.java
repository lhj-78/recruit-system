package com.college.recruitment.controller;

import com.college.recruitment.common.Result;
import com.college.recruitment.entity.Favorite;
import com.college.recruitment.service.FavoriteService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public Result<List<Favorite>> list() {
        return Result.ok(favoriteService.myFavorites());
    }

    @PostMapping
    public Result<Favorite> add(@RequestBody Map<String, Object> body) {
        Object jobId = body.get("jobId");
        if (jobId == null) return Result.ok(null);
        return Result.ok(favoriteService.add(Long.valueOf(String.valueOf(jobId))));
    }

    @DeleteMapping("/{jobId}")
    public Result<Void> remove(@PathVariable Long jobId) {
        favoriteService.remove(jobId);
        return Result.ok();
    }
}
