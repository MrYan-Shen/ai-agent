package com.hechang.aiagent.rag;

import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

/**
 * 恋爱应用 RAG 自定义顾问工厂类
 * 用于创建带有文档过滤的 RAG 检索增强顾问
 */
public class LoveAppRagCustomAdvisorFactory {

    /**
     * 创建恋爱应用自定义 RAG 顾问
     * @param vectorStore 向量存储，用于文档检索
     * @param status 用户恋爱状态过滤条件（单身/恋爱/已婚）
     * @return 配置好的 RAG 检索增强顾问实例
     */
    public static Advisor createLoveAppRagCustomAdvisor(VectorStore vectorStore, String status) {
        // 构建带过滤条件的文档检索器
        DocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .filterExpression(new FilterExpressionBuilder() // 添加过滤条件
                        .eq("status", status)
                        .build())
                .similarityThreshold(0.5) // 设置相似度阈值，不能设置地太高
                .topK(3)    // 设置返回的文档数量
                .build();
        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(documentRetriever)  //检索文档
                .queryAugmenter(LoveAppContextualQueryAugmenterFactory.createInstance()) // 创建上下文查询增强器
                .build();
    }
}
