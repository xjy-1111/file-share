package com.fileshare.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fileshare.common.constant.ErrorCode;
import com.fileshare.common.exception.BusinessException;
import com.fileshare.dto.request.upload.UploadInitRequest;
import com.fileshare.dto.request.upload.UploadMergeRequest;
import com.fileshare.dto.response.file.FileVO;
import com.fileshare.dto.response.upload.UploadChunkVO;
import com.fileshare.dto.response.upload.UploadInitVO;
import com.fileshare.entity.File;
import com.fileshare.entity.UploadTask;
import com.fileshare.mapper.FileMapper;
import com.fileshare.mapper.UploadTaskMapper;
import com.fileshare.service.FileSearchService;
import com.fileshare.service.UploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 上传服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UploadServiceImpl implements UploadService {

    private final UploadTaskMapper uploadTaskMapper;
    private final FileMapper fileMapper;
    private final FileSearchService fileSearchService;

    @Value("${file.storage.path:./file-storage}")
    private String storagePath;

    /**
     * 分片大小：5MB
     */
    private static final int CHUNK_SIZE = 5 * 1024 * 1024;

    @Override
    public UploadInitVO initUpload(UploadInitRequest request, Long userId) {
        // 检查文件是否已存在（秒传）
        FileVO existingFile = checkFileExists(request.getFileMd5(), userId);
        if (existingFile != null) {
            UploadInitVO vo = new UploadInitVO();
            vo.setUploadId("exists");
            vo.setChunkSize(CHUNK_SIZE);
            vo.setChunkCount(0);
            vo.setUploadedChunks(new ArrayList<>());
            return vo;
        }

        // 计算分片数量
        int chunkCount = (int) Math.ceil((double) request.getFileSize() / CHUNK_SIZE);

        // 查找是否已有进行中的上传任务（断点续传）
        UploadTask existingTask = uploadTaskMapper.findInProgressTask(
                request.getFileName(), request.getFileSize());

        if (existingTask != null) {
            log.debug("找到现有上传任务: uploadId={}, chunkIndices={}",
                    existingTask.getUploadId(), existingTask.getChunkIndices());
            // 检查分片文件是否还存在
            List<Integer> uploadedChunks = parseChunkIndices(existingTask.getChunkIndices());
            List<Integer> validChunks = new ArrayList<>();

            for (Integer chunkIndex : uploadedChunks) {
                String chunkDir = storagePath + "/chunks/" + existingTask.getUploadId();
                Path chunkPath = Paths.get(chunkDir, String.valueOf(chunkIndex));
                if (Files.exists(chunkPath)) {
                    validChunks.add(chunkIndex);
                }
            }

            // 如果有些分片文件丢失了，更新数据库
            if (validChunks.size() != uploadedChunks.size()) {
                existingTask.setChunkIndices(formatChunkIndices(validChunks));
                uploadTaskMapper.updateById(existingTask);
                log.info("断点续传 - 部分分片已丢失，更新记录: uploadId={}, validChunks={}",
                        existingTask.getUploadId(), validChunks.size());
            }

            // 构建响应，返回已有任务
            UploadInitVO vo = new UploadInitVO();
            vo.setUploadId(existingTask.getUploadId());
            vo.setChunkSize(CHUNK_SIZE);
            vo.setChunkCount(chunkCount);
            vo.setUploadedChunks(validChunks);

            log.info("断点续传: uploadId={}, fileName={}, uploadedChunks={}/{}",
                    existingTask.getUploadId(), request.getFileName(),
                    validChunks.size(), chunkCount);

            return vo;
        }

        // 生成上传任务ID
        String uploadId = IdUtil.fastSimpleUUID();

        // 创建上传任务
        UploadTask task = new UploadTask();
        task.setUploadId(uploadId);
        task.setFileName(request.getFileName());
        task.setFileSize(request.getFileSize());
        task.setChunkSize(CHUNK_SIZE);
        task.setChunkCount(chunkCount);
        task.setChunkIndices("[]"); // 空JSON数组表示没有上传任何分片
        task.setStatus(0); // 上传中

        uploadTaskMapper.insert(task);

        // 构建响应
        UploadInitVO vo = new UploadInitVO();
        vo.setUploadId(uploadId);
        vo.setChunkSize(CHUNK_SIZE);
        vo.setChunkCount(chunkCount);
        vo.setUploadedChunks(new ArrayList<>());

        log.info("初始化上传任务: uploadId={}, fileName={}, chunkCount={}", 
                uploadId, request.getFileName(), chunkCount);

        return vo;
    }

    @Override
    public UploadChunkVO uploadChunk(String uploadId, Integer chunkIndex, String chunkMd5,
                                     MultipartFile file, Long userId) throws IOException {
        // 查询上传任务
        UploadTask task = uploadTaskMapper.selectOne(
                new LambdaQueryWrapper<UploadTask>()
                        .eq(UploadTask::getUploadId, uploadId)
        );

        if (task == null) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND, "上传任务不存在");
        }

        if (task.getStatus() != 0) {
            throw new BusinessException(ErrorCode.UPLOAD_CHUNK_ERROR, "上传任务已完成或失败");
        }

        // 保存分片文件
        String chunkDir = storagePath + "/chunks/" + uploadId;
        Path chunkPath = Paths.get(chunkDir, String.valueOf(chunkIndex));
        Files.createDirectories(chunkPath.getParent());
        Files.write(chunkPath, file.getBytes(), StandardOpenOption.CREATE);

        // 更新已上传分片列表
        List<Integer> chunkIndices = parseChunkIndices(task.getChunkIndices());
        log.debug("上传分片前: uploadId={}, chunkIndices={}", task.getUploadId(), chunkIndices);
        if (!chunkIndices.contains(chunkIndex)) {
            chunkIndices.add(chunkIndex);
            task.setChunkIndices(formatChunkIndices(chunkIndices));
            uploadTaskMapper.updateById(task);
            log.debug("上传分片后更新: uploadId={}, chunkIndices={}", task.getUploadId(), task.getChunkIndices());
        }

        log.info("上传分片成功: uploadId={}, chunkIndex={}/{}", 
                uploadId, chunkIndex, task.getChunkCount());

        UploadChunkVO vo = new UploadChunkVO();
        vo.setUploadedChunks(chunkIndices);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileVO mergeChunks(UploadMergeRequest request, Long userId) throws IOException {
        // 查询上传任务
        UploadTask task = uploadTaskMapper.selectOne(
                new LambdaQueryWrapper<UploadTask>()
                        .eq(UploadTask::getUploadId, request.getUploadId())
        );

        if (task == null) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND, "上传任务不存在");
        }

        // 检查是否所有分片都已上传
        List<Integer> chunkIndices = parseChunkIndices(task.getChunkIndices());
        log.debug("合并分片检查: uploadId={}, chunkIndices={}, chunkCount={}, size={}",
                task.getUploadId(), chunkIndices, task.getChunkCount(), chunkIndices.size());
        if (chunkIndices.size() < task.getChunkCount()) {
            log.warn("分片未全部上传: uploadId={}, uploaded={}, total={}",
                    task.getUploadId(), chunkIndices.size(), task.getChunkCount());
            throw new BusinessException(ErrorCode.CHUNK_MISSING, "分片未全部上传");
        }

        // 更新任务状态为合并中
        task.setStatus(1);
        uploadTaskMapper.updateById(task);

        // 合并分片
        String fileKey = IdUtil.fastSimpleUUID();
        String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fileDir = storagePath + "/files/" + dateDir;
        String filePath = fileDir + "/" + fileKey + ".zip";

        Files.createDirectories(Paths.get(fileDir));
        Path targetPath = Paths.get(filePath);

        // 按顺序合并分片并计算MD5
        MessageDigest md = null;
        try {
            md = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "MD5算法不可用");
        }

        for (int i = 0; i < task.getChunkCount(); i++) {
            String chunkDir = storagePath + "/chunks/" + request.getUploadId();
            Path chunkPath = Paths.get(chunkDir, String.valueOf(i));

            if (!Files.exists(chunkPath)) {
                throw new BusinessException(ErrorCode.CHUNK_MISSING, "分片文件丢失: " + i);
            }

            byte[] chunkData = Files.readAllBytes(chunkPath);
            Files.write(targetPath, chunkData,
                    i == 0 ? StandardOpenOption.CREATE : StandardOpenOption.APPEND);
            // 更新MD5
            md.update(chunkData);
        }

        // 计算最终MD5
        byte[] digest = md.digest();
        StringBuilder md5Builder = new StringBuilder();
        for (byte b : digest) {
            md5Builder.append(String.format("%02x", b));
        }
        String fileMd5 = md5Builder.toString();

        // 保存文件记录到数据库
        File file = new File();
        file.setFileKey(fileKey);
        file.setFileName(request.getFileName());
        file.setTitle(request.getTitle());
        file.setFileSize(task.getFileSize());
        file.setCategoryId(request.getCategoryId());
        file.setDescription(request.getDescription());
        file.setTags(request.getTags());
        file.setIsCommentEnabled(request.getIsCommentEnabled() ? 1 : 0);
        file.setIsAnonymous(request.getIsAnonymous() ? 1 : 0);
        file.setUserId(userId);
        file.setStoragePath(filePath);
        file.setStatus(1); // 正常
        file.setDownloadCount(0);
        file.setCommentCount(0);
        file.setFileMd5(fileMd5);
        

        fileMapper.insert(file);

        // 更新上传任务状态为完成
        task.setStatus(2);
        task.setStoragePath(filePath);
        uploadTaskMapper.updateById(task);

        // 清理分片文件
        cleanupChunks(request.getUploadId());

        // 同步到Elasticsearch
        try {
            fileSearchService.syncFileToEs(file.getId());
        } catch (Exception e) {
            log.warn("同步到ES失败，但不影响上传: fileId={}", file.getId(), e);
        }

        log.info("合并分片成功: uploadId={}, fileId={}, fileName={}",
                request.getUploadId(), file.getId(), request.getFileName());

        // 返回文件信息
        FileVO vo = new FileVO();
        vo.setId(file.getId());
        vo.setFileName(file.getFileName());
        vo.setFileSize(file.getFileSize());
        vo.setCategoryId(file.getCategoryId());
        vo.setDownloadCount(0);
        vo.setCreatedAt(file.getCreatedAt().toString());

        return vo;
    }

    @Override
    public FileVO checkFileExists(String fileMd5, Long userId) {
        log.debug("检查文件是否已存在: fileMd5={}, userId={}", fileMd5, userId);
        // 根据MD5和用户ID查询文件
        File existingFile = fileMapper.selectByMd5AndUserId(fileMd5, userId);
        if (existingFile == null) {
            log.debug("文件不存在");
            return null;
        }
        log.info("文件已存在，秒传: fileId={}, fileName={}", existingFile.getId(), existingFile.getFileName());
        // 构建FileVO
        FileVO vo = new FileVO();
        vo.setId(existingFile.getId());
        vo.setFileName(existingFile.getFileName());
        vo.setTitle(existingFile.getTitle());
        vo.setFileSize(existingFile.getFileSize());
        vo.setCategoryId(existingFile.getCategoryId());
        vo.setDownloadCount(existingFile.getDownloadCount());
        vo.setCreatedAt(existingFile.getCreatedAt().toString());
        // 注意：categoryName和uploaderName未设置，可能需要额外查询，但秒传场景下可能不需要
        return vo;
    }



    /**
     * 解析分片索引字符串为列表
     */
    private List<Integer> parseChunkIndices(String chunkIndicesStr) {
        if (StrUtil.isBlank(chunkIndicesStr)) {
            log.debug("parseChunkIndices: 空字符串，返回空列表");
            return new ArrayList<>();
        }

        log.debug("parseChunkIndices: 原始字符串='{}'", chunkIndicesStr);
        String str = chunkIndicesStr.trim();
        // 处理JSON数组格式: [0] 或 [0,1,2]
        if (str.startsWith("[") && str.endsWith("]")) {
            str = str.substring(1, str.length() - 1).trim();
            log.debug("parseChunkIndices: 去掉方括号后='{}'", str);
        }

        // 如果去掉方括号后为空字符串，返回空列表
        if (StrUtil.isBlank(str)) {
            log.debug("parseChunkIndices: 去掉方括号后为空，返回空列表");
            return new ArrayList<>();
        }

        List<Integer> result = Arrays.stream(str.split(","))
                .filter(StrUtil::isNotBlank)
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        log.debug("parseChunkIndices: 解析结果={}", result);
        return result;
    }

    /**
     * 格式化分片索引列表为JSON数组字符串
     */
    private String formatChunkIndices(List<Integer> chunkIndices) {
        if (chunkIndices == null || chunkIndices.isEmpty()) {
            return "[]";
        }
        return "[" + chunkIndices.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",")) + "]";
    }

    /**
     * 清理分片文件
     */
    private void cleanupChunks(String uploadId) {
        try {
            String chunkDir = storagePath + "/chunks/" + uploadId;
            Path chunkPath = Paths.get(chunkDir);
            if (Files.exists(chunkPath)) {
                Files.walk(chunkPath)
                        .sorted((a, b) -> -a.compareTo(b))
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                log.warn("删除分片文件失败: {}", path);
                            }
                        });
            }
        } catch (IOException e) {
            log.warn("清理分片文件失败: uploadId={}", uploadId);
        }
    }

    /**
     * 计算文件的MD5值
     */
    private String calculateFileMd5(Path filePath) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            try (var inputStream = Files.newInputStream(filePath)) {
                int read;
                while ((read = inputStream.read(buffer)) != -1) {
                    md.update(buffer, 0, read);
                }
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }
}
