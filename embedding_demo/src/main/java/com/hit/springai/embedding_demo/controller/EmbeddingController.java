package com.hit.springai.embedding_demo.controller;

import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/ai")
public class EmbeddingController {

    @Autowired
    private ZhiPuAiChatModel chatModel;
    @Autowired
    private ZhiPuAiEmbeddingModel embeddingModel;
    @RequestMapping("/embed")
    public Map<String, float[]> embed(@RequestParam(value = "message",defaultValue = "你好") String message)
    {
        float[] embed = embeddingModel.embed(message);
        return Map.of(message,embed);
    }
}
