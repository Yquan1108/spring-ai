package com.hit.springai.embedding_demo.controller;

import com.hit.springai.embedding_demo.service.RAGService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class RAGController {
    @Autowired
    private RAGService ragService;
    @RequestMapping("/ask")
    public String ask(@RequestParam(value = "question",defaultValue = "我有个问题") String question) {
        String resp = ragService.ask(question);
        return resp;
    }
}
