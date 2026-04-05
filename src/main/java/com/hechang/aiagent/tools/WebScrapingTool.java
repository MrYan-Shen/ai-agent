package com.hechang.aiagent.tools;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;

/**
 * 网页抓取工具类
 * Jsoup：一个用于处理 HTML 文档的 Java 库
 *  其作用是：抓取网页内容，并返回一个 Document 对象，该对象包含了网页的 HTML 结构。
 */
public class WebScrapingTool {

    @Tool(description = "Scrape web content of a web page")
    public String scrapeWeb(
            @ToolParam(description = "URL of the web page to scrape") String url) {
        // 使用网页抓取工具库进行网页抓取
        try{
            Document document = Jsoup.connect(url).get();
            return document.body().text();

        } catch (IOException e) {
            return "Error scraping web page: " + e.getMessage();
        }
    }
}
