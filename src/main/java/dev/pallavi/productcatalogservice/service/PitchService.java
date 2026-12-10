package dev.pallavi.productcatalogservice.service;

import dev.pallavi.productcatalogservice.dto.GroqPitchResponseDto;
import dev.pallavi.productcatalogservice.model.Product;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;





@Service
@Slf4j
public class PitchService {

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL_NAME = "openai/gpt-oss-20b";
    private static final String SYSTEM_PROMPT = "You are a marketing copywriter for ShopNest, " +
            "an online store. You write short push notifications that make people want to open the App.";

    private final RestTemplate restTemplate;
    private final String apiKey;

    public PitchService(RestTemplateBuilder restTemplateBuilder,
                        @Value("${groq.api-key}")String apiKey) {
        this.restTemplate = restTemplateBuilder.build();
        this.apiKey = apiKey;
    }


    public String generatePitch(Product product){
         try{
             HttpHeaders headers = new HttpHeaders();
             headers.setBearerAuth(apiKey);
             headers.setContentType(MediaType.APPLICATION_JSON);
             // 3rd party LLM call fails
             Map<String, Object> body = Map.of(
                     "model",MODEL_NAME,
                     "reasoning_effort", "low",
                     "max_completion_tokens", 300,
                     "messages", List.of(
                          Map.of("role", "system", "content", SYSTEM_PROMPT),
                          Map.of("role", "user", "content", buildPrompt(product))));

             ResponseEntity<GroqPitchResponseDto> response = restTemplate.postForEntity(GROQ_URL,
                     new HttpEntity<>(body,headers), GroqPitchResponseDto.class);

             if(response.getStatusCode().is2xxSuccessful() && response.hasBody()){
                 return response.getBody().getChoices().get(0).getMessage().getContent();
             }
             throw new IllegalArgumentException("Pitch couldnt be generated");
         }
         catch(Exception e){
             log.warn("Error in LLM cal"+ e.getMessage());

             return "New arrival: " + product.getName() +
                     " for just $" + product.getPrice() + ". Check it out!";
         }
    }

    private String buildPrompt(Product product) {
        return """
                Write ONE push notification for this product.
                Rules:
                -Maximum 25 words.
                -Mention the price.
                -At most one emoji.
                -No hashtags.
                -Reply with only the notification text.
                
                Product: %s
                Category: %s
                Price: $%s
                Details: %s""".formatted(product.getName(),product.getCategory().getName(),
                product.getPrice(), product.getDescription());
    }
}
