package com.visioners.civic.ml;

import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import io.jsonwebtoken.io.IOException;
// import io.netty.handler.codec.http.HttpHeaders;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.mock.web.MockMultipartFile;

@Service
@RequiredArgsConstructor
public class MLService {

    private final WebClient webClient = WebClient.builder()
            .exchangeStrategies(ExchangeStrategies.builder()
                    .codecs(configurer -> configurer.defaultCodecs()
                            .maxInMemorySize(10 * 1024 * 1024)) // 10MB buffer
                    .build())
            .build();
    // URL to Python API
    private final String PYTHON_API_BASE = "http://10.199.128.126:8000";

    public ValidateAndRouteResponse validateAndRouteImage(MultipartFile imageFile, String description) throws java.io.IOException {
    RestTemplate restTemplate = new RestTemplate(); // Or inject it
    String url = "http://10.199.128.126:8000/validate_and_route/";
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);
    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    
    // Use ByteArrayResource with filename override to ensure Python sees it as a file
    if (imageFile != null && !imageFile.isEmpty()) {
        try {
            ByteArrayResource fileResource = new ByteArrayResource(imageFile.getBytes()) {
                @Override
                public String getFilename() {
                    return imageFile.getOriginalFilename();
                }
            };
            body.add("image", fileResource);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    if (description != null) {
        body.add("description", description);
    }
    HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
    return restTemplate.postForObject(url, requestEntity, ValidateAndRouteResponse.class);
}

public MultipartFile privacyMask(MultipartFile image) throws IOException {
        return webClient.post()
                .uri(PYTHON_API_BASE + "/privacy_blur/") // Check if your URL is /api/ or just /
                // REMOVED: .contentType(...)
                .body(BodyInserters.fromMultipartData("image", image.getResource()))
                .retrieve()
                .bodyToMono(byte[].class)
                .map(bytes -> new MockMultipartFile(
                        "file", "blurred.jpg", "image/jpeg", bytes))
                .block();
    }

}
