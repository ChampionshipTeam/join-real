package ru.championship.joinreal.file.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.file.data.FileData;
import ru.championship.joinreal.file.exception.FileStorageException;
import ru.championship.joinreal.file.service.AvatarService;

@RestController
@RequestMapping("profile")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Avatar Controller", description = "Управление аватарами пользователей")
public class AvatarController {

    private final AvatarService avatarService;

    @PostMapping(value = "/avatar", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Загрузить или обновить аватар")
    @ApiResponse(responseCode = "200", description = "Аватар успешно загружен")
    @ApiResponse(responseCode = "400", description = "Неправильный формат файла или превышен размер")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    public ResponseEntity<Void> uploadAvatar(
            @Parameter(description = "Бинарные данные файла", required = true)
            @RequestBody byte[] data,
            @AuthenticationPrincipal String userId) {

        Long user = Long.valueOf(userId);
        avatarService.uploadAvatar(user, data);

        return ResponseEntity.ok().build();
    }

    @GetMapping(value = "/avatar", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить аватар текущего пользователя")
    @ApiResponse(responseCode = "200", description = "Аватар успешно получен")
    @ApiResponse(responseCode = "404", description = "Аватар не найден")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    public ResponseEntity<byte[]> getMyAvatar(@AuthenticationPrincipal String userId) {
        Long user = Long.valueOf(userId);
        FileData data = avatarService.getAvatar(user);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(data.getStorageFile().getContentType().mimeType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(data.getFileInBytes());
    }

    @GetMapping(value = "/avatar/{userId}", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить аватар другого пользователя")
    @ApiResponse(responseCode = "200", description = "Аватар успешно получен")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден или аватар отсутствует")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    public ResponseEntity<byte[]> getUserAvatar(@PathVariable String userId) {
        Long user = Long.valueOf(userId);
        FileData data = avatarService.getAvatar(user);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(data.getStorageFile().getContentType().mimeType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(data.getFileInBytes());
    }

    @DeleteMapping("/avatar")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Удалить аватар текущего пользователя")
    @ApiResponse(responseCode = "204", description = "Аватар успешно удалён")
    @ApiResponse(responseCode = "404", description = "Аватар не найден")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    public ResponseEntity<Void> deleteAvatar(@AuthenticationPrincipal String userId) {
        Long user = Long.valueOf(userId);

        try {
            avatarService.deleteAvatar(user);
        } catch (FileStorageException exception) {
            log.error(exception.getMessage());
        }

        return ResponseEntity.noContent().build();
    }
}
