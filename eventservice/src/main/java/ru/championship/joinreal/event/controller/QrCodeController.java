package ru.championship.joinreal.event.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.event.dto.ticket.TicketResponse;
import ru.championship.joinreal.event.dto.ticket.VerifyTicketRequest;
import ru.championship.joinreal.event.dto.ticket.VerifyTicketResponse;
import ru.championship.joinreal.event.service.QrCodeService;

@RestController
@RequiredArgsConstructor
@Tag(name = "QR Code Ticket", description = "Эндпоинты для работы с QR-билетами")
public class QrCodeController {

    private final QrCodeService qrCodeService;

    @PostMapping("/application/{applicationId}/ticket")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Сгенерировать билет", description = "Создает JWT токен для QR-кода. Доступно только автору заявки.")
    @ApiResponse(responseCode = "200", description = "Билет успешно сгенерирован")
    @ApiResponse(responseCode = "403", description = "Доступ запрещен")
    @ApiResponse(responseCode = "404", description = "Заявка не найдена")
    public ResponseEntity<TicketResponse> generateTicket(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal String userId
    ) {
        return ResponseEntity.ok(qrCodeService.generateTicket(applicationId, Long.valueOf(userId)));
    }

    @PostMapping("/event/{eventId}/verify-ticket")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Проверить билет", description = "Проверяет токен. Доступно только организатору события.")
    @ApiResponse(responseCode = "200", description = "Результат проверки")
    @ApiResponse(responseCode = "401", description = "Неавторизованный запрос")
    @ApiResponse(responseCode = "403", description = "Вы не организатор этого события")
    public ResponseEntity<VerifyTicketResponse> verifyTicket(
            @PathVariable Long eventId,
            @Valid @RequestBody VerifyTicketRequest request,
            @AuthenticationPrincipal String verifierId
    ) {
        return ResponseEntity.ok(qrCodeService.verifyTicket(eventId, request.getToken(), Long.valueOf(verifierId)));
    }
}
