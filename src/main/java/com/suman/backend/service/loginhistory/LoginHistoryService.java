package com.suman.backend.service.loginhistory;

import com.suman.backend.common.UUIDGeneratorService;
import com.suman.backend.entity.LoginHistory;
import com.suman.backend.repository.LoginHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoginHistoryService {

    private final LoginHistoryRepository loginHistoryRepository;
    private final UUIDGeneratorService uuidGeneratorService;

    public Optional<LoginHistory> getLastLogin(String userId) {
        return loginHistoryRepository.findTopByUserIdOrderByLoginTimeDesc(userId);
    }

    public boolean isNewDeviceOrIp(
            String userId,
            String ipAddress,
            String device
    ) {

        return loginHistoryRepository
                .findTopByUserIdOrderByLoginTimeDesc(userId)
                .map(lastLogin ->
                        !lastLogin.getIpAddress().equals(ipAddress)
                                || !lastLogin.getDevice().equals(device)
                )
                .orElse(false);
    }

    public void saveLoginHistory(
            String userId,
            String ipAddress,
            String device,
            String location
    ) {
        String loginHistory=uuidGeneratorService.generateUUID(1);
        LoginHistory history = new LoginHistory();
        history.setId(loginHistory);
        history.setUserId(userId);
        history.setIpAddress(ipAddress);
        history.setDevice(device);
        history.setLocation(location);
        history.setLoginTime(LocalDateTime.now());

        loginHistoryRepository.save(history);
    }

    public List<LoginHistory> getLoginHistory(String userId) {
        return loginHistoryRepository.findAllByUserIdOrderByLoginTimeDesc(userId);
    }

}
