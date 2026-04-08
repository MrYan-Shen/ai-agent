package com.hechang.aiagent.agent;

import cn.hutool.core.util.StrUtil;
import com.hechang.aiagent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.ArrayList;
import java.util.List;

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
