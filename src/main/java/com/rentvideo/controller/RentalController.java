package com.rentvideo.controller;

import com.rentvideo.dto.RentalDTO;
import com.rentvideo.service.RentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RentalController {
    @Autowired
    private RentalService rentalService;

    @PostMapping("/videos/{videoId}/rent")
    public ResponseEntity<RentalDTO> rentVideo(@PathVariable Long videoId, Authentication authentication) {
        String email = authentication.getName();
        RentalDTO rental = rentalService.rentVideo(email, videoId);
        return new ResponseEntity<>(rental, HttpStatus.CREATED);
    }

    @PostMapping("/rentals/{rentalId}/return")
    public ResponseEntity<RentalDTO> returnVideo(@PathVariable Long rentalId, Authentication authentication) {
        String email = authentication.getName();
        RentalDTO rental = rentalService.returnVideo(email, rentalId);
        return new ResponseEntity<>(rental, HttpStatus.OK);
    }

    @GetMapping("/rentals/active")
    public ResponseEntity<List<RentalDTO>> getActiveRentals(Authentication authentication) {
        String email = authentication.getName();
        List<RentalDTO> rentals = rentalService.getActiveRentals(email);
        return new ResponseEntity<>(rentals, HttpStatus.OK);
    }

    @GetMapping("/rentals")
    public ResponseEntity<List<RentalDTO>> getAllRentals(Authentication authentication) {
        String email = authentication.getName();
        List<RentalDTO> rentals = rentalService.getAllRentalsByUser(email);
        return new ResponseEntity<>(rentals, HttpStatus.OK);
    }

    @GetMapping("/rentals/{rentalId}")
    public ResponseEntity<RentalDTO> getRentalById(@PathVariable Long rentalId, Authentication authentication) {
        String email = authentication.getName();
        RentalDTO rental = rentalService.getRentalById(email, rentalId);
        return new ResponseEntity<>(rental, HttpStatus.OK);
    }
}
