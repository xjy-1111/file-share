package com.fileshare.service.impl;

import com.fileshare.entity.Comment;
import com.fileshare.entity.File;
import com.fileshare.mapper.CommentMapper;
import com.fileshare.mapper.FileMapper;
import com.fileshare.service.AiAgentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * AI智能体服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiAgentServiceImpl implements AiAgentService {

    private final FileMapper fileMapper;
    private final CommentMapper commentMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${ai.enabled:false}")
    private boolean aiEnabled;

    @Value("${ai.agent-name:小助手}")
    private String agentName;

    @Value("${ai.provider:openai}")
    private String aiProvider;

    @Value("${ai.openai.api-key:}")
    private String openaiApiKey;

    @Value("${ai.openai.base-url:https://api.openai.com}")
    private String openaiBaseUrl;

    @Value("${ai.openai.model:gpt-3.5-turbo}")
    private String openaiModel;

    @Value("${ai.openai.max-tokens:1000}")
    private int maxTokens;

    @Value("${ai.openai.temperature:0.7}")
    private double temperature;

    @Value("${ai.system-prompt:}")
    private String systemPrompt;

    // 匹配 @智能体名称 的正则
    private static final Pattern AGENT_PATTERN = Pattern.compile("@([^\\s]+)");

    @Override
    public boolean containsAgentMention(String content) {
        if (!aiEnabled || content == null || content.trim().isEmpty()) {
            return false;
        }

        Matcher matcher = AGENT_PATTERN.matcher(content);
        while (matcher.find()) {
            String mention = matcher.group(1);
            // 支持 @小助手 或 @ai 或 @AI
            if (agentName.equals(mention) ||
                "ai".equalsIgnoreCase(mention) ||
                "助手".equals(mention)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String extractQuestion(String content) {
        if (content == null) {
            return "";
        }
        // 去掉 @智能体 部分
        return content.replaceAll("@[^\\s]+", "").trim();
    }

    @Override
    public String generateReply(String question, File file, List<String> context) {
        if (!aiEnabled) {
            return "AI功能暂未启用";
        }

        try {
            // 构建提示词
            StringBuilder prompt = new StringBuilder();
            prompt.append("文件信息：\n");
            prompt.append("- 文件名：").append(file.getFileName()).append("\n");
            prompt.append("- 文件大小：").append(formatFileSize(file.getFileSize())).append("\n");
            if (file.getDescription() != null && !file.getDescription().isEmpty()) {
                prompt.append("- 文件简介：").append(file.getDescription()).append("\n");
            }
            prompt.append("\n");

            // 添加上下文
            if (!context.isEmpty()) {
                prompt.append("历史对话：\n");
                for (String ctx : context) {
                    prompt.append(ctx).append("\n");
                }
                prompt.append("\n");
            }

            prompt.append("用户问题：").append(question);

            // 调用OpenAI API
            return callOpenAi(prompt.toString());

        } catch (Exception e) {
            log.error("AI生成回复失败", e);
            return "抱歉，我暂时无法回答这个问题，请稍后再试。";
        }
    }

    @Override
    public String processComment(String content, Long fileId) {
        if (!containsAgentMention(content)) {
            return null;
        }

        // 提取问题
        String question = extractQuestion(content);
        if (question.isEmpty()) {
            return "你好！我是" + agentName + "，有什么可以帮你的吗？";
        }

        // 获取文件信息
        File file = fileMapper.selectById(fileId);
        if (file == null) {
            return "文件不存在";
        }

        // 获取最近的几条留言作为上下文
        List<Comment> recentComments = commentMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Comment>()
                        .eq(Comment::getFileId, fileId)
                        .eq(Comment::getIsDeleted, 0)
                        .orderByDesc(Comment::getCreatedAt)
                        .last("LIMIT 5")
        );

        List<String> context = recentComments.stream()
                .map(c -> c.getUserId() + ": " + c.getContent())
                .collect(Collectors.toList());
        Collections.reverse(context);

        // 生成回复
        return generateReply(question, file, context);
    }

    /**
     * 调用OpenAI API
     */
    private String callOpenAi(String prompt) {
        if (openaiApiKey == null || openaiApiKey.isEmpty()) {
            return "AI服务未配置API密钥";
        }

        String url = openaiBaseUrl + "/v1/chat/completions";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(openaiApiKey);

        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", openaiModel);
        requestBody.put("messages", Arrays.asList(
                Map.of("role", "system", "content", systemPrompt),
                message
        ));
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);
            if (response != null && response.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> message1 = (Map<String, Object>) choice.get("message");
                    return (String) message1.get("content");
                }
            }
            return "AI回复解析失败";
        } catch (Exception e) {
            log.error("调用OpenAI API失败", e);
            return "AI服务调用失败: " + e.getMessage();
        }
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
