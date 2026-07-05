package com.artlink.user.controllers;

import com.artlink.user.dto.StarStatusResponse;
import com.artlink.user.services.UserStarsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserStarsController {
    private final UserStarsService starsService;

    @PostMapping("/{receiverId}/star")
    public ResponseEntity<Void> giveStar(
            @RequestHeader("X-User-ID") String giverId,
            @PathVariable String receiverId) {

        starsService.giveStar(giverId, receiverId);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{receiverId}/star")
    public ResponseEntity<Void> removeStar(
            @RequestHeader("X-User-ID") String giverId,
            @PathVariable String receiverId) {

        starsService.removeStar(giverId, receiverId);

        return ResponseEntity.ok().build();
    }
    @GetMapping("/{receiverId}/starred")
    public ResponseEntity<StarStatusResponse> hasStarred(
            @PathVariable String receiverId,
            @RequestHeader("X-User-ID") String giverId
    ) {


        boolean starred =
                starsService.hasStarred(
                        giverId,
                        receiverId
                );

        return ResponseEntity.ok(
                new StarStatusResponse(starred)
        );
    }
}
