package project.bankingtransactionservice.service.impl;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import project.bankingtransactionservice.dto.TransactionRequest;
import project.bankingtransactionservice.dto.TransactionResponse;
import project.bankingtransactionservice.entity.Transaction;
import project.bankingtransactionservice.repository.TransactionRepository;
import project.bankingtransactionservice.service.TransactionService;

import java.util.UUID;

@Service
public class TransactionServiceImpl
        implements TransactionService {

    private final TransactionRepository repository;

    public TransactionServiceImpl(
            TransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public TransactionResponse initiateTransaction(
            TransactionRequest request) {

        if (request.getSourceAccount()
                .equals(request.getDestinationAccount())) {
            throw new IllegalArgumentException(
                    "Source and destination accounts cannot be same");
        }

        Transaction txn = new Transaction();

        txn.setTransactionId(UUID.randomUUID().toString());
        txn.setSourceAccount(request.getSourceAccount());
        txn.setDestinationAccount(request.getDestinationAccount());
        txn.setAmount(request.getAmount());
        txn.setCurrency(request.getCurrency());
        txn.setStatus("INITIATED");

        Transaction saved = repository.save(txn);

        return new TransactionResponse(
                saved.getTransactionId(),
                saved.getStatus(),
                "Transaction initiated successfully"
        );
    }
}
