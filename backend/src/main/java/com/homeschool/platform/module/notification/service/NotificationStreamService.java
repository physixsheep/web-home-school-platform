package com.homeschool.platform.module.notification.service;

import com.homeschool.platform.module.notification.vo.NotificationVO;
import com.homeschool.platform.module.user.entity.SysUser;
import com.homeschool.platform.module.user.mapper.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationStreamService {

    private static final Logger log = LoggerFactory.getLogger(NotificationStreamService.class);
    private static final long STREAM_TIMEOUT_MS = 30 * 60 * 1000L;

    private final NotificationTicketService ticketService;
    private final SysUserMapper userMapper;
    private final Map<Long, Set<Client>> clients = new ConcurrentHashMap<>();

    public NotificationStreamService(
            NotificationTicketService ticketService,
            SysUserMapper userMapper) {
        this.ticketService = ticketService;
        this.userMapper = userMapper;
    }

    public SseEmitter connect(String ticket) {
        NotificationTicketService.TicketData ticketData = ticketService.consume(ticket);
        SseEmitter emitter = new SseEmitter(STREAM_TIMEOUT_MS);
        Client client = new Client(
                ticketData.userId(),
                ticketData.tokenVersion(),
                emitter);
        clients.computeIfAbsent(ticketData.userId(), ignored -> ConcurrentHashMap.newKeySet())
                .add(client);

        Runnable remove = () -> removeClient(client);
        emitter.onCompletion(remove);
        emitter.onTimeout(remove);
        emitter.onError(ignored -> remove.run());

        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data(Map.of(
                            "userId", ticketData.userId(),
                            "connectedAt", LocalDateTime.now().toString())));
        } catch (IOException exception) {
            remove.run();
            emitter.completeWithError(exception);
        }
        return emitter;
    }

    public void send(Long userId, NotificationVO notification) {
        Set<Client> userClients = clients.get(userId);
        if (userClients == null || userClients.isEmpty()) {
            return;
        }
        for (Client client : userClients) {
            try {
                client.emitter().send(SseEmitter.event()
                        .name("notification")
                        .data(notification));
            } catch (IOException | IllegalStateException exception) {
                removeClient(client);
                client.emitter().complete();
            }
        }
    }

    @Scheduled(fixedDelay = 25000)
    public void heartbeat() {
        for (Set<Client> userClients : clients.values()) {
            for (Client client : userClients) {
                SysUser user = userMapper.selectById(client.userId());
                if (user == null
                        || !"ENABLED".equals(user.getStatus())
                        || user.getTokenVersion() != client.tokenVersion()) {
                    removeClient(client);
                    client.emitter().complete();
                    continue;
                }
                try {
                    client.emitter().send(SseEmitter.event()
                            .name("heartbeat")
                            .data(System.currentTimeMillis()));
                } catch (IOException | IllegalStateException exception) {
                    removeClient(client);
                    client.emitter().complete();
                }
            }
        }
    }

    private void removeClient(Client client) {
        Set<Client> userClients = clients.get(client.userId());
        if (userClients == null) {
            return;
        }
        userClients.remove(client);
        if (userClients.isEmpty()) {
            clients.remove(client.userId(), userClients);
        }
    }

    private record Client(Long userId, int tokenVersion, SseEmitter emitter) {
    }
}

