package ru.university.equiprent.api;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ru.university.equiprent.dto.CabinStatusResponse;
import ru.university.equiprent.dto.ManualControlRequest;
import ru.university.equiprent.model.ActuatorType;

@RequestMapping("/api/cabin")
@Tag(name = "Cabin", description = "Состояние салона и ручное управление")
public interface CabinApi {
        @Operation(summary = "Последнее состояние датчиков",
                        description = "Последние показания, цели активного режима и состояние кондиционера, света, вентиляции, увлажнителя и музыки")
        @GetMapping("/status")
        public CabinStatusResponse status(@RequestParam Long busId);

        @Operation(summary = "Ручное управление устройством",
                        description = "Включить или выключить устройство вручную. Для MUSIC можно указать жанр. Автоматика для устройства отключается до отмены команды")
        @PostMapping("/{busId}/manual")
        public CabinStatusResponse manual(@PathVariable Long busId, @RequestBody @Valid ManualControlRequest request);

        @Operation(summary = "Вернуть устройство в автоматический режим")
        @DeleteMapping("/{busId}/manual/{actuator}")
        public CabinStatusResponse resetManual(@PathVariable Long busId, @PathVariable ActuatorType actuator);

        @Operation(summary = "Вернуть все устройства в автоматический режим")
        @DeleteMapping("/{busId}/manual")
        public CabinStatusResponse resetAllManual(@PathVariable Long busId);
}
