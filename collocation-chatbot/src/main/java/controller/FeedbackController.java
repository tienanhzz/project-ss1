package controller;

import dto.FeedbackRequest;
import dto.FeedbackResponse;
import service.FeedbackService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public FeedbackResponse submitFeedback(
            @RequestBody FeedbackRequest request) {

        return feedbackService.evaluateAnswer(request);
    }
}