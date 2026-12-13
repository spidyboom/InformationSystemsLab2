package ru.ifmo.se.dto.request;

import ru.ifmo.se.model.Furnish;
import ru.ifmo.se.model.Transport;

/**
 * for import from NAME.txt
 * format:
 * name;area;price;balcony;timeToMetro;numberOfRooms;floor;furnish;transport;coordX;coordY;houseName;houseYear;houseFlatsOnFloor
 */
public record FlatImportData(
        String name,
        long area,
        Integer price,
        Boolean balcony,
        long timeToMetroOnFoot,
        Integer numberOfRooms,
        Long floor,
        Furnish furnish,
        Transport transport,
        Float coordinatesX,
        Float coordinatesY,
        String houseName,
        Long houseYear,
        Long houseFlatsOnFloor
) {}