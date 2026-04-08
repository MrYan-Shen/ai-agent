package com.hechang.aiagent.controller;

import com.hechang.aiagent.agent.HeManus;
import com.hechang.aiagent.app.LoveApp;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private LoveApp loveApp;

    @Resource
    private ChatModel dashscopeChatModel;

    @Resource
    private ToolCallback[] allTools;

    /**
     * 同步调用AI恋爱大师应用
     * @param message：用户输入
     * @param chatId：对话 ID
     */
    @GetMapping("/love_app/chat/sync")
    public String doChatWithLoveAppSync(String message, String chatId) {
        return loveApp.doChat(message, chatId);
    }

    /**
     * SSE 调用AI恋爱大师应用，第一种方式，更简单
     * @param message：用户输入
     * @param chatId：对话 ID
     *    设定produces = MediaType.TEXT_EVENT_STREAM_VALUE来告诉Spring MVC返回的是一个流
     */
    @GetMapping(value = "/love_app/chat/sse",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> doChatWithLoveAppSse(String message, String chatId) {
        return loveApp.doChatByStream(message, chatId);
    }

    /**
     * SSE 流式调用 AI 恋爱大师应用，第二种方式，最讨厌
     * @param message：用户输入
     * @param chatId：对话 ID
     */
    @GetMapping(value = "/love_app/chat/server_sent_event")
    public Flux<ServerSentEvent<String>> doChatWithLoveAppServerSentEvent(String message, String chatId) {
        return loveApp.doChatByStream(message, chatId)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build());
    }

    /**
     * SSE 流式调用 AI 恋爱大师应用，第三种方式,更灵活
     * @param message：用户输入
     * @param chatId：对话 ID
     */
    @GetMapping(value = "/love_app/chat/sse_emitter")
    public SseEmitter doChatWithLoveAppSseEmitter(String message, String chatId) {
        // 创建 SseEmitter 对象
        SseEmitter emitter = new SseEmitter(180000L); //3分钟超时
        // 获取 Flux 响应式数据流并且直接通过订阅推送给 SseEmitter
        loveApp.doChatByStream(message, chatId)
                .subscribe(
                        data -> {
                            try {
                                emitter.send(data);
                            } catch (IOException e) {
                                emitter.completeWithError( e ); // 错误时也要调佣emitter，否则会一直占用资源
                            }
                        },emitter::completeWithError, emitter::complete
                );
        //返回 SseEmitter 对象
        return emitter;
    }

    /**
     * 流式调用manus超级智能体
     * @param message：用户输入
     */
    @GetMapping(value = "/manus/chat")
    public SseEmitter doChatWithManusSseEmitter(String message) {
        // 不用通过@Resource注解获取，否则所有用户都在调用同一个 manus 实例
        HeManus heManus = new HeManus(allTools, dashscopeChatModel);
        return heManus.runStream(message);
    }

}
