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
import ru.championship.joinreal.event.dto.event.EventFeedResponse;
import ru.championship.joinreal.event.service.EventService;

@RestController
@RequestMapping("/favorites")
@Tag(name = "Favorites", description = "Избранные мероприятия")
@Slf4j
@RequiredArgsConstructor
public class FavoriteController {

    private final EventService eventService;

    @PostMapping("/{eventId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Добавить мероприятие в избранное")
    @ApiResponse(responseCode = "200", description = "Добавлено")
    @ApiResponse(responseCode = "400", description = "Нельзя добавить своё мероприятие")
    @ApiResponse(responseCode = "404", description = "Мероприятие не найдено")
    @ApiResponse(responseCode = "409", description = "Уже в избранном")
    public ResponseEntity<Void> add(@AuthenticationPrincipal String userId,
                                    @PathVariable Long eventId) {
        eventService.addToFavorites(Long.valueOf(userId), eventId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{eventId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Удалить мероприятие из избранного")
    @ApiResponse(responseCode = "200", description = "Удалено")
    @ApiResponse(responseCode = "404", description = "Не найдено в избранном")
    public ResponseEntity<Void> remove(@AuthenticationPrincipal String userId,
                                       @PathVariable Long eventId) {
        eventService.removeFromFavorites(Long.valueOf(userId), eventId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить список избранных мероприятий")
    @ApiResponse(responseCode = "200", description = "Список получен")
    public ResponseEntity<EventFeedResponse> getMyFavorites(
            @AuthenticationPrincipal String userId,
            @RequestParam(required = false) Long start,
            @RequestParam(defaultValue = "20") Integer count) {
        return ResponseEntity.ok(eventService.getFavoriteEvents(Long.valueOf(userId), start, count));
    }
}