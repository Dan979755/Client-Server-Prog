package ru.university.equiprent.controller;

import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.CabinApi;
import ru.university.equiprent.dto.CabinStatusResponse;
import ru.university.equiprent.service.CabinService;

@RequiredArgsConstructor
@RestController
public class CabinController implements CabinApi {
    private final CabinService cabinService;

    public CabinStatusResponse status(Long busId) {
        return cabinService.getCabinStatus(busId);
    }
}
