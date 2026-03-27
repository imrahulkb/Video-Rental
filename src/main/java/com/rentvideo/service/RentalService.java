package com.rentvideo.service;

import com.rentvideo.dto.RentalDTO;
import com.rentvideo.entity.Rental;
import com.rentvideo.entity.User;
import com.rentvideo.entity.Video;
import com.rentvideo.exception.RentalLimitExceededException;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.repository.RentalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RentalService {
    private static final int MAX_ACTIVE_RENTALS = 2;

    @Autowired
    private RentalRepository rentalRepository;

    @Autowired
    private VideoService videoService;

    @Autowired
    private UserService userService;

    public RentalDTO rentVideo(String email, Long videoId) {
        User user = userService.getUserByEmail(email);
        Video video = videoService.getVideoByIdEntity(videoId);

        List<Rental> activeRentals = rentalRepository.findByUserAndIsActiveTrue(user);
        if (activeRentals.size() >= MAX_ACTIVE_RENTALS) {
            throw new RentalLimitExceededException(
                    "User has reached maximum active rentals limit of " + MAX_ACTIVE_RENTALS);
        }

        Rental rental = Rental.builder()
                .user(user)
                .video(video)
                .rentalDate(LocalDateTime.now())
                .isActive(true)
                .build();

        Rental savedRental = rentalRepository.save(rental);
        return mapToDTO(savedRental);
    }

    public RentalDTO returnVideo(String email, Long rentalId) {
        User user = userService.getUserByEmail(email);

        Rental rental = rentalRepository.findByIdAndUser(rentalId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found with id: " + rentalId));

        if (!rental.getIsActive()) {
            throw new ResourceNotFoundException("Rental is already returned");
        }

        rental.setReturnDate(LocalDateTime.now());
        rental.setIsActive(false);

        Rental updatedRental = rentalRepository.save(rental);
        return mapToDTO(updatedRental);
    }

    public List<RentalDTO> getActiveRentals(String email) {
        User user = userService.getUserByEmail(email);
        return rentalRepository.findByUserAndIsActiveTrue(user)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<RentalDTO> getAllRentalsByUser(String email) {
        User user = userService.getUserByEmail(email);
        return rentalRepository.findAll()
                .stream()
                .filter(r -> r.getUser().getId().equals(user.getId()))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public RentalDTO getRentalById(String email, Long rentalId) {
        User user = userService.getUserByEmail(email);
        Rental rental = rentalRepository.findByIdAndUser(rentalId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found with id: " + rentalId));
        return mapToDTO(rental);
    }

    private RentalDTO mapToDTO(Rental rental) {
        return new RentalDTO(
                rental.getId(),
                rental.getUser().getId(),
                rental.getVideo().getId(),
                rental.getVideo().getTitle(),
                rental.getRentalDate(),
                rental.getReturnDate(),
                rental.getIsActive()
        );
    }
}
