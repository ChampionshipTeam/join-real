package ru.championship.joinreal.event.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.event.dto.application.*;
import ru.championship.joinreal.event.service.EventService;

@RestController
@RequestMapping("/application")
@Tag(name = "Applications", description = "Управление заявками на мероприятия")
@Slf4j
@RequiredArgsConstructor
public class ApplicationController {

    private final EventService eventService;

    @PostMapping("/v2/submit/{eventId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Подать заявку v2", description = "Новая версия подачи заявки")
    public ResponseEntity<ApplicationSubmitResponse> submit(
            @AuthenticationPrincipal String userId,
            @PathVariable Long eventId,
            @Valid @RequestBody ApplicationSubmitRequest request) {

        Long applicantId = Long.valueOf(userId);
        String applicantComment = request.getApplicantComment();

        log.info("V2 submission from user {} for event {}", applicantId, eventId);

        return ResponseEntity.ok(eventService.submitApplication(eventId, applicantId, applicantComment));
    }

    @PostMapping("/submit/{eventId}/external")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Подать внешнюю заявку", description = "Создаёт заявку через внешнюю интеграцию")
    public ResponseEntity<ApplicationSubmitResponse> submitExternal(
            @AuthenticationPrincipal String userId,
            @PathVariable Long eventId,
            @Valid @RequestBody ApplicationSubmitRequest request) {

        Long applicantId = Long.valueOf(userId);
        log.info("External application submission by user {} to event {}", applicantId, eventId);
        return ResponseEntity.ok(eventService.submitApplication(eventId, applicantId, request.getApplicantComment()));
    }

    @GetMapping("/event/{eventId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить заявки на мероприятие", description = "Возвращает список всех заявок на указанное мероприятие (доступно организатору)")
    @ApiResponse(responseCode = "200", description = "Список заявок успешно получен")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    public ResponseEntity<ApplicationListResponse> getByEvent(@AuthenticationPrincipal String userId,
                                                              @PathVariable Long eventId) {
        Long requesterId = Long.valueOf(userId);
        log.info("User {} is fetching applications for event {}", requesterId, eventId);
        return ResponseEntity.ok(eventService.getApplicationsByEvent(eventId, requesterId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить заявку по ID", description = "Возвращает детальную информацию о заявке по её уникальному идентификатору")
    @ApiResponse(responseCode = "200", description = "Заявка успешно получена")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    @ApiResponse(responseCode = "404", description = "Заявка не найдена")
    public ResponseEntity<ApplicationDTO> getApplication(@AuthenticationPrincipal String userId,
                                                         @PathVariable Long id) {
        Long ownerId = Long.valueOf(userId);
        log.info("Fetching application details for id {}", id);
        return ResponseEntity.ok(eventService.getApplication(id, ownerId));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Одобрить заявку", description = "Меняет статус заявки на 'одобрено'. Требует прав организатора мероприятия")
    @ApiResponse(responseCode = "200", description = "Заявка успешно одобрена")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    @ApiResponse(responseCode = "403", description = "Доступ запрещён: требуется быть организатором мероприятия")
    @ApiResponse(responseCode = "404", description = "Заявка не найдена")
    public ResponseEntity<Void> approve(@AuthenticationPrincipal String userId,
                                        @PathVariable Long id,
                                        @Valid @RequestBody(required = false) ApproveRejectRequest request) {

        Long ownerId = Long.valueOf(userId);
        String organizerComment = (request != null) ? request.getComment() : null;

        log.info("User {} is approving application {} with comment", ownerId, id);
        eventService.approveApplication(id, ownerId, organizerComment);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Отклонить заявку", description = "Меняет статус заявки на 'отклонено'. Требует прав организатора мероприятия")
    @ApiResponse(responseCode = "200", description = "Заявка успешно отклонена")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    @ApiResponse(responseCode = "403", description = "Доступ запрещён: требуется быть организатором мероприятия")
    @ApiResponse(responseCode = "404", description = "Заявка не найдена")
    public ResponseEntity<Void> reject(@AuthenticationPrincipal String userId,
                                       @PathVariable Long id,
                                       @Valid @RequestBody(required = false) ApproveRejectRequest request) {

        Long ownerId = Long.valueOf(userId);
        String organizerComment = (request != null) ? request.getComment() : null;

        log.info("User {} is rejecting application {} with comment", ownerId, id);
        eventService.rejectApplication(id, ownerId, organizerComment);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить мои заявки", description = "Возвращает пагинированный список заявок текущего пользователя. Поддерживает курсорную пагинацию через параметр start")
    @ApiResponse(responseCode = "200", description = "Список моих заявок успешно получен")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    public ResponseEntity<ApplicationListResponse> getMy(@AuthenticationPrincipal String userId,
                                                         @RequestParam(required = false) Long start,
                                                         @RequestParam(defaultValue = "20") Integer count) {
        Long applicantId = Long.valueOf(userId);
        log.info("User {} is fetching their applications (start: {}, count: {})", applicantId, start, count);
        return ResponseEntity.ok(eventService.getMyApplications(applicantId, start, count));
    }
}