package com.hechang.aiagent.agent;

import cn.hutool.core.util.StrUtil;
import com.hechang.aiagent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 代理类
 * 为什么要定义成抽象类？
 * 1. 抽象类可以定义抽象方法，子类必须实现抽象方法
 * 2. 抽象类可以定义抽象属性，子类必须实现抽象属性
 * 3. 抽象类可以定义抽象方法，抽象方法不能有实现，子类必须实现抽象方法
 */
@Data
@Slf4j
public abstract class BaseAgent {

    //核心属性
    private String Name;

    //提示词
    private String SystemPrompt;
    private String NextStepPrompt;

    //状态
    private AgentState state = AgentState.IDLE;

    //执行步骤控制
    private int currentStep = 0;
    private int maxStep = 10;

    //LLM
    private ChatClient chatClient;

    // Memory记忆（需要自主维护会话上下文）
    private List<Message> messageList= new ArrayList<>();

    /**
     * 运行代理
     * @param userPrompt：用户提示词
     */
    public String run(String userPrompt) {
        //基础效验
        if (this.state != AgentState.IDLE){
            throw new RuntimeException("代理正在运行中，请勿重复运行");
        }
        if (StrUtil.isBlank(userPrompt)){
            throw new RuntimeException("请输入用户提示词");
        }
        //执行，更改状态
        this.state = AgentState.RUNNING;
        //记录消息上下文
        messageList.add(new UserMessage(userPrompt));

        List<String> results = new ArrayList<>();
        //循环执行
        try {
            for (int i = 0; i < maxStep && state != AgentState.FINISHED; i++) {
                int stepNumber = i + 1;
                currentStep = stepNumber;
                log.info("目前第{}步：{}", stepNumber, NextStepPrompt);
                //执行单个步骤
                String stepResult = step();
                String result = "Step" + stepNumber + ": " + stepResult;
                results.add(result);
            }
            //检查是否超出步骤限制
            if (currentStep >= maxStep){
                this.state = AgentState.FINISHED;
                results.add("超出最大步骤"+ maxStep +"限制，已结束");
            }
        } catch (Exception e) {
            this.state = AgentState.ERROR;
            log.error("代理执行出错：{}", e.getMessage(), e);
            throw new RuntimeException(e);
        }finally {
            //清理资源
            clear();
        }

        //返回结果
        return String.join("\n", results);

    }

    /**
     * 运行代理，流式输出
     * @param userPrompt：用户提示词
     */
    public SseEmitter runStream(String userPrompt) {
        // 创建 SseEmitter 对象
        SseEmitter emitter = new SseEmitter(300000L); //5分钟超时
        // *****使用线程异步处理 (如果不加异步处理，可能SseEmitter对象一直没有返回出去)
        CompletableFuture.runAsync(() -> {
            try {
                //基础效验
                if (this.state != AgentState.IDLE){
                    emitter.send("错误：无法从状态运行代理："+this.state);
                    emitter.complete();
                    return;
                }
                if (StrUtil.isBlank(userPrompt)){
                    emitter.send("错误：不能使用空提示词运行代理"+this.state);
                    emitter.complete();
                    return;
                }
                //执行，更改状态
                this.state = AgentState.RUNNING;
                //记录消息上下文
                messageList.add(new UserMessage(userPrompt));

                List<String> results = new ArrayList<>();
                //循环执行
                for (int i = 0; i < maxStep && state != AgentState.FINISHED; i++) {
                    int stepNumber = i + 1;
                    currentStep = stepNumber;
                    log.info("目前第 {} 步：{}", stepNumber, NextStepPrompt);
                    //执行单个步骤
                    String stepResult = step();
                    String result = "Step" + stepNumber + ": " + stepResult;
                    results.add(result);
                    //输出每一步的结果到sse
                    emitter.send(result);
                }
                //检查是否超出步骤限制
                if (currentStep >= maxStep){
                    this.state = AgentState.FINISHED;
                    results.add("超出最大步骤"+ maxStep +"限制，已结束");
                    emitter.send("执行结束，超出最大步骤"+ maxStep +"限制");
                }
                // *****注意：完成时一定要有complete()方法，否则SseEmitter对象永远不会返回出去
                emitter.complete();
            } catch (Exception e) {
                this.state = AgentState.ERROR;
                log.error("代理执行出错：{}", e.getMessage(), e);
                try {
                    emitter.send("执行出错："+e.getMessage());
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
                throw new RuntimeException(e);
            }finally {
                //清理资源
                clear();
            }
        });
        // 设置超时回调
        emitter.onTimeout(() -> {
            this.state = AgentState.ERROR;
            this.clear();
            log.warn("SSE connection timeout");
        });
        // 设置完成回调
        emitter.onCompletion(() -> {
            if (this.state == AgentState.RUNNING) {
                this.state = AgentState.FINISHED;
            }
            this.clear();
            log.info("SSE connection completed");
        });
        //返回结果
        return emitter;
    }


    /**
     * 定义单个步骤
     */
    public abstract String step();

    /**
     * 清理资源
     */
    protected void clear() {
        //子类可重写此方法实现清理资源
    }

}
