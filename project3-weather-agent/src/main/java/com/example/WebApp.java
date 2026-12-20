package com.example;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
@RequestMapping("/api")
public class WebApp {

    private static WeatherAgent agent;

    interface WeatherAgent {
        String chat(String userMessage);
    }

    public static void main(String[] args) {
        String apiKey = System.getenv("DASHSCOPE_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("错误：未找到环境变量 DASHSCOPE_API_KEY");
            return;
        }

        ChatLanguageModel model = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .modelName("qwen-max")
                .build();

        // 注意：这里假设你的 WeatherTool 和 TaskTool 已经被正确初始化
        agent = AiServices.builder(WeatherAgent.class)
                .chatLanguageModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                // .tools(new WeatherTool(), new TaskTool())  // 你的工具类
                .tools(new WeatherTool(), new TaskTool())
                .build();

        SpringApplication.run(WebApp.class, args);
    }

    // 接收前端发来的对话请求
    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        int maxRetry = 3;
        for (int i = 1; i <= maxRetry; i++) {
            try {
                System.out.println("chat request, len=" + message.length() + ", try=" + i);
                String reply = agent.chat(message);
                System.out.println("chat success");
                saveHistory(message, reply);
                return reply;
            } catch (Exception e) {
                System.out.println("chat failed, try=" + i + ", err=" + e.getMessage());
                if (i == maxRetry) {
                    return "抱歉，AI服务暂时不可用，请稍后再试。";
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {}
            }
        }
        return "抱歉，AI服务暂时不可用。";
    }

    private static void saveHistory(String userMsg, String aiMsg) {
        try (java.io.BufferedWriter fw = java.nio.file.Files.newBufferedWriter(
                java.nio.file.Paths.get("history.txt"),
                java.nio.charset.StandardCharsets.UTF_8,
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND)) {
            fw.write("用户: " + userMsg + "\n");
            fw.write("Agent: " + aiMsg + "\n---\n");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/history")
    public String history() {
        try {
            java.nio.file.Path p = java.nio.file.Paths.get("history.txt");
            if (!java.nio.file.Files.exists(p)) {
                return "暂无历史记录";
            }
            return new String(java.nio.file.Files.readAllBytes(p), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
            return "读取历史失败: " + e.getMessage();
        }
    }
}