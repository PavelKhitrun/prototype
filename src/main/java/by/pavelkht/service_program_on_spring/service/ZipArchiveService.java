package by.pavelkht.service_program_on_spring.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Класс для работы с Zip-архивами.
 */

@Service
public class ZipArchiveService {
    // Читаем путь из application.yml
    @Value("${app.storage.warranty-archives-path}")
    private String archiveStoragePath;

    public String createZipArchive(List<MultipartFile> files, Long orderId) throws IOException {
        // Создает ZIP-архив из переданных пользователем файлов и возвращает имя созданного архива.

        // Если файлов нет или список пуст — ничего не создаём
        if (files == null || files.isEmpty()) {
            return null;
        }
        // 1. Проверяем и создаём целевую директорию, если её ещё нет на диске
        Path storageDir = Path.of(archiveStoragePath);
        if (!Files.exists(storageDir)) {
            Files.createDirectories(storageDir);
        }
        // 2. Генерируем уникальное имя файла архива: например, "order_42_7f3a9b1c.zip"
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);
        String zipFileName = "order_" + orderId + "_" + uniqueSuffix + ".zip";
        Path zipFilePath = storageDir.resolve(zipFileName);
        // Множество для предотвращения ошибки одинаковых имён внутри ZIP (например, два файла "photo.jpg")
        Set<String> usedFileNames = new HashSet<>();
        // 3. Открываем поток записи в ZIP
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipFilePath))) {
            for (MultipartFile file : files) {
                if (file.isEmpty()) continue;
                String originalName = file.getOriginalFilename();
                if (originalName == null || originalName.isBlank()) {
                    originalName = "document";
                }
                // Защита от дубликатов: если есть два "photo.jpg", второй станет "1_photo.jpg"
                String entryName = originalName;
                int counter = 1;
                while (usedFileNames.contains(entryName)) {
                    entryName = counter++ + "_" + originalName;
                }
                usedFileNames.add(entryName);
                // Создаём запись внутри архива
                ZipEntry zipEntry = new ZipEntry(entryName);
                zos.putNextEntry(zipEntry);
                // Перекачиваем байты напрямую в архив
                file.getInputStream().transferTo(zos);
                // Закрываем запись текущего файла
                zos.closeEntry();
            }
        }
        // Возвращаем только имя файла (например, "order_42_7f3a9b1c.zip") для записи в БД
        return zipFileName;
    }
}
