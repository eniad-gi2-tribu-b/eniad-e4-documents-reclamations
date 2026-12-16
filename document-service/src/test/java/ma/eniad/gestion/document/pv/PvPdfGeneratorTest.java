package ma.eniad.gestion.document.pv;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class PvPdfGeneratorTest {

    @Test
    void genereUnPdf() throws Exception {
        var elements = IntStream.rangeClosed(1, 10).mapToObj(i -> "ELT " + i).toList();
        var notes = Collections.nCopies(10, new PvData.NoteElement("12.00", "V"));
        var lignes = IntStream.rangeClosed(1, 22)
                .mapToObj(i -> new PvData.Ligne("E" + i, "Nom" + i, "Prenom" + i,
                        notes, "12.00", "V", ""))
                .toList();

        byte[] pdf = new PvPdfGenerator().generer(
                new PvData("2025/2026", "1", "AIIR2005 S2", 1, false, elements, lignes));

        Files.write(Path.of("target/pv-test.pdf"), pdf);
        assertTrue(new String(pdf, 0, 4).equals("%PDF"));
    }
}