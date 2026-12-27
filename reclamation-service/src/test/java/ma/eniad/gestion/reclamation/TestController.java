package ma.eniad.gestion.reclamation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TestController {

    @GetMapping("/test/protege")
    public String protege() {
        return "ok";
    }
}