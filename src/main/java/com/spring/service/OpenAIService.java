package com.spring.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImageOptionsBuilder;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OpenAIService {

    private final ChatClient chatClient;
    // Travel guide: one-shot prompts, so no chat memory
    private final ChatClient travelChatClient;
    // Image model: Azure with the azure profile (@Primary), else the GitHub/OpenAI one
    private ImageModel imageModel;

    @Value("${app.ai.image.enabled:false}")
    private boolean imageEnabled;

    //Stateless client without memory advisor
   /* public OpenAIService(org.springframework.ai.openai.OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.builder(chatModel).build();//stateless client
    }*/
    //Stateful client with memory advisor
    public OpenAIService(ChatClient.Builder builder, ChatMemory chatMemory, ChatModel chatModel, ImageModel imageModel) {
        this.chatClient=builder.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build()).build();
        this.travelChatClient = ChatClient.create(chatModel);
        this.imageModel = imageModel;
    }

    // conversationId keeps one memory per user (the default id "default" is shared by everyone)
    public String askAnything(String question, String conversationId) {
        System.out.println("[DEBUG_LOG] Asking question: " + question);
        try {
            String content = chatClient.prompt()
                    .user(question)
                    .advisors(a -> a.param(AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId))
                    .call()
                    .content();
            System.out.println("[DEBUG_LOG] Received response");
            return content;
        } catch (Exception e) {
            System.err.println("[DEBUG_LOG] AI call failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    public String getTravelGuidance(String place, String month, String language, String budget) {
        String template = "I am planning a trip to {place} in {month} and I need some guidance. " +
                "Can you suggest some popular tourist attractions and activities? " +
                "Also, provide me with some travel tips and recommendations. " +
                "I would like to travel in {language} and my budget is {budget}.";

        PromptTemplate promptTemplate = new PromptTemplate(template);
        Map<String, Object> params = Map.of(
                "place", place,
                "month", month,
                "language", language,
                "budget", budget
        );

        String prompt = promptTemplate.render(params);
        return travelChatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }


        // NEW: Image generation using Azure Foundry
        public String generateImage(String prompt) {
            if (!isImageGenerationSupported()) {
                throw new UnsupportedOperationException(
                        "Image generation is not enabled. Check app.ai.image.enabled property.");
            }

            try {
                ImageResponse response = imageModel.call(new ImagePrompt(prompt));
                if (response != null && response.getResult() != null) {
                    // dall-e returns a URL; gpt-image models return base64 only, so show it as a data URL
                    var image = response.getResult().getOutput();
                    if (image.getUrl() != null) {
                        return image.getUrl();
                    }
                    if (image.getB64Json() != null) {
                        return "data:image/png;base64," + image.getB64Json();
                    }
                }
                throw new RuntimeException("No image generated");
            } catch (Exception e) {
                throw new RuntimeException("Image generation failed: " + e.getMessage(), e);
            }
        }

        public boolean isImageGenerationSupported() {
            return imageEnabled && imageModel != null;
        }
    }



