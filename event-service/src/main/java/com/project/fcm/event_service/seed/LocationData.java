package com.project.fcm.event_service.seed;

import com.project.fcm.event_service.models.Location;
import com.project.fcm.event_service.models.enums.AreaType;

import java.util.ArrayList;
import java.util.List;

public class LocationData {

    public static List<Location> generateLocations() {
        List<Location> list = new ArrayList<>();

        // Tòa nhà và area tương ứng
        Object[][] buildingConfig = {
                { "G", AreaType.GAMMA },
                { "A", AreaType.ALPHA },
                { "B", AreaType.BETA }
        };

        // Generate rooms for buildings G, A, B
        for (Object[] b : buildingConfig) {
            String building = (String) b[0];
            AreaType area = (AreaType) b[1];

            for (int floor = 1; floor <= 4; floor++) {
                for (int room = 1; room <= 10; room++) {

                    String roomCode = building + floor + String.format("%02d", room);

                    Location loc = Location.builder()
                            .name(roomCode)
                            .capacity(40)
                            .description("Phòng thuộc tòa " + building + ", tầng " + floor)
                            .area(area)
                            .build();

                    list.add(loc);
                }
            }
        }

        // YARD: có 7 sân võ
        for (int y = 1; y <= 7; y++) {
            String yardName = "YARD-" + y;

            Location loc = Location.builder()
                    .name(yardName)
                    .capacity(100) // tuỳ chỉnh
                    .description("Sân võ số " + y)
                    .area(AreaType.YARD)
                    .build();

            list.add(loc);
        }

        return list;
    }
}
