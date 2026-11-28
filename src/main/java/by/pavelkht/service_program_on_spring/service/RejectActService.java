package by.pavelkht.service_program_on_spring.service;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;


/**
 * Класс по обработке изображений в деталировках
 */

@Service
@RequiredArgsConstructor
@Transactional
public class RejectActService {
    // Данный класс обрабатывает фото узла (загрузка нового фото, или замена существующего)

    @Value("${app.storage.documents-dir}")
    private String bucket;

    @SneakyThrows
    public String uploadRejectAct(MultipartFile file){
        // Сформирую уникальный префикс для загружаемого файла
        String newFileName = UUID
                .randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)+"_"+file.getOriginalFilename();

        Path fullImagePath = Path.of(bucket, newFileName);
        var content = file.getInputStream();

        try (content) {
            Files.createDirectories(fullImagePath.getParent());
            Files.write(fullImagePath, content.readAllBytes(),
                    StandardOpenOption.CREATE,  StandardOpenOption.TRUNCATE_EXISTING);
        }

        return newFileName;
    }
}
