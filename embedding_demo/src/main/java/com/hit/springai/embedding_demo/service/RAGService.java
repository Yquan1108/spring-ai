package com.hit.springai.embedding_demo.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class RAGService {
    private EmbeddingModel embeddingModel;
    private ChatClient chatClient;
    List<float[]> vectors=new ArrayList<>();
    List<String> docs = new ArrayList<>();
    //1.知识库读取进行向量化

    public RAGService(ZhiPuAiEmbeddingModel embeddingModel, ChatClient.Builder builder ) throws IOException {
        this.embeddingModel = embeddingModel;
        this.chatClient = builder.build();
        ClassPathResource res = new ClassPathResource("古代诗歌常用意象知识库.txt");
        String content = new String(res.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        String[] splits = content.split("##");

        for (String s : splits) {
            docs.add(s);
            float[] embed = this.embeddingModel.embed(s);
            vectors.add(embed);
        }
    }

    public String ask(String question) {
        float[] embed = embeddingModel.embed(question);
        float sim1=-1,sim2=-1;
        int index1=-1,index2=-1;
        for(int i=0;i<vectors.size();i++){
            float sim = (float) cosineSimilarity(vectors.get(i),embed);
            if(sim>sim1){
                sim2=sim1;
                sim1=sim;
                index2=index1;
                index1=i;
            }else if(sim>sim2){
                sim2=sim;
                index2=i;
            }
        }

        String context = docs.get(index1)+(index2>0?"\n---------\n"+docs.get(index2):"");
        String prompt = "以下是知识内容：\n"+context+"\n请基于知识库内容回答用户问题";
        String resp = chatClient.prompt(prompt)
                .system("你是知识助手，请结合上下文回答用户问题")
                .user(question)
                .call()//调用call像model发送消息
                .content();//接收返回的内容
        return resp;
    }

    //余弦相似度计算
    private double cosineSimilarity(float[] a, float[] b) {
        double dot=0,na=0,nb=0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return dot/(Math.sqrt(na)*Math.sqrt(nb));
    }
}
