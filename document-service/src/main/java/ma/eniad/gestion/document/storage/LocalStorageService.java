package ma.eniad.gestion.document.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LocalStorageService implements StorageService {

    private final Path rootDir;

    public LocalStorageService(
            @Value("${app.storage.local-dir:./storage/documents}") String localDir
    ) {
        this.rootDir = Paths.get(localDir).toAbsolutePath().normalize();
    }

    @Override
    public String storePdf(String key, byte[] content) throws IOException {
        Path target = resolveSafe(key);
        Files.createDirectories(target.getParent());
        Files.write(target, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return normalizeKey(key);
    }

    @Override
    public byte[] loadPdf(String key) throws IOException {
        Path target = resolveSafe(key);
        if (!Files.exists(target)) {
            throw new IOException("Fichier introuvable : " + normalizeKey(key));
        }
        return Files.readAllBytes(target);
    }

    @Override
    public boolean exists(String key) {
        try {
            return Files.exists(resolveSafe(key));
        } catch (SecurityException e) {
            return false;
        }
    }

    private Path resolveSafe(String key) {
        String cleanKey = normalizeKey(key);
        Path target = rootDir.resolve(cleanKey).normalize();
        if (!target.startsWith(rootDir)) {
            throw new SecurityException("Chemin de stockage invalide");
        }
        return target;
    }

    private String normalizeKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Clé de stockage obligatoire");
        }
        return key.replace("\\", "/").replaceAll("^/+", "");
    }
}