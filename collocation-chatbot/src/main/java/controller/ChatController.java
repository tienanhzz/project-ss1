
package controller;

import dto.ChatRequest;
import dto.ChatResponse;
import service.ChatService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {

        String sessionId = request.getSessionId();

        if (sessionId == null || sessionId.isBlank()) {
            sessionId = UUID.randomUUID().toString();
        }

        String reply = chatService.generateResponse(
                sessionId,
                request.getMessage()
        );

        return new ChatResponse(sessionId, reply);
    }
}
