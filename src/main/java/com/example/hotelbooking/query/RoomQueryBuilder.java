package com.example.hotelbooking.query;

import com.example.hotelbooking.entity.enums.BookingStatus;
import com.example.hotelbooking.entity.enums.RoomType;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class RoomQueryBuilder {

    private RoomQueryBuilder(){}

    public static Query buildRoomFilterQuery(
            RoomType roomType,
            Integer capacity,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String amenity
    ) {

        Query query = new Query();

        query.addCriteria(Criteria.where("isDeleted").is(false));

        if (roomType != null) {
            query.addCriteria(Criteria.where("roomType").is(roomType));
        }

        if (capacity != null) {
            query.addCriteria(Criteria.where("capacity").gte(capacity));
        }

        if (minPrice != null || maxPrice != null) {

            Criteria priceCriteria = Criteria.where("pricePerNight");

            if (minPrice != null) {
                priceCriteria.gte(minPrice);
            }

            if (maxPrice != null) {
                priceCriteria.lte(maxPrice);
            }

            query.addCriteria(priceCriteria);
        }

        if (amenity != null && !amenity.isBlank()) {
            query.addCriteria(
                    Criteria.where("amenities")
                            .regex(amenity, "i")
            );
        }

        return query;
    }

    public static Query buildOccupiedRoomsQuery(
            LocalDate checkIn,
            LocalDate checkOut
    ) {

        Query query = new Query();

        query.addCriteria(
                Criteria.where("status")
                        .in(
                                BookingStatus.CREATED,
                                BookingStatus.CONFIRMED
                        )
        );

        query.addCriteria(
                Criteria.where("checkInDate")
                        .lt(checkOut)
        );

        query.addCriteria(
                Criteria.where("checkOutDate")
                        .gt(checkIn)
        );

        return query;
    }

    public static Query buildAvailableRoomsQuery(
            java.util.List<String> occupiedRoomIds
    ) {

        Query query = new Query();

        query.addCriteria(Criteria.where("isDeleted").is(false));

        if (!occupiedRoomIds.isEmpty()) {

            query.addCriteria(
                    Criteria.where("id")
                            .nin(occupiedRoomIds)
            );
        }

        return query;
    }
}
