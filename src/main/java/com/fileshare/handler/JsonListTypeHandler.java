package com.fileshare.handler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JSON列表类型处理器
 */
public class JsonListTypeHandler extends BaseTypeHandler<List<Integer>> {

    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<Integer> parameter, JdbcType jdbcType) throws SQLException {
        try {
            String json = mapper.writeValueAsString(parameter);
            System.err.println("JsonListTypeHandler setNonNullParameter: parameter=" + parameter + ", json='" + json + "'");
            ps.setString(i, json);
        } catch (Exception e) {
            throw new SQLException("Error converting List to JSON string", e);
        }
    }

    @Override
    public List<Integer> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        Object obj = rs.getObject(columnName);
        System.err.println("JsonListTypeHandler getNullableResult(columnName=" + columnName + "): obj=" + obj + ", obj.class=" + (obj != null ? obj.getClass().getName() : "null"));

        String json = null;
        if (obj != null) {
            if (obj instanceof String) {
                json = (String) obj;
            } else if (obj instanceof byte[]) {
                json = new String((byte[]) obj);
            } else {
                json = obj.toString();
            }
        }
        System.err.println("JsonListTypeHandler getNullableResult: json='" + json + "'");
        return parseJson(json);
    }

    @Override
    public List<Integer> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        Object obj = rs.getObject(columnIndex);
        System.err.println("JsonListTypeHandler getNullableResult(columnIndex=" + columnIndex + "): obj=" + obj + ", obj.class=" + (obj != null ? obj.getClass().getName() : "null"));

        String json = null;
        if (obj != null) {
            if (obj instanceof String) {
                json = (String) obj;
            } else if (obj instanceof byte[]) {
                json = new String((byte[]) obj);
            } else {
                json = obj.toString();
            }
        }
        System.err.println("JsonListTypeHandler getNullableResult: json='" + json + "'");
        return parseJson(json);
    }

    @Override
    public List<Integer> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        Object obj = cs.getObject(columnIndex);
        System.err.println("JsonListTypeHandler getNullableResult(callable, columnIndex=" + columnIndex + "): obj=" + obj + ", obj.class=" + (obj != null ? obj.getClass().getName() : "null"));

        String json = null;
        if (obj != null) {
            if (obj instanceof String) {
                json = (String) obj;
            } else if (obj instanceof byte[]) {
                json = new String((byte[]) obj);
            } else {
                json = obj.toString();
            }
        }
        System.err.println("JsonListTypeHandler getNullableResult: json='" + json + "'");
        return parseJson(json);
    }

    private List<Integer> parseJson(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }

        String trimmedJson = json.trim();

        // 如果字符串以引号开头和结尾，去掉引号（处理可能的转义情况）
        if (trimmedJson.startsWith("\"") && trimmedJson.endsWith("\"")) {
            trimmedJson = trimmedJson.substring(1, trimmedJson.length() - 1);
        }

        try {
            // 尝试解析为JSON数组
            if (trimmedJson.startsWith("[")) {
                return mapper.readValue(trimmedJson, new TypeReference<List<Integer>>() {});
            } else {
                // 可能是逗号分隔的字符串，例如 "1,2,3" 或 List.toString() 的结果 "[0]"
                // 检查是否以 '[' 开头但没以 ']' 结尾？实际上可能是 List.toString() 的结果
                // 例如 "[0]"，但上面已经处理了引号情况
                // 这里再处理一下 List.toString() 格式：以 '[' 开头，以 ']' 结尾
                if (trimmedJson.startsWith("[") && trimmedJson.endsWith("]")) {
                    // 去掉方括号，然后按逗号分隔
                    String content = trimmedJson.substring(1, trimmedJson.length() - 1).trim();
                    if (content.isEmpty()) {
                        return new ArrayList<>();
                    }
                    String[] parts = content.split(",");
                    List<Integer> result = new ArrayList<>();
                    for (String part : parts) {
                        String trimmedPart = part.trim();
                        if (!trimmedPart.isEmpty()) {
                            result.add(Integer.parseInt(trimmedPart));
                        }
                    }
                    return result;
                } else {
                    // 普通逗号分隔字符串
                    String[] parts = trimmedJson.split(",");
                    List<Integer> result = new ArrayList<>();
                    for (String part : parts) {
                        String trimmedPart = part.trim();
                        if (!trimmedPart.isEmpty()) {
                            result.add(Integer.parseInt(trimmedPart));
                        }
                    }
                    return result;
                }
            }
        } catch (Exception e) {
            // 如果解析失败，打印错误信息并返回null
            System.err.println("JsonListTypeHandler parseJson error: json='" + json + "', error=" + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
