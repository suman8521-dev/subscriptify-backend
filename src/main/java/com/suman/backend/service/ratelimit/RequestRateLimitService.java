package com.suman.backend.service.ratelimit;

import com.suman.backend.entity.RequestRateLimitRecord;
import com.suman.backend.repository.RequestRateLimitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class RequestRateLimitService {

    private final RequestRateLimitRepository repository;

    public RequestRateLimitService(RequestRateLimitRepository repository) {
        this.repository = repository;
    }

    public Optional<RequestRateLimitRecord> getRequestRTLRecord(String sessionId, String urlPath) {
        return repository.findBySessionIdAndUrlPath(sessionId, urlPath);
    }

    @Transactional
    public RequestRateLimitRecord createRequestRTLRecord(
            String sessionId,
            String urlPath,
            String urlType,
            Long hitCount,
            int durationInMinutes) {

        RequestRateLimitRecord record = new RequestRateLimitRecord();
        record.setSessionId(sessionId);
        record.setUrlPath(urlPath);
        record.setUrlType(urlType);
        record.setHitCount(hitCount);
        record.setTtl(Instant.now().getEpochSecond() + (durationInMinutes * 60L));

        return repository.save(record);
    }

    @Transactional
    public RequestRateLimitRecord updateRequestRTLRecord(RequestRateLimitRecord record) {
        return repository.save(record);
    }

    @Transactional
    public void deleteRequestRTLRecord(RequestRateLimitRecord record) {
        repository.delete(record);
    }

    /**
     * Generic rate limit check
     *
     * @param sessionId        User session identifier (IP / token)
     * @param urlPath          API endpoint identifier
     * @param maxHits          Maximum allowed hits within duration
     * @param durationMinutes  Time window in minutes
     */
    public void checkRateLimit(String sessionId, String urlPath, int maxHits, int durationMinutes) {
        long now = Instant.now().getEpochSecond();

        var recordOpt = getRequestRTLRecord(sessionId, urlPath);

        if (recordOpt.isEmpty() || now > recordOpt.get().getTtl()) {
            // Record not exists or expired -> create new
            createRequestRTLRecord(sessionId, urlPath, "PUBLIC", 1L, durationMinutes);
            return;
        }

        var record = recordOpt.get();
        if (record.getHitCount() >= maxHits) {
            throw new RuntimeException(
                    "Rate limit exceeded. Only " + maxHits + " requests allowed per " + durationMinutes + " minute(s).");
        }

        // Increment hit count
        record.setHitCount(record.getHitCount() + 1);
        updateRequestRTLRecord(record);
    }

    /**
     * Convenience method with default limit (3 hits / 1 min)
     */
    public void checkRateLimit(String sessionId, String urlPath) {
        checkRateLimit(sessionId, urlPath, 3, 1);
    }
}
