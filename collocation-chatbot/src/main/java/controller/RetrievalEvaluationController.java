
package controller;

import org.springframework.web.bind.annotation.*;
import service.RetrievalEvaluationService;

@RestController
@RequestMapping("/api/evaluation")
public class RetrievalEvaluationController {

    private final RetrievalEvaluationService evaluationService;

    public RetrievalEvaluationController(
            RetrievalEvaluationService evaluationService) {

        this.evaluationService = evaluationService;
    }

    @PostMapping("/run")
    public String runEvaluation() {

        evaluationService.evaluate();

        return "Retrieval evaluation completed. "
                + "Check IntelliJ Run console for metrics.";
    }
}
