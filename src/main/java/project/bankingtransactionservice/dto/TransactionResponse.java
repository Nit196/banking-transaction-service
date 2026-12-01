package project.bankingtransactionservice.dto;

public class TransactionResponse {

    private String transactionId;
    private String status;
    private String message;

    public TransactionResponse(
            String transactionId,
            String status,
            String message) {

        this.transactionId = transactionId;
        this.status = status;
        this.message = message;
    }

    // Getters and setters
}
