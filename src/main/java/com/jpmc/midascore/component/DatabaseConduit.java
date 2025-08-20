package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class DatabaseConduit {
    private final UserRepository userRepository;
    private final RestTemplate restTemplate;

    public DatabaseConduit(UserRepository userRepository, RestTemplate restTemplate) {
        this.userRepository = userRepository;
        this.restTemplate = restTemplate;
    }

    public void save(UserRecord userRecord) {
        userRepository.save(userRecord);
    }

    public UserRecord findById(long id) {
        return userRepository.findById(id);
    }

    public void applyTransaction(Transaction transaction) {
        UserRecord sender = userRepository.findById(transaction.getSenderId());
        UserRecord recipient = userRepository.findById(transaction.getRecipientId());
        if (sender == null || recipient == null) {
            return;
        }

        float amount = transaction.getAmount();
        if (sender.getBalance() < amount) {
            return;
        }

        // Call Incentive API
        try {
            Incentive incentive = restTemplate.postForObject("http://localhost:8080/incentive", transaction, Incentive.class);
            float incentiveAmount = incentive != null ? Math.max(0f, incentive.getAmount()) : 0f;
            transaction.setIncentive(incentiveAmount);

            sender.setBalance(sender.getBalance() - amount);
            recipient.setBalance(recipient.getBalance() + amount + incentiveAmount);
            userRepository.save(sender);
            userRepository.save(recipient);
        } catch (Exception e) {
            // In case of API failure, process without incentive
            sender.setBalance(sender.getBalance() - amount);
            recipient.setBalance(recipient.getBalance() + amount);
            userRepository.save(sender);
            userRepository.save(recipient);
        }
    }
}
