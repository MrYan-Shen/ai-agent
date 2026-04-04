package com.hechang.aiagent.rag;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetriever;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetrieverOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class LoveAppRagCloudAdvisorConfig {

    @Value("${spring.ai.dashscope.api-key}")
    private String dashscopeApikey;

    final String KNOWLEDGE_INDEX = "恋爱大师";

    /**
     * 创建并配置恋爱大师 RAG 云顾问 Bean
     * 该方法初始化一个基于通义千问平台的文档检索增强生成（RAG）顾问，
     * 用于支持恋爱大师应用的智能问答功能。通过配置 DashScope API 和文档检索器，
     * 实现从知识库中检索相关信息并增强 AI 回答的准确性。
     *
     * @return Advisor 配置完成的 RAG 云顾问实例，包含文档检索功能的聊天客户端顾问
     */
    @Bean
    public Advisor loveAppRagCloudAdvisor() {
        // 构建 DashScope API 客户端实例，配置 API 密钥
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                .apiKey(dashscopeApikey)
                .build();
        
        // 创建通义千问文档检索器，指定知识库索引名称
        DashScopeDocumentRetriever dashScopeDocumentRetriever = new DashScopeDocumentRetriever(dashScopeApi,
                DashScopeDocumentRetrieverOptions.builder()
                        .withIndexName(KNOWLEDGE_INDEX)
                        .build());

        // 构建并返回检索增强生成顾问，集成文档检索能力
        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(dashScopeDocumentRetriever)
                .build();
    }
}
