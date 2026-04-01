package ru.championship.joinreal.event.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
    @Operation(summary = "Подписаться на криэйтора", description = "Создаёт подписку текущего пользователя на указанного криэйтора")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Подписка успешно создана"),
            @ApiResponse(responseCode = "400", description = "Нельзя подписаться на самого себя"),
            @ApiResponse(responseCode = "409", description = "Вы уже подписаны на этого криэйтора")
    })
    public ResponseEntity<Void> subscribe(@AuthenticationPrincipal String userId,
                                          @PathVariable Long creatorId) {
        Long subscriberId = Long.valueOf(userId);
        log.info("User {} is subscribing to creator {}", subscriberId, creatorId);

        eventService.subscribeToCreator(subscriberId, creatorId);
        log.info("User {} successfully subscribed to creator {}", subscriberId, creatorId);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{creatorId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Отписаться от криэйтора", description = "Удаляет подписку текущего пользователя")
    @ApiResponse(responseCode = "200", description = "Подписка успешно удалена")
    public ResponseEntity<Void> unsubscribe(@AuthenticationPrincipal String userId,
                                            @PathVariable Long creatorId) {
        Long subscriberId = Long.valueOf(userId);
        log.info("User {} is unsubscribing from creator {}", subscriberId, creatorId);

        eventService.unsubscribeFromCreator(subscriberId, creatorId);
        log.info("User {} successfully unsubscribed from creator {}", subscriberId, creatorId);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{creatorId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Проверить наличие подписки", description = "Проверяет, подписан ли текущий пользователь на указанного криэйтора")
    @ApiResponse(responseCode = "200", description = "Статус подписки успешно получен")
    public ResponseEntity<SubscriptionCheckResponse> check(@AuthenticationPrincipal String userId,
                                                           @PathVariable Long creatorId) {
        Long subscriberId = Long.valueOf(userId);
        log.info("User {} is checking subscription to creator {}", subscriberId, creatorId);

        boolean subscribed = eventService.isSubscribedToCreator(subscriberId, creatorId);

        log.info("Subscription check for user {} to creator {}: {}", subscriberId, creatorId, subscribed);

        return ResponseEntity.ok(new SubscriptionCheckResponse(subscribed));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить все мои подписки", description = "Возвращает список криэйторов, на которых подписан текущий пользователь")
    @ApiResponse(responseCode = "200", description = "Список моих подписок успешно получен")
    public ResponseEntity<CreatorSubscriptionListResponse> getMySubscriptions(
            @AuthenticationPrincipal String userId,
            @RequestParam(required = false) Long start,
            @RequestParam(defaultValue = "20") Integer count) {

        Long subscriberId = Long.valueOf(userId);
        log.info("User {} is fetching their creator subscriptions (start: {}, count: {})",
                subscriberId, start, count);

        CreatorSubscriptionListResponse response = eventService.getMyCreatorSubscriptions(subscriberId, start, count);

        log.info("Returned {} creator subscriptions for user {}", response.getSubscriptions().size(), subscriberId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/subscribers")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить всех моих подписчиков", description = "Возвращает список пользователей, которые подписаны на текущего пользователя")
    @ApiResponse(responseCode = "200", description = "Список моих подписчиков успешно получен")
    public ResponseEntity<SubscriberListResponse> getMySubscribers(
            @AuthenticationPrincipal String userId,
            @RequestParam(required = false) Long start,
            @RequestParam(defaultValue = "20") Integer count) {

        Long creatorId = Long.valueOf(userId);
        log.info("User {} is fetching their subscribers (start: {}, count: {})",
                creatorId, start, count);

        SubscriberListResponse response = eventService.getSubscribersForCreator(creatorId, start, count);

        log.info("Returned {} subscribers for user {}", response.getSubscribers().size(), creatorId);

        return ResponseEntity.ok(response);
    }
}