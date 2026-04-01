package ru.championship.joinreal.event.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.event.dto.creatorsub.CreatorSubscriptionListResponse;
import ru.championship.joinreal.event.dto.creatorsub.SubscriberListResponse;
import ru.championship.joinreal.event.dto.creatorsub.SubscriptionCheckResponse;
import ru.championship.joinreal.event.service.EventService;

@RestController
@RequestMapping("/event-subscription")
@Tag(name = "Event Subscriptions", description = "Подписки на криэйторов мероприятий")
@Slf4j
@RequiredArgsConstructor
public class EventSubscriptionController {

    private final EventService eventService;

    @PostMapping("/{creatorId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Подписаться на криэйтора")
    @ApiResponse(responseCode = "200", description = "Подписка создана")
    @ApiResponse(responseCode = "409", description = "Уже подписан")
    public ResponseEntity<Void> subscribe(@AuthenticationPrincipal String userId,
                                          @PathVariable Long creatorId) {
        Long subscriberId = Long.valueOf(userId);
        eventService.subscribeToCreator(subscriberId, creatorId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{creatorId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Отписаться от криэйтора")
    public ResponseEntity<Void> unsubscribe(@AuthenticationPrincipal String userId,
                                            @PathVariable Long creatorId) {
        Long subscriberId = Long.valueOf(userId);
        eventService.unsubscribeFromCreator(subscriberId, creatorId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{creatorId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Проверить подписку")
    public ResponseEntity<SubscriptionCheckResponse> check(@AuthenticationPrincipal String userId,
                                                           @PathVariable Long creatorId) {
        Long subscriberId = Long.valueOf(userId);
        boolean subscribed = eventService.isSubscribedToCreator(subscriberId, creatorId);
        return ResponseEntity.ok(new SubscriptionCheckResponse(subscribed));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить все мои подписки")
    public ResponseEntity<CreatorSubscriptionListResponse> getMySubscriptions(
            @AuthenticationPrincipal String userId,
            @RequestParam(required = false) Long start,
            @RequestParam(defaultValue = "20") Integer count) {
        Long subscriberId = Long.valueOf(userId);
        return ResponseEntity.ok(eventService.getMyCreatorSubscriptions(subscriberId, start, count));
    }

    @GetMapping("/subscribers")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить всех моих подписчиков")
    public ResponseEntity<SubscriberListResponse> getMySubscribers(
            @AuthenticationPrincipal String userId,
            @RequestParam(required = false) Long start,
            @RequestParam(defaultValue = "20") Integer count) {
        Long creatorId = Long.valueOf(userId);
        return ResponseEntity.ok(eventService.getSubscribersForCreator(creatorId, start, count));
    }
}