package ru.university.equiprent.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.university.equiprent.api.CabinApi;
import ru.university.equiprent.dto.CabinStatusResponse;
import ru.university.equiprent.dto.ManualControlRequest;
import ru.university.equiprent.model.ActuatorType;
import ru.university.equiprent.service.CabinService;
import ru.university.equiprent.service.ManualControlService;

@RequiredArgsConstructor
@RestController
public class CabinController implements CabinApi {
    private final CabinService cabinService;
    private final ManualControlService manualControlService;

    @PreAuthorize("hasAuthority('CABIN:READ')")
    public CabinStatusResponse status(Long busId) {
        return cabinService.getCabinStatus(busId);
    }

    @PreAuthorize("hasAuthority('CABIN:WRITE')")
    public CabinStatusResponse manual(Long busId, ManualControlRequest request) {
        return manualControlService.apply(busId, request);
    }

    @PreAuthorize("hasAuthority('CABIN:WRITE')")
    public CabinStatusResponse resetManual(Long busId, ActuatorType actuator) {
        return manualControlService.reset(busId, actuator);
    }

    @PreAuthorize("hasAuthority('CABIN:WRITE')")
    public CabinStatusResponse resetAllManual(Long busId) {
        return manualControlService.resetAll(busId);
    }
}
