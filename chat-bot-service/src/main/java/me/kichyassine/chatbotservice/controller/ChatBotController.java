package me.kichyassine.chatbotservice.controller;

import lombok.RequiredArgsConstructor;
import me.kichyassine.chatbotservice.service.ChatBotService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat-bot-service")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChatBotController {

    private final ChatBotService chatBotService;

    @GetMapping("/chat")
    public String chat(
            @RequestParam("message") String message,
            @RequestParam(value = "conversationId", defaultValue = "default") String conversationId) {
        return chatBotService.chat(message, conversationId);
    }

    @GetMapping(value = "/chatStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(
            @RequestParam("message") String message,
            @RequestParam(value = "conversationId", defaultValue = "default") String conversationId) {
        return chatBotService.chatStream(message, conversationId);
    }

    @ExceptionHandler(Exception.class)
    public String handleAllExceptions(Exception e) {
        return "Error: " + e.getMessage();
    }
}
