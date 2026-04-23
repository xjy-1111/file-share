package com.fileshare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fileshare.dto.request.comment.CommentCreateRequest;
import com.fileshare.dto.response.comment.CommentVO;
import com.fileshare.entity.Comment;
import com.fileshare.entity.User;
import com.fileshare.mapper.CommentMapper;
import com.fileshare.mapper.UserMapper;
import com.fileshare.service.AiAgentService;
import com.fileshare.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 留言服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final AiAgentService aiAgentService;

    // AI用户ID（系统预留）
    private static final Long AI_USER_ID = 0L;

    @Override
    public List<CommentVO> getCommentsByFileId(Long fileId, Long currentUserId) {
        // 查询该文件下的所有未删除留言（包括回复）
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getFileId, fileId)
               .eq(Comment::getIsDeleted, 0)
               .orderByAsc(Comment::getCreatedAt); // 先按时间升序，便于构建树

        List<Comment> allComments = commentMapper.selectList(wrapper);

        // 构建树形结构
        return buildCommentTree(allComments, currentUserId);
    }

    /**
     * 构建留言树
     */
    private List<CommentVO> buildCommentTree(List<Comment> comments, Long currentUserId) {
        // 按父ID分组
        Map<Long, List<Comment>> repliesByParentId = comments.stream()
                .filter(comment -> comment.getParentId() != null)
                .collect(Collectors.groupingBy(Comment::getParentId));

        // 过滤出顶级评论（parentId为null）
        List<Comment> topLevelComments = comments.stream()
                .filter(comment -> comment.getParentId() == null)
                .sorted((c1, c2) -> {
                    // 按回复数量降序（回复多的在前）
                    int replyCount1 = repliesByParentId.getOrDefault(c1.getId(), Collections.emptyList()).size();
                    int replyCount2 = repliesByParentId.getOrDefault(c2.getId(), Collections.emptyList()).size();
                    if (replyCount1 != replyCount2) {
                        return Integer.compare(replyCount2, replyCount1); // 降序
                    }
                    // 回复数量相同，按创建时间降序（最新的在前）
                    return c2.getCreatedAt().compareTo(c1.getCreatedAt());
                })
                .collect(Collectors.toList());

        // 转换为VO并构建树
        return topLevelComments.stream()
                .map(comment -> convertToVOWithReplies(comment, repliesByParentId, currentUserId))
                .collect(Collectors.toList());
    }

    /**
     * 转换为VO（包含回复）
     */
    private CommentVO convertToVOWithReplies(Comment comment, Map<Long, List<Comment>> repliesByParentId, Long currentUserId) {
        // 查询用户名
        String username = getUsername(comment.getUserId());

        // 构建当前评论VO
        CommentVO.CommentVOBuilder voBuilder = CommentVO.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .userId(comment.getUserId())
                .username(username)
                .parentId(comment.getParentId())
                .createdAt(comment.getCreatedAt().toString())
                .isOwner(comment.getUserId().equals(currentUserId));

        // 添加回复（如果存在）
        List<Comment> replies = repliesByParentId.get(comment.getId());
        if (replies != null && !replies.isEmpty()) {
            // 回复按时间升序排列（先发表的在前）
            List<CommentVO> replyVOs = replies.stream()
                    .sorted((c1, c2) -> c1.getCreatedAt().compareTo(c2.getCreatedAt()))
                    .map(reply -> convertToVOWithReplies(reply, repliesByParentId, currentUserId))
                    .collect(Collectors.toList());
            voBuilder.replies(replyVOs);
        }

        return voBuilder.build();
    }

    /**
     * 转换为VO（简化版，用于单条评论）
     */
    private CommentVO convertToVO(Comment comment, Long currentUserId) {
        return convertToVOWithReplies(comment, Collections.emptyMap(), currentUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO createComment(Long fileId, Long userId, CommentCreateRequest request) {
        // 创建用户留言
        Comment comment = new Comment();
        comment.setFileId(fileId);
        comment.setUserId(userId);
        comment.setContent(request.getContent());
        comment.setParentId(request.getParentId());
        comment.setIsDeleted(0);

        commentMapper.insert(comment);
        log.info("创建留言成功: commentId={}, fileId={}", comment.getId(), fileId);

        // 检查是否需要AI回复
        String aiReply = aiAgentService.processComment(request.getContent(), fileId);
        if (aiReply != null && !aiReply.isEmpty()) {
            // 创建AI回复
            Comment aiComment = new Comment();
            aiComment.setFileId(fileId);
            aiComment.setUserId(AI_USER_ID);
            aiComment.setContent(aiReply);
            aiComment.setParentId(comment.getId()); // 作为子回复
            aiComment.setIsDeleted(0);

            commentMapper.insert(aiComment);
            log.info("AI回复已生成: commentId={}, parentId={}", aiComment.getId(), comment.getId());
        }

        return convertToVO(comment, userId);
    }

    /**
     * 获取用户名
     */
    private String getUsername(Long userId) {
        if (userId == null) {
            return "匿名";
        }
        // AI用户特殊处理
        if (userId.equals(AI_USER_ID)) {
            return "🤖 AI小助手";
        }
        User user = userMapper.selectById(userId);
        return user != null ? user.getUsername() : "匿名";
    }
}
