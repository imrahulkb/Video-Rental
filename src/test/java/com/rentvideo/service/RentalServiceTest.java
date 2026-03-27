package com.rentvideo.service;

import com.rentvideo.dto.RentalDTO;
import com.rentvideo.entity.Rental;
import com.rentvideo.entity.User;
import com.rentvideo.entity.UserRole;
import com.rentvideo.entity.Video;
import com.rentvideo.exception.RentalLimitExceededException;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.repository.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RentalServiceTest {
    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private VideoService videoService;

    @Mock
    private UserService userService;

    @InjectMocks
    private RentalService rentalService;

    private User user;
    private Video video;
    private Rental rental;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("test@email.com")
                .password("hashedPassword")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.CUSTOMER)
                .build();

        video = Video.builder()
                .id(1L)
                .title("Test Movie")
                .director("Director")
                .genre("Action")
                .availableForRent(true)
                .build();

        rental = Rental.builder()
                .id(1L)
                .user(user)
                .video(video)
                .rentalDate(LocalDateTime.now())
                .isActive(true)
                .build();
    }

    @Test
    void testRentVideoSuccess() {
        when(userService.getUserByEmail("test@email.com")).thenReturn(user);
        when(videoService.getVideoByIdEntity(1L)).thenReturn(video);
        when(rentalRepository.findByUserAndIsActiveTrue(user)).thenReturn(Arrays.asList());
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);

        RentalDTO result = rentalService.rentVideo("test@email.com", 1L);

        assertNotNull(result);
        assertEquals(1L, result.getVideoId());
        assertEquals(1L, result.getUserId());
        verify(rentalRepository, times(1)).save(any(Rental.class));
    }

    @Test
    void testRentVideoExceedLimit() {
        Rental rental1 = Rental.builder().id(1L).user(user).video(video).isActive(true).build();
        Rental rental2 = Rental.builder().id(2L).user(user).video(video).isActive(true).build();

        when(userService.getUserByEmail("test@email.com")).thenReturn(user);
        when(videoService.getVideoByIdEntity(1L)).thenReturn(video);
        when(rentalRepository.findByUserAndIsActiveTrue(user)).thenReturn(Arrays.asList(rental1, rental2));

        assertThrows(RentalLimitExceededException.class, 
                () -> rentalService.rentVideo("test@email.com", 1L));
    }

    @Test
    void testReturnVideoSuccess() {
        when(userService.getUserByEmail("test@email.com")).thenReturn(user);
        when(rentalRepository.findByIdAndUser(1L, user)).thenReturn(Optional.of(rental));
        when(rentalRepository.save(any(Rental.class))).thenReturn(rental);

        RentalDTO result = rentalService.returnVideo("test@email.com", 1L);

        assertNotNull(result);
        assertFalse(result.getIsActive());
        verify(rentalRepository, times(1)).save(any(Rental.class));
    }

    @Test
    void testReturnVideoNotFound() {
        when(userService.getUserByEmail("test@email.com")).thenReturn(user);
        when(rentalRepository.findByIdAndUser(1L, user)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
                () -> rentalService.returnVideo("test@email.com", 1L));
    }

    @Test
    void testGetActiveRentals() {
        List<Rental> activeRentals = Arrays.asList(rental);
        when(userService.getUserByEmail("test@email.com")).thenReturn(user);
        when(rentalRepository.findByUserAndIsActiveTrue(user)).thenReturn(activeRentals);

        List<RentalDTO> result = rentalService.getActiveRentals("test@email.com");

        assertNotNull(result);
        assertEquals(1, result.size());
    }
}
