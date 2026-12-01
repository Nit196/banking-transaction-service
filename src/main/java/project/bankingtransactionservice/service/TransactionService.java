package project.bankingtransactionservice.service;

import project.bankingtransactionservice.dto.TransactionRequest;
import project.bankingtransactionservice.dto.TransactionResponse;

public interface TransactionService {

    TransactionResponse initiateTransaction(
            TransactionRequest request);
}
