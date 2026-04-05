package com.hechang.aiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PDFGenerationToolTest {

    @Test
    void generatePDF() {
        PDFGenerationTool tool = new PDFGenerationTool();
        String fileName = "哔哩哔哩.pdf";
        String content = "哔哩哔哩的地址 https://www.bilibili.com";
        String result = tool.generatePDF(fileName, content);
        assertNotNull(result);
    }
}