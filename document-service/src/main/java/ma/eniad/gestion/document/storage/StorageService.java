package ma.eniad.gestion.document.storage;

import java.io.IOException;

public interface StorageService {
    String storePdf(String key, byte[] content) throws IOException;
    byte[] loadPdf(String key) throws IOException;
    boolean exists(String key);
}