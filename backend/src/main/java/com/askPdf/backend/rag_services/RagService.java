package com.askPdf.backend.rag_services;


import com.askPdf.backend.exception.RagServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.http.HttpHeaders;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RagService {
    private final RestTemplate restTemplate;
    private static final String RAG_BASE_URL = "http://localhost:8000";

    public void ingestDocument(MultipartFile file,String document_id,String username){
        try{
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String,Object> body = new LinkedMultiValueMap<>();
            body.add("file", new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            });
            body.add("document_id", document_id);
            body.add("username", username);

            HttpEntity<MultiValueMap<String, Object>> request =
                    new HttpEntity<>(body, headers);

            restTemplate.postForObject(
                    RAG_BASE_URL + "/rag/ingest",
                    request,
                    String.class
            );

        } catch (Exception e) {
            throw new RagServiceException("Failed to process the document",e);
        }
    }

    public String askRag(String documentId , String question, String username){

        try{
            Map<String,String> json = new HashMap<>();
            json.put("document_id",documentId);
            json.put("question",question);
            json.put("username",username);

            @SuppressWarnings("unchecked")
                    Map<String,String> response = restTemplate.
                                        postForObject(
                                                RAG_BASE_URL+ "/rag/ask",
                                                json,
                                                Map.class
                                        );

            return response !=null ? response.get("answer") : "No response";
        } catch (RuntimeException e) {
            throw new RagServiceException("Rag returned an empty answer",e);
        }


    }

    public void deleteDocument(String documentId, String username) {
        try {
            Map<String, String> body = new HashMap<>();
            body.put("document_id", documentId);
            body.put("username", username);

            HttpEntity<Map<String, String>> request =
                    new HttpEntity<>(body);

            restTemplate.exchange(
                    RAG_BASE_URL + "/rag/delete",
                    org.springframework.http.HttpMethod.DELETE,
                    request,
                    String.class
            );

        } catch (Exception e) {
            throw new RagServiceException("Failed to delete",e);
        }
    }

}
