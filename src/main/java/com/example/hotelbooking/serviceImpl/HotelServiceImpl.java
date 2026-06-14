package com.example.hotelbooking.serviceImpl;

import com.example.hotelbooking.dto.HotelRequestDTO;
import com.example.hotelbooking.dto.HotelResponseDTO;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.enums.AuditAction;
import com.example.hotelbooking.enums.UserRole;
import com.example.hotelbooking.exception.AccessDeniedException;
import com.example.hotelbooking.exception.HotelBookingException;
import com.example.hotelbooking.exception.HotelNotFoundException;
import com.example.hotelbooking.exception.UserNotFoundException;
import com.example.hotelbooking.mapper.HotelMapper;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.security.UserContext;
import com.example.hotelbooking.service.AuditService;
import com.example.hotelbooking.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;
    private final AuditService auditService;
    private final UserContext userContext;
    private final UserRepository userRepository;

    @Override
    public HotelResponseDTO createHotel(HotelRequestDTO dto) {

        UserRole role = userContext.getCurrentUser().getRole();

        if (role != UserRole.ADMIN && role != UserRole.HOTEL_MANAGER) {

            throw new AccessDeniedException("Access denied");
        }

        if(hotelRepository.existsByNameAndCity(dto.getName(), dto.getCity())) {
            throw new HotelBookingException("Hotel with name '" + dto.getName() +
                    "' already exists in city '" + dto.getCity() + "'"
            );
        }

        Hotel hotel = Hotel.builder()
                .name(dto.getName())
                .city(dto.getCity())
                .country(dto.getCountry())
                .address(dto.getAddress())
                .managerId(dto.getManagerId())
                .rating(0.0)
                .isDeleted(false)
                .build();

        Hotel savedHotel = hotelRepository.save(hotel);

        return hotelMapper.toDto(savedHotel);
    }

    @Override
    public HotelResponseDTO updateHotel(String hotelId, HotelRequestDTO dto) {

        UserRole role = userContext.getCurrentUser().getRole();

        if (role != UserRole.ADMIN && role != UserRole.HOTEL_MANAGER) {

            throw new AccessDeniedException("Access denied");
        }

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(()-> new HotelNotFoundException(hotelId));

        User currentUser =
                userContext.getCurrentUser();

        if (currentUser.getRole() == UserRole.HOTEL_MANAGER &&
                !hotel.getManagerId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You can manage only your hotels");
        }

        if (!hotel.getName().equals(dto.getName()) || !hotel.getCity().equals(dto.getCity())) {

            if (hotelRepository.existsByNameAndCity(
                    dto.getName(),
                    dto.getCity()
            )) {

                throw new HotelBookingException("Hotel with this name already exists in the city");
            }
        }

        hotel.setName(dto.getName());
        hotel.setCity(dto.getCity());
        hotel.setCountry(dto.getCountry());
        hotel.setAddress(dto.getAddress());
        hotel.setManagerId(dto.getManagerId());

        Hotel updateHotel = hotelRepository.save(hotel);

        return hotelMapper.toDto(updateHotel);
    }

    @Override
    public void deleteHotel(String hotelId) {

        UserRole role = userContext.getCurrentUser().getRole();

        if (role != UserRole.ADMIN && role != UserRole.HOTEL_MANAGER) {

            throw new AccessDeniedException("Access denied");
        }

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(()-> new HotelNotFoundException(hotelId));

        User currentUser =
                userContext.getCurrentUser();

        if (currentUser.getRole() == UserRole.HOTEL_MANAGER &&
                !hotel.getManagerId().equals(currentUser.getId())) {

            throw new AccessDeniedException("You can manage only your hotels");
        }

        hotel.setDeleted(true);

        hotelRepository.save(hotel);

        auditService.log(
                AuditAction.DELETE_HOTEL,
                userRepository.findById(userContext.getCurrentUser().getUsername())
                        .orElseThrow(() -> new HotelBookingException("User not found")),
                String.format(
                        "Hotel '%s' in %s was deleted",
                        hotel.getName(),
                        hotel.getCity()
                )
        );
    }

    @Override
    public HotelResponseDTO getHotelById(String hotelId) {

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(()-> new HotelNotFoundException(hotelId));

        return hotelMapper.toDto(hotel);
    }

    @Override
    public Page<HotelResponseDTO> searchHotels(String city, String country, Double minRating, int page, int size, String sortBy) {

        Sort sort = Sort.by(sortBy);

        Pageable pageable = PageRequest.of(page, size, sort);

        String cityFilter = city == null ? "" : city;

        String countryFilter = country == null ? "" : country;

        Double ratingFilter = minRating == null ? 0.0 : minRating;

        return hotelRepository.searchHotels(
                cityFilter,
                countryFilter,
                ratingFilter,
                pageable
        ).map(hotelMapper::toDto);
    }
}
