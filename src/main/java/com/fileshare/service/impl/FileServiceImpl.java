package com.fileshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fileshare.common.constant.ErrorCode;
import com.fileshare.common.exception.BusinessException;
import com.fileshare.common.result.PageResult;
import com.fileshare.dto.request.file.FileQueryRequest;
import com.fileshare.dto.response.file.FileDetailVO;
import com.fileshare.dto.response.file.FileVO;
import com.fileshare.entity.File;
import com.fileshare.entity.User;
import com.fileshare.mapper.CategoryMapper;
import com.fileshare.mapper.FileMapper;
import com.fileshare.mapper.UserMapper;
import com.fileshare.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件服务实现
 */
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileMapper fileMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public PageResult<FileVO> getFileList(FileQueryRequest request) {
        // 构建查询条件
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(File::getStatus, 1); // 只查询正常状态的文件

        // 分类筛选
        if (request.getCategoryId() != null && request.getCategoryId() > 0) {
            wrapper.eq(File::getCategoryId, request.getCategoryId());
        }

        // 关键词搜索
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w.like(File::getFileName, request.getKeyword())
                    .or()
                    .like(File::getTitle, request.getKeyword())
                    .or()
                    .like(File::getDescription, request.getKeyword()));
        }

        // 排序
        if ("downloadCount".equals(request.getSortBy())) {
            wrapper.orderByDesc(File::getDownloadCount)
                   .orderByDesc(File::getCreatedAt); // 下载量相同按时间倒序
        } else {
            wrapper.orderByDesc(File::getCreatedAt);
        }

        // 分页查询
        Page<File> page = new Page<>(request.getPage(), request.getSize());
        Page<File> filePage = fileMapper.selectPage(page, wrapper);

        // 转换为VO
        List<FileVO> voList = filePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.build(voList, filePage.getTotal(),
                (long) request.getPage(), (long) request.getSize());
    }

    @Override
    public FileDetailVO getFileDetail(Long id) {
        File file = fileMapper.selectById(id);
        if (file == null) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }

        if (file.getStatus() != 1) {
            throw new BusinessException(ErrorCode.FILE_OFFLINE);
        }

        FileDetailVO vo = new FileDetailVO();
        copyToVO(file, vo);

        // 额外字段
        vo.setFileKey(file.getFileKey());
        vo.setFileMd5(file.getFileMd5());
        vo.setDescription(file.getDescription());
        vo.setTags(StringUtils.hasText(file.getTags())
                ? Arrays.asList(file.getTags().split(","))
                : Arrays.asList());
        vo.setIsCommentEnabled(file.getIsCommentEnabled() == 1);
        vo.setDownloadUrl("/api/files/" + id + "/download");

        return vo;
    }

    @Override
    public PageResult<FileVO> getMyFiles(Long userId, FileQueryRequest request) {
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(File::getUserId, userId)
               .orderByDesc(File::getCreatedAt);

        Page<File> page = new Page<>(request.getPage(), request.getSize());
        Page<File> filePage = fileMapper.selectPage(page, wrapper);

        List<FileVO> voList = filePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.build(voList, filePage.getTotal(),
                (long) request.getPage(), (long) request.getSize());
    }

    @Override
    public void incrementDownloadCount(Long id) {
        fileMapper.incrementDownloadCount(id);
    }

    @Override
    public String getFileStoragePath(Long id) {
        File file = fileMapper.selectById(id);
        if (file == null) {
            return null;
        }
        return file.getStoragePath();
    }

    /**
     * 转换为VO
     */
    private FileVO convertToVO(File file) {
        FileVO vo = new FileVO();
        copyToVO(file, vo);
        return vo;
    }

    /**
     * 复制属性到VO
     */
    private void copyToVO(File file, FileVO vo) {
        vo.setId(file.getId());
        vo.setFileName(file.getFileName());
        vo.setTitle(file.getTitle());
        vo.setFileSize(file.getFileSize());
        vo.setFileSizeFormatted(formatFileSize(file.getFileSize()));
        vo.setDownloadCount(file.getDownloadCount());
        vo.setCategoryId(file.getCategoryId());
        vo.setCreatedAt(file.getCreatedAt().toString());

        // 查询分类名称
        if (file.getCategoryId() != null) {
            vo.setCategoryName(getCategoryName(file.getCategoryId()));
        }

        // 查询上传者名称
        if (file.getUserId() != null) {
            vo.setUploaderName(getUploaderName(file.getUserId()));
        }
    }

    /**
     * 获取分类名称
     */
    private String getCategoryName(Integer categoryId) {
        if (categoryId == null || categoryId == 0) {
            return "未分类";
        }
        return categoryMapper.selectById(categoryId).getName();
    }

    /**
     * 获取上传者名称
     */
    private String getUploaderName(Long userId) {
        if (userId == null) {
            return "匿名";
        }
        User user = userMapper.selectById(userId);
        return user != null ? user.getUsername() : "匿名";
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }
}
