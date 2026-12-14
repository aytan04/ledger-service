package com.ledger.service.kafka;


import com.ledger.service.command.dao.dto.Dto;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class KafkaProducer {


    private static final Logger logger = LoggerFactory.getLogger(KafkaProducer.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;



    private static final int MAX_RETRIES = 3;




    public void sendRequest(Dto dto, String topic) {
        sendWithRetry(dto, 0,topic);
    }

    private void sendWithRetry(Dto dto, int attempt,String topic) {
        kafkaTemplate.send(topic, dto.getIdempotencyKey(), dto)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        logger.error("Failed to send message (attempt {}): {}", attempt + 1, ex.getMessage());
                        if (attempt < MAX_RETRIES - 1) {
                            try {
                                Thread.sleep(500);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                            sendWithRetry(dto, attempt + 1,topic);
                        } else {
                            logger.error("Exceeded max retries for message with key: {}", dto.getIdempotencyKey());

                        }
                    } else {
                        logger.info("Message sent successfully with offset: {}, key: {}",
                                result.getRecordMetadata().offset(),
                                dto.getIdempotencyKey());
                    }
                });
    }


    public boolean sendRequestSync(Dto dto, Duration timeout,String topic) {
        try {
            kafkaTemplate.send(topic, dto.getIdempotencyKey(), dto) //"transaction-requests"
                    .get(timeout.toMillis(), TimeUnit.MILLISECONDS);
            logger.info("Sync send succeeded for key: {}", dto.getIdempotencyKey());
            return true;
        } catch (Exception ex) {
            logger.error("Sync send failed for key: {}, error: {}", dto.getIdempotencyKey(), ex.getMessage());
            return false;
        }
    }
}



