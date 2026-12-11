package ru.university.equiprent.mapper;

import ru.university.equiprent.dto.BusResponse;
import ru.university.equiprent.model.Bus;

public class BusMapper {

    private BusMapper() {
    }

    public static BusResponse toResponse(Bus bus) {
        return new BusResponse(
                bus.getId(),
                bus.getModel(),
                bus.getLocation(),
                bus.getMode() != null ? bus.getMode().getId() : null,
                bus.getMode() != null ? bus.getMode().getModeType() : null);
    }
}
