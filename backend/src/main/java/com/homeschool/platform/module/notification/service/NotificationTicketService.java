package com.homeschool.platform.module.notification.service;

import com.homeschool.platform.common.exception.BusinessException;
import com.homeschool.platform.module.notification.vo.StreamTicketVO;
import com.homeschool.platform.security.UserPrincipal;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationTicketService {

    private static final long TICKET_SECONDS = 60;
    private final Map<String, TicketData> tickets = new ConcurrentHashMap<>();

    public StreamTicketVO create(UserPrincipal principal) {
        cleanupExpired();
        String ticket = UUID.randomUUID().toString().replace("-", "");
        tickets.put(ticket, new TicketData(
                principal.getUserId(),
                principal.getUsername(),
                principal.getTokenVersion(),
                Instant.now().plusSeconds(TICKET_SECONDS)));
        return new StreamTicketVO(ticket, TICKET_SECONDS);
    }

    public TicketData consume(String ticket) {
        TicketData data = tickets.remove(ticket);
        if (data == null || data.expiresAt().isBefore(Instant.now())) {
            throw new BusinessException(401, "即时通知凭证无效或已过期");
        }
        return data;
    }

    private void cleanupExpired() {
        Instant now = Instant.now();
        tickets.entrySet().removeIf(entry -> entry.getValue().expiresAt().isBefore(now));
    }

    public record TicketData(
            Long userId,
            String username,
            int tokenVersion,
            Instant expiresAt) {
    }
}

