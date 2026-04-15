package ru.championship.joinreal.event.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.event.dto.event.EventDTO;
import ru.championship.joinreal.event.dto.event.EventFeedResponse;
import ru.championship.joinreal.event.dto.event.EventRequest;
import ru.championship.joinreal.event.service.EventService;

import java.time.LocalDate;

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
    @ApiResponse(responseCode = "200", description = "Мероприятие успешно создано")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    public ResponseEntity<EventDTO> create(@AuthenticationPrincipal String userId,
                                           @Valid @RequestBody EventRequest req) {
        Long user = Long.valueOf(userId);
        log.info("User {} is creating a new event", user);
        return ResponseEntity.ok(eventService.createEvent(req, user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить мероприятие по ID", description = "Возвращает детальную информацию о мероприятии по его уникальному идентификатору")
    @ApiResponse(responseCode = "200", description = "Мероприятие успешно получено")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    @ApiResponse(responseCode = "404", description = "Мероприятие не найдено")
    public ResponseEntity<EventDTO> getById(@AuthenticationPrincipal String userId,
                                            @PathVariable Long id) {
        Long currentUserId = userId != null ? Long.valueOf(userId) : null;
        log.info("User {} is fetching event {}", userId, id);
        return ResponseEntity.ok(eventService.getEvent(id, currentUserId));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Обновить мероприятие", description = "Обновляет данные мероприятия. Доступно только организатору")
    @ApiResponse(responseCode = "200", description = "Мероприятие успешно обновлено")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    @ApiResponse(responseCode = "403", description = "Доступ запрещён: требуется быть организатором мероприятия")
    @ApiResponse(responseCode = "404", description = "Мероприятие не найдено")
    public ResponseEntity<EventDTO> patch(@AuthenticationPrincipal String userId,
                                          @PathVariable Long id,
                                          @Valid @RequestBody EventRequest req) {
        Long user = Long.valueOf(userId);
        log.info("User {} is attempting to patch event {}", user, id);
        return ResponseEntity.ok(eventService.patchEvent(id, req, user));
    }

    @GetMapping()
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить ленту мероприятий", description = "Возвращает пагинированный список мероприятий с фильтрацией")
    @ApiResponse(responseCode = "200", description = "Лента мероприятий успешно получена")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    @ApiResponse(responseCode = "403", description = "Доступ запрещен (нет нужной роли)")
    public ResponseEntity<EventFeedResponse> getFeed(
            @AuthenticationPrincipal String userId,
            @RequestParam(required = false) Long start,
            @RequestParam(defaultValue = "20") Integer count,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDateTo,
            @RequestParam(required = false) String tags,
            @RequestParam(required = false) Long ownerId) {

        Long currentUserId = userId != null ? Long.valueOf(userId) : null;

        log.info("User {} requesting feed: city={}, dates=[{} - {}], tags={}, start={}, count={}",
                userId, city, eventDateFrom, eventDateTo, tags, start, count);

        EventFeedResponse response = eventService.getFeed(start, count, city, eventDateFrom, eventDateTo, tags, currentUserId, ownerId);

        return ResponseEntity.ok(response);
    }
}