package com.spring.config;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.openai.api.OpenAiImageApi;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

// Only with --spring.profiles.active=azure. Its beans are @Primary, so they win over GitHub/OpenAI.
@Configuration
@Profile("azure")
public class AzureFoundryConfig {

    @Value("${azure.foundry.endpoint}")
    private String endpoint;  // Full URL: https://spring-ai-app-02.openai.azure.com/projName

    @Value("${azure.foundry.api-key}")
    private String apiKey;

    @Value("${azure.foundry.chat.deployment:gpt-4o}")
    private String chatDeployment;

    @Value("${azure.foundry.chat.temperature:0.7}")
    private Double temperature;

    @Value("${azure.foundry.chat.max-tokens:2000}")
    private Integer maxTokens;

    @Value("${azure.foundry.image.deployment:dall-e-3}")
    private String imageDeployment;

    @Value("${azure.foundry.image.size:1024x1024}")
    private String imageSize;

    @Bean
    @Primary
    public OpenAiApi azureFoundryChatApi() {
        String completionsPath = "/openai/deployments/" + chatDeployment + "/chat/completions?api-version=2024-02-15-preview";

        RestClient.Builder restClientBuilder = RestClient.builder()
                .baseUrl(endpoint)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

        return OpenAiApi.builder()
                .baseUrl(endpoint)
                .apiKey(apiKey)
                .completionsPath(completionsPath)
                .restClientBuilder(restClientBuilder)
                .responseErrorHandler(RetryUtils.DEFAULT_RESPONSE_ERROR_HANDLER)
                .build();
    }

    @Bean
    @Primary
    public ChatModel azureFoundryChatModel(OpenAiApi azureFoundryChatApi) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(chatDeployment)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .build();
        return new OpenAiChatModel(azureFoundryChatApi, options);
    }

    @Bean
    public OpenAiImageApi azureFoundryImageApi() {
        return new OpenAiImageApi(endpoint, apiKey, RestClient.builder());
    }

    @Bean
    @Primary
    public ImageModel azureFoundryImageModel(OpenAiImageApi azureFoundryImageApi) {
        return new OpenAiImageModel(azureFoundryImageApi);
    }
}