package ru.university.equiprent.service;

import java.io.InputStream;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.dto.ModesYamlConfig;
import ru.university.equiprent.exception.InvalidFileException;
import ru.university.equiprent.model.Mode;
import ru.university.equiprent.repository.ModeRepository;

/**
 * Добавление и обновление режимов из YAML-файла.
 * Режим ищется по modeType: есть — обновляется, нет — создаётся.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class YamlModeImportService {
    private final ModeRepository modeRepository;

    @Value("${app.modes-yaml-path:classpath:modes.yaml}")
    private Resource defaultModesResource;

    @Transactional
    public ModesYamlConfig.YamlSyncResult syncFromDefaultFile() {
        log.info("Синхронизация режимов из файла {}", defaultModesResource.getDescription());
        try (InputStream is = defaultModesResource.getInputStream()) {
            return parseAndSave(is);
        } catch (Exception e) {
            log.error("Ошибка чтения modes.yaml: {}", e.getMessage());
            throw new InvalidFileException("Не удалось прочитать modes.yaml: " + e.getMessage());
        }
    }

    @Transactional
    public ModesYamlConfig.YamlSyncResult syncFromUploadedFile(MultipartFile file) {
        log.info("Импорт режимов из загруженного файла {} ({} байт)", file.getOriginalFilename(), file.getSize());
        try (InputStream is = file.getInputStream()) {
            return parseAndSave(is);
        } catch (InvalidFileException e) {
            throw e;
        } catch (Exception e) {
            log.error("Ошибка импорта загруженного YAML: {}", e.getMessage());
            throw new InvalidFileException("Некорректный YAML-файл: " + e.getMessage());
        }
    }

    private ModesYamlConfig.YamlSyncResult parseAndSave(InputStream is) throws Exception {
        ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
        ModesYamlConfig config = yamlMapper.readValue(is, ModesYamlConfig.class);
        if (config == null || config.modes() == null || config.modes().isEmpty()) {
            throw new InvalidFileException("YAML-файл не содержит режимов (ожидается список modes)");
        }

        int added = 0;
        int updated = 0;
        for (ModesYamlConfig.ModeYamlItem item : config.modes()) {
            if (item.modeType() == null) {
                throw new InvalidFileException("У одного из режимов не указан modeType");
            }
            Optional<Mode> existing = modeRepository.findByModeType(item.modeType());
            Mode mode;
            if (existing.isPresent()) {
                mode = existing.get();
                updated++;
            } else {
                mode = Mode.builder().modeType(item.modeType()).build();
                added++;
            }
            mode.setMusicType(item.musicType());
            mode.setTargetTemp(item.targetTemp());
            mode.setTargetHumidity(item.targetHumidity());
            mode.setTargetCo2(item.targetCo2());
            mode.setTargetLight(item.targetLight());
            modeRepository.save(mode);
            log.debug("Режим {} сохранён: temp={}, humidity={}, co2={}, light={}, music={}",
                    item.modeType(), item.targetTemp(), item.targetHumidity(), item.targetCo2(),
                    item.targetLight(), item.musicType());
        }

        String msg = String.format("Синхронизация завершена: добавлено %d, обновлено %d", added, updated);
        log.info(msg);
        return new ModesYamlConfig.YamlSyncResult(added, updated, msg);
    }
}
