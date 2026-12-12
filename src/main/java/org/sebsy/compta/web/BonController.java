
package org.sebsy.compta.web;

import org.sebsy.compta.dto.BonDto;
import org.sebsy.compta.service.BonService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import org.sebsy.compta.service.NouveauBon;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.net.URI;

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

    @PostMapping("/bons")
    public ResponseEntity<BonDto> creer(@Valid @RequestBody NouveauBon nouveauBon) {
        BonDto bonDto = bons.creer(nouveauBon);
        return ResponseEntity.created(URI.create("/api/bons/" + bonDto.numero())).body(bonDto);
    }
}
