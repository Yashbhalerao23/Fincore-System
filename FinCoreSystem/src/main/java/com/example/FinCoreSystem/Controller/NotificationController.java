package com.example.FinCoreSystem.Controller;

import com.example.FinCoreSystem.Dto.Request.NotificationRequestDto;
import com.example.FinCoreSystem.Dto.Response.NotificationResponseDto;
import com.example.FinCoreSystem.Mapper.ResponseMapper;
import com.example.FinCoreSystem.Services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    public NotificationResponseDto create(@RequestBody NotificationRequestDto dto) {
        return ResponseMapper.toNotificationResponse(notificationService.createNotification(dto));
    }

    @GetMapping("/{notificationId}")
    public NotificationResponseDto getById(@PathVariable Long notificationId) {
        return ResponseMapper.toNotificationResponse(notificationService.getNotification(notificationId));
    }

    @GetMapping
    public List<NotificationResponseDto> getAll() {
        return notificationService.getAllNotifications().stream()
                .map(ResponseMapper::toNotificationResponse)
                .toList();
    }

    @GetMapping("/user/{userId}")
    public List<NotificationResponseDto> getByUser(@PathVariable Long userId) {
        return notificationService.getNotificationsByUser(userId).stream()
                .map(ResponseMapper::toNotificationResponse)
                .toList();
    }

    @GetMapping("/status/{status}")
    public List<NotificationResponseDto> getByStatus(@PathVariable String status) {
        return notificationService.getNotificationsByStatus(status).stream()
                .map(ResponseMapper::toNotificationResponse)
                .toList();
    }

    @PutMapping("/{notificationId}/status")
    public NotificationResponseDto updateStatus(@PathVariable Long notificationId, @RequestParam String status) {
        return ResponseMapper.toNotificationResponse(notificationService.updateStatus(notificationId, status));
    }

    @DeleteMapping("/{notificationId}")
    public String delete(@PathVariable Long notificationId) {
        notificationService.deleteNotification(notificationId);
        return "Notification deleted successfully";
    }
}
