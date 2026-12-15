package project.bankingtransactionservice.controller;
// Added this line2
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import project.bankingtransactionservice.dto.TransactionRequest;
import project.bankingtransactionservice.dto.TransactionResponse;
import project.bankingtransactionservice.service.TransactionService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    // add this line in the feature branch thats it.
    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> initiate(
            @Valid @RequestBody TransactionRequest request) {

        TransactionResponse response =
                service.initiateTransaction(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {

        Map<String, String> response = new HashMap<>();
        response.put("message", "Testing msg");

        return ResponseEntity.ok(response);
    }

}
