//package com.hechang.aiagent.tools;
//
//import cn.hutool.http.HttpUtil;
//import cn.hutool.json.JSONArray;
//import cn.hutool.json.JSONObject;
//import cn.hutool.json.JSONUtil;
//import org.springframework.ai.tool.annotation.Tool;
//import org.springframework.ai.tool.annotation.ToolParam;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
///**
// * 网页搜索工具
// */
//public class WebSearchTool {
//
//    // SearchAPI 的搜索接口地址
//    private static final String SEARCH_API_URL = "https://www.searchapi.io/api/v1/search";
//
//    private final String apiKey;
//
//    public WebSearchTool(String apiKey) {
//        this.apiKey = apiKey;
//    }
//
//    @Tool(description = "Search for information from Baidu Search Engine")
//    public String searchWeb(
//            @ToolParam(description = "Search query keyword") String query) {
//        Map<String, Object> paramMap = new HashMap<>();
//        paramMap.put("q", query);
//        paramMap.put("api_key", apiKey); // 若文档要求api_key则改为api_key
//        paramMap.put("engine", "baidu");
//
//        // 调试：打印请求参数（确认API Key是否正确传递）
//        System.out.println("请求参数：" + paramMap);
//
//        try {
//            String response = HttpUtil.get(SEARCH_API_URL, paramMap);
//            // 调试：打印完整响应
//            System.out.println("接口响应：" + response);
//
//            JSONObject jsonObject = JSONUtil.parseObj(response);
//
//            // 第一步：判断接口是否返回错误
//            if (jsonObject.containsKey("error")) {
//                String errorMsg = jsonObject.getStr("error");
//                return "SearchAPI调用失败：" + errorMsg + "（请检查API Key有效性）";
//            }
//
//            // 第二步：安全获取organic_results（避免null）
//            JSONArray organicResults = jsonObject.getJSONArray("organic_results");
//            if (organicResults == null || organicResults.isEmpty()) {
//                return "未查询到搜索结果";
//            }
//
//            // 第三步：取前5条结果（避免下标越界）
//            int endIndex = Math.min(organicResults.size(), 5);
//            List<Object> objects = organicResults.subList(0, endIndex);
//
//            // 拼接搜索结果为字符串
//            String result = objects.stream().map(obj -> {
//                JSONObject tmpJSONObject = (JSONObject) obj;
//                return tmpJSONObject.toString();
//            }).collect(Collectors.joining(","));
//
//            return result;
//        } catch (Exception e) {
//            return "百度搜索异常：" + e.getMessage();
//        }
//    }
//}

package com.hechang.aiagent.tools;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 网页搜索工具
 */
public class WebSearchTool {

    // SearchAPI 的搜索接口地址
    private static final String SEARCH_API_URL = "https://www.searchapi.io/api/v1/search";

    private final String apiKey;

    public WebSearchTool(String apiKey) {
        this.apiKey = apiKey;
    }

    @Tool(description = "Search for information from Baidu Search Engine")
    public String searchWeb(
            @ToolParam(description = "Search query keyword") String query) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("q", query);
        paramMap.put("api_key", apiKey);
        paramMap.put("engine", "baidu");
        try {
            String response = HttpUtil.get(SEARCH_API_URL, paramMap);
            // 取出返回结果的前 5 条
            JSONObject jsonObject = JSONUtil.parseObj(response);
            // 提取 organic_results 部分
            JSONArray organicResults = jsonObject.getJSONArray("organic_results");
            List<Object> objects = organicResults.subList(0, 5);
            // 拼接搜索结果为字符串
            String result = objects.stream().map(obj -> {
                JSONObject tmpJSONObject = (JSONObject) obj;
                return tmpJSONObject.toString();
            }).collect(Collectors.joining(","));
            return result;
        } catch (Exception e) {
            return "Error searching Baidu: " + e.getMessage();
        }
    }
}
