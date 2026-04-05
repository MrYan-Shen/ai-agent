package com.hechang.aiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebScrapingToolTest {

    @Test
    void scrapeWeb() {
        WebScrapingTool webScrapingTool = new WebScrapingTool();
        String string = webScrapingTool.scrapeWeb("https://www.bilibili.com");

        Assertions.assertNotNull(string);

    }
}