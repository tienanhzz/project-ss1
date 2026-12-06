
package service;

import com.google.genai.Client;
import com.google.genai.types.EmbedContentResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {

    private final Client client;

    private static final String EMBEDDING_MODEL =
            "gemini-embedding-001";

    public EmbeddingService(
            @Value("${gemini.api-key}") String apiKey) {

        this.client = Client.builder()
                .apiKey(apiKey)
                .build();
    }

    public List<Float> embedText(String text) {

        EmbedContentResponse response =
                client.models.embedContent(
                        EMBEDDING_MODEL,
                        text,
                        null
                );

        return response.embeddings()
                .orElseThrow(() ->
                        new RuntimeException("No embedding returned"))
                .get(0)
                .values()
                .orElseThrow(() ->
                        new RuntimeException("No embedding values returned"));
    }
}
