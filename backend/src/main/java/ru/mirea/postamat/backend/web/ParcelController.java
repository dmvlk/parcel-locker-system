package ru.mirea.postamat.backend.web;

import org.springframework.web.bind.annotation.*;
import ru.mirea.postamat.backend.dto.*;
import ru.mirea.postamat.backend.service.ParcelService;

import java.util.List;

@RestController
@RequestMapping("/api/parcels")
public class ParcelController {
    private final ParcelService service;
    public ParcelController(ParcelService service) { this.service = service; }

    @GetMapping
    public List<ParcelDto> getAll() { return service.getAll(); }

    @PostMapping("/put")
    public PutParcelResponse put(@RequestBody PutParcelRequest req) {
        return service.putParcel(req);
    }

    @PostMapping("/take")
    public ParcelDto take(@RequestParam String code) {
        return service.takeParcel(code);
    }
}