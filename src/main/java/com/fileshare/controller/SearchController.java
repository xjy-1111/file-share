package com.fileshare.controller;

import com.fileshare.common.result.Result;
import com.fileshare.dto.response.file.FileVO;
import com.fileshare.service.FileSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 搜索控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final FileSearchService fileSearchService;

    /**
     * 搜索文件
     *
     * @param keyword 关键词
     * @return 文件列表
     */
    @GetMapping("/files")
    public Result<List<FileVO>> searchFiles(@RequestParam String keyword) {
        List<FileVO> files = fileSearchService.searchFiles(keyword);
        return Result.success(files);
    }

    /**
     * 根据分类搜索
     *
     * @param categoryId 分类ID
     * @return 文件列表
     */
    @GetMapping("/category/{categoryId}")
    public Result<List<FileVO>> searchByCategory(@PathVariable Integer categoryId) {
        List<FileVO> files = fileSearchService.searchByCategory(categoryId);
        return Result.success(files);
    }

    /**
     * 根据标签搜索
     *
     * @param tag 标签
     * @return 文件列表
     */
    @GetMapping("/tag/{tag}")
    public Result<List<FileVO>> searchByTag(@PathVariable String tag) {
        List<FileVO> files = fileSearchService.searchByTag(tag);
        return Result.success(files);
    }

    /**
     * 搜索建议（自动补全）
     *
     * @param prefix 前缀
     * @return 建议列表
     */
    @GetMapping("/suggest")
    public Result<List<String>> suggest(@RequestParam String prefix) {
        List<String> suggestions = fileSearchService.suggest(prefix);
        return Result.success(suggestions);
    }

    /**
     * 同步所有文件到ES（管理接口）
     */
    @PostMapping("/sync")
    public Result<String> syncAllFiles() {
        fileSearchService.syncAllFilesToEs();
        return Result.success("同步完成");
    }
}
