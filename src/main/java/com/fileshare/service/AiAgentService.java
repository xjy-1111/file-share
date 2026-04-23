package com.fileshare.service;

import com.fileshare.entity.File;

import java.util.List;

/**
 * AI智能体服务接口
 */
public interface AiAgentService {

    /**
     * 检查内容是否包含@智能体
     *
     * @param content 留言内容
     * @return 是否包含@智能体
     */
    boolean containsAgentMention(String content);

    /**
     * 提取用户问题（去掉@智能体部分）
     *
     * @param content 留言内容
     * @return 纯问题内容
     */
    String extractQuestion(String content);

    /**
     * 调用AI生成回复
     *
     * @param question   用户问题
     * @param file       文件信息
     * @param context    上下文（历史留言）
     * @return AI回复内容
     */
    String generateReply(String question, File file, List<String> context);

    /**
     * 处理留言，如果需要则生成AI回复
     *
     * @param content 留言内容
     * @param fileId  文件ID
     * @return AI回复内容（如果不需要AI回复则返回null）
     */
    String processComment(String content, Long fileId);
}
