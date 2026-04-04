package com.hechang.aiagent.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 恋爱报告知识库加载器
 */
@Component
@Slf4j
public class LoveAppDocumentLoader {
    private final ResourcePatternResolver resourcePatternResolver;

    public LoveAppDocumentLoader(ResourcePatternResolver resourcePatternResolver) {
        this.resourcePatternResolver = resourcePatternResolver;
    }

    /**
     * 加载所有markdown文件，构建知识库
     */
    public List<Document> loadMarkdown(){
        ArrayList<Document> allDocument = new ArrayList<>();
        try {
            Resource[] resources = resourcePatternResolver.getResources("classpath*:document/*.md");
            for(Resource resource : resources){
                String filename = resource.getFilename();
                // 提取文档倒数第3和第2个字作为标签
                String status = filename.substring(filename.length() - 6, filename.length()- 4);
                // 创建MarkdownDocumentReaderConfig,添加一些额外的信息，如文件名
                MarkdownDocumentReaderConfig documentReaderConfig = MarkdownDocumentReaderConfig.builder()
                        .withHorizontalRuleCreateDocument(true)
                        .withIncludeCodeBlock(false)
                        .withIncludeBlockquote(false)
                        .withAdditionalMetadata("filename", filename)
                        .withAdditionalMetadata("status",status)
                        .build();
                MarkdownDocumentReader documentReader = new MarkdownDocumentReader(resource, documentReaderConfig);
                allDocument.addAll(documentReader.get());
            }
        } catch (IOException e) {
           log.error("加载markdown文件失败",e);
        }
        return allDocument;
    }
}
