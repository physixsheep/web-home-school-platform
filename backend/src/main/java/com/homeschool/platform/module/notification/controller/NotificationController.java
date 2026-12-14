package com.homeschool.platform.module.notification.controller;

import com.homeschool.platform.common.api.ApiResponse;
import com.homeschool.platform.common.api.PageResponse;
import com.homeschool.platform.module.notification.dto.NotificationQuery;
import com.homeschool.platform.module.notification.service.NotificationService;
import com.homeschool.platform.module.notification.service.NotificationStreamService;
import com.homeschool.platform.module.notification.service.NotificationTicketService;
import com.homeschool.platform.module.notification.vo.NotificationVO;
import com.homeschool.platform.module.notification.vo.StreamTicketVO;
import com.homeschool.platform.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@Tag(name = "即时通知")
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationTicketService ticketService;
    private final NotificationStreamService streamService;

    public NotificationController(
            NotificationService notificationService,
            NotificationTicketService ticketService,
            NotificationStreamService streamService) {
        this.notificationService = notificationService;
        this.ticketService = ticketService;
        this.streamService = streamService;
    }

    @Operation(summary = "签发一次性 SSE 连接凭证")
    @PostMapping("/ticket")
    public ApiResponse<StreamTicketVO> ticket(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success(ticketService.create(principal));
    }

    @Operation(summary = "建立即时通知 SSE 连接")
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String ticket) {
        return streamService.connect(ticket);
    }

    @Operation(summary = "分页查询当前用户通知")
    @GetMapping
    public ApiResponse<PageResponse<NotificationVO>> page(
            NotificationQuery query,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success(notificationService.page(query, principal));
    }

    @Operation(summary = "查询当前用户未读通知数量")
    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unreadCount(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success(Map.of(
                "count",
                notificationService.unreadCount(principal)));
    }

    @Operation(summary = "标记单条通知已读")
    @PostMapping("/{notificationId}/read")
    public ApiResponse<Void> markRead(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        notificationService.markRead(notificationId, principal);
        return ApiResponse.success();
    }

    @Operation(summary = "标记当前用户全部通知已读")
    @PostMapping("/read-all")
    public ApiResponse<Void> markAllRead(
            @AuthenticationPrincipal UserPrincipal principal) {
        notificationService.markAllRead(principal);
        return ApiResponse.success();
    }
}

