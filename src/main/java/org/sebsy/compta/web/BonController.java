
package org.sebsy.compta.web;

import org.sebsy.compta.dto.BonDto;
import org.sebsy.compta.service.BonService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BonController {

    private final BonService bons;

    public BonController(BonService bons) {
        this.bons = bons;
    }

    @GetMapping("/bons/{numero}")
    public BonDto trouver(@PathVariable int numero) {
        return bons.trouver(numero);
    }
}
