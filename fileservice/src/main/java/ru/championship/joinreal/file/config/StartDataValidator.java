package ru.championship.joinreal.file.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.championship.joinreal.file.service.AvatarService;

@Component
@RequiredArgsConstructor
public class StartDataValidator implements CommandLineRunner {

    private final AvatarService service;

    @Override
    public void run(String... args) throws Exception {
        service.ensureBucketExists();
    }
}
