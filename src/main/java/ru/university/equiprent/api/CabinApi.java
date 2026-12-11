package ru.university.equiprent.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ru.university.equiprent.dto.CabinStatusResponse;

@RequestMapping("/api/cabin")
@Tag(name = "Cabin", description = "Состояние салона")
public interface CabinApi {
        @Operation(summary = "Последнее состояние датчиков",
                        description = "Последние показания, цели активного режима и состояние кондиционера, света, вентиляции, увлажнителя и музыки")
        @GetMapping("/status")
        public CabinStatusResponse status(@RequestParam Long busId);
}
