package ru.championship.joinreal.event.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.championship.joinreal.common.exception.ServiceException;
import ru.championship.joinreal.event.dto.ticket.TicketResponse;
import ru.championship.joinreal.event.dto.ticket.VerifyTicketResponse;
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.entity.Event;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;
import ru.championship.joinreal.event.repository.ApplicationRepository;
import ru.championship.joinreal.event.repository.EventRepository;
import ru.championship.joinreal.jwt.JwtService;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QrCodeService {

    private final ApplicationRepository applicationRepository;
    private final EventRepository eventRepository;
    private final JwtService jwtService;

    private static final long TICKET_EXPIRATION_MS = 15 * 60 * 1000; // 15 минут

    public TicketResponse generateTicket(Long applicationId, Long userId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ServiceException("Application not found", HttpStatus.NOT_FOUND));

        if (!application.getApplicantId().equals(userId)) {
            log.error("User {} attempted to generate ticket for application {} owned by {}", userId, applicationId, application.getApplicantId());
            throw new ServiceException("Forbidden: Application does not belong to user", HttpStatus.FORBIDDEN);
        }

        if (application.getStatus() != ApplicationStatus.APPROVED) {
            throw new ServiceException("Forbidden: Application is not approved", HttpStatus.BAD_REQUEST);
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("app_id", application.getId());
        claims.put("evt_id", application.getEventId());
        claims.put(JwtService.CLAIM_TYPE, JwtService.TYPE_TICKET);

        String token = jwtService.generateToken(claims, userId.toString(), TICKET_EXPIRATION_MS);
        log.info("Ticket generated for application {} by user {}", applicationId, userId);
        return new TicketResponse(token);
    }

    public VerifyTicketResponse verifyTicket(Long targetEventId, String token, Long verifierId) {
        // Проверяем права организатора ПЕРЕД разбором токена
        Event event = eventRepository.findById(targetEventId)
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        if (!event.getOwnerId().equals(verifierId)) {
            log.error("Access Denied: User {} tried to verify tickets for event {} owned by {}", verifierId, targetEventId, event.getOwnerId());
            throw new ServiceException("Access denied: You are not the owner of this event", HttpStatus.FORBIDDEN);
        }

        try {
            Claims claims = jwtService.extractClaim(token, c -> c);
            
            // Безопасное извлечение Long из токена (jjwt умеет мапить типы из JSON)
            Long ticketApplicationId = claims.get("app_id", Long.class);
            Long ticketEventId = claims.get("evt_id", Long.class);

            // Проверяем, что билет именно от этого события
            if (!targetEventId.equals(ticketEventId)) {
                log.warn("Ticket event mismatch: scanned event={}, ticket event={}", targetEventId, ticketEventId);
                return VerifyTicketResponse.builder()
                        .status(VerifyTicketResponse.VerificationStatus.EVENT_MISMATCH)
                        .applicationId(ticketApplicationId)
                        .eventId(ticketEventId)
                        .build();
            }

            log.info("Ticket successfully verified for application {} at event {}", ticketApplicationId, targetEventId);
            return VerifyTicketResponse.builder()
                    .status(VerifyTicketResponse.VerificationStatus.SUCCESS)
                    .applicationId(ticketApplicationId)
                    .eventId(ticketEventId)
                    .build();

        } catch (ExpiredJwtException e) {
            log.warn("Ticket expired: application_id={}", e.getClaims().get("app_id"));
            return VerifyTicketResponse.builder()
                    .status(VerifyTicketResponse.VerificationStatus.EXPIRED)
                    .applicationId(e.getClaims().get("app_id", Long.class))
                    .eventId(e.getClaims().get("evt_id", Long.class))
                    .build();
        } catch (SignatureException e) {
            log.error("CRITICAL: Forged ticket detected! Signature is invalid.");
            return VerifyTicketResponse.builder()
                    .status(VerifyTicketResponse.VerificationStatus.FORGED)
                    .build();
        } catch (Exception e) {
            log.error("Invalid ticket data format: {}", e.getMessage());
            return VerifyTicketResponse.builder()
                    .status(VerifyTicketResponse.VerificationStatus.INVALID)
                    .build();
        }
    }
}
