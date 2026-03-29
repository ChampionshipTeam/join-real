package ru.championship.joinreal.event.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.event.dto.*;
import ru.championship.joinreal.event.service.EventService;

@RestController
@RequestMapping("/event")
@Tag(name = "Events", description = "Управление мероприятиями")
@Slf4j
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Создать мероприятие", description = "Создаёт новое мероприятие от имени авторизованного пользователя")
    public ResponseEntity<EventDTO> create(@AuthenticationPrincipal String userId,
                                           @RequestBody EventRequest req) {
        Long user = Long.valueOf(userId);
        log.info("User {} is creating a new event", user);
        return ResponseEntity.ok(eventService.createEvent(req, user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить мероприятие по ID", description = "Возвращает полную информацию о мероприятии по его уникальному идентификатору")
    public ResponseEntity<EventDTO> getById(@AuthenticationPrincipal String userId,
                                            @PathVariable Long id) {
        log.info("User {} is fetching event {}", userId, id);
        return ResponseEntity.ok(eventService.getEvent(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Обновить мероприятие частично", description = "Обновляет только указанные поля мероприятия. Требует прав владельца или модератора")
    public ResponseEntity<EventDTO> patch(@AuthenticationPrincipal String userId,
                                          @PathVariable Long id,
                                          @RequestBody EventRequest req) {
        Long user = Long.valueOf(userId);
        log.info("User {} is attempting to patch event {}", user, id);
        return ResponseEntity.ok(eventService.patchEvent(id, req, user));
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить ленту мероприятий", description = "Возвращает пагинированный список мероприятий. Поддерживает курсорную пагинацию через параметр start")
    public ResponseEntity<EventFeedResponse> getFeed(@AuthenticationPrincipal String userId,
                                                     @RequestParam(required = false) Long start,
                                                     @RequestParam(defaultValue = "20") Integer count) {
        log.info("User {} is requesting event feed (start: {}, count: {})", userId, start, count);
        return ResponseEntity.ok(eventService.getFeed(start, count));
    }
}