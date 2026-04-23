package com.fileshare.repository;

import com.fileshare.entity.FileDocument;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 文件搜索Repository
 */
@Repository
public interface FileDocumentRepository extends ElasticsearchRepository<FileDocument, Long> {

    /**
     * 根据文件名搜索（使用IK分词器）
     */
    List<FileDocument> findByFileNameContaining(String keyword);

    /**
     * 多字段搜索（文件名、简介、标签）
     */
    @Query("{" +
            "  \"multi_match\": {" +
            "    \"query\": \"?0\"," +
            "    \"fields\": [\"fileName^3\", \"title^3\", \"description^2\", \"tags\", \"uploaderName\"]," +
            "    \"type\": \"best_fields\"," +
            "    \"fuzziness\": \"AUTO\"" +
            "  }" +
            "}")
    List<FileDocument> searchByKeyword(String keyword);

    /**
     * 根据分类搜索
     */
    List<FileDocument> findByCategoryId(Integer categoryId);

    /**
     * 根据标签搜索
     */
    List<FileDocument> findByTagsContaining(String tag);

    /**
     * 根据上传者搜索
     */
    List<FileDocument> findByUserId(Long userId);

    /**
     * 高亮搜索
     */
    @Query("{" +
            "  \"bool\": {" +
            "    \"should\": [" +
            "      {\"match_phrase_prefix\": {\"fileName\": \"?0\"}}," +
            "      {\"wildcard\": {\"fileName\": \"*?0*\"}}," +
            "      {\"match_phrase_prefix\": {\"title\": \"?0\"}}," +
            "      {\"wildcard\": {\"title\": \"*?0*\"}}," +
            "      {\"match\": {\"description\": \"?0\"}}," +
            "      {\"term\": {\"tags\": \"?0\"}}," +
            "      {\"term\": {\"uploaderName\": \"?0\"}}" +
            "    ]," +
            "    \"minimum_should_match\": 1," +
            "    \"filter\": [{" +
            "      \"term\": {\"status\": 1}" +
            "    }]" +
            "  }" +
            "}")
    List<FileDocument> searchActiveFiles(String keyword);
}
