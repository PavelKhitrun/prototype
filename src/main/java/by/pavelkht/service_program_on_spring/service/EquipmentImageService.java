package by.pavelkht.service_program_on_spring.service;


import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

/**
 * Класс по обработке изображений в оборудовании
 */

@Service
@RequiredArgsConstructor
@Transactional
public class EquipmentImageService {
    @Value("${app.image.equipment.bucket}")
    private String bucket;

    @SneakyThrows
    public String uploadImage(String oldNameImage, MultipartFile file){
        // Проверка, может деталировка уже есть? Если деталировка существует, тогда ее надо удалить.
        if (oldNameImage != null && !oldNameImage.isBlank()){
            Files.delete(Path.of(bucket, oldNameImage));
        }

        // Сформирую уникальный префикс для загружаемого файла
        String newFileName = UUID
                .randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)+"_"+file.getOriginalFilename();

        Path fullImagePath = Path.of(bucket, newFileName);
        var content = file.getInputStream();

        // Загружаю файл с изображением оборудования на диск
        try (content) {
            Files.createDirectories(fullImagePath.getParent());
            Files.write(fullImagePath, content.readAllBytes(),
                    StandardOpenOption.CREATE,  StandardOpenOption.TRUNCATE_EXISTING);
        }

        return newFileName;
    }
}
