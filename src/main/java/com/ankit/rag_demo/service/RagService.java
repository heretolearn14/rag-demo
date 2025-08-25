package com.ankit.rag_demo.service;

import com.ankit.rag_demo.model.Answer;
import com.ankit.rag_demo.model.Question;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;


@Service
public class RagService {

    private static final Logger logger = LoggerFactory.getLogger(RagService.class);

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public RagService(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.chatClient = chatClientBuilder.build();
        this.vectorStore = vectorStore;
    }

    public Answer askQuestion(Question question){
        logger.info("Processing question: {}", question.question());

        try{
            return askWithAdvisor(question);
        }
        catch(Exception e){
            logger.error("Error processing question", e);
            return new Answer("Sorry, I encountered an error while processing your question.");
        }
    }

    private Answer askWithAdvisor(Question question){
        ChatResponse response = chatClient.prompt()
                .advisors(new QuestionAnswerAdvisor(vectorStore))
                .user(question.question())
                .call()
                .chatResponse();

        if(response != null) {
            String answer = response.getResult().getOutput().getText();
            return new Answer(answer);
        }

        return new Answer("Sorry, I couldn't find an answer to your question.");

    }
}
