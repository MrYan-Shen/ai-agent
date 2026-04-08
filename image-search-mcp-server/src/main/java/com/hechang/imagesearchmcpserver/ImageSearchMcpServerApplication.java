package com.hechang.imagesearchmcpserver;

import com.hechang.imagesearchmcpserver.tools.ImageSearchTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ImageSearchMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImageSearchMcpServerApplication.class, args);
    }

    /**
     * 建议一个 mcp 单开一个小项目，避免工具调用时，多个工具使用到同一个项目中，保证每个工具职责的单一性
     * 注册工具回调提供者
     * @param imageSearchTool: 图片搜索工具
     */
    @Bean
    public ToolCallbackProvider toolCallbackProvider(ImageSearchTool imageSearchTool) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(imageSearchTool) // 添加工具对象
                .build();
    }

}
