package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.user.Profile;
import org.yearup.models.user.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("profile")
@CrossOrigin
public class ProfileController {

    private final ProfileService profileService;
    private final UserService userService;

    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    /**
     * Get current user's profile
     *
     * @param principal currently logged-in user
     * @return
     */
    @GetMapping
    public Profile getByUserId(Principal principal) {
        int userId = getCurrentUserId(principal);

        Profile profile = profileService.getByUserId(userId);

        if (profile == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return profile;
    }

    /**
     * Create profile
     *
     * @param profile empty profile set up in AuthenticationController during registration
     * @return profile with userId only
     */
    @PostMapping
    public ResponseEntity<Profile> createProfile(Principal principal,
                                                 @RequestBody Profile profile) {

        int userId = getCurrentUserId(principal);
        profile.setUserId(userId);

        Profile saved = profileService.create(profile);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Update current user's profile
     *
     * @param principal currently logged-in user
     * @param profile profile fields to update
     * @return updated user's profile
     */
    @PutMapping
    public Profile updateProfile(Principal principal,
                                 @RequestBody Profile profile) {
        int userId = getCurrentUserId(principal);

        try {
            return profileService.updateProfile(userId, profile);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    /**
     * Delete current user's profile
     *
     * @param principal currently logged-in user
     * @return 204 no content
     */
    @DeleteMapping
    public ResponseEntity<Void> delete(Principal principal){
        int userId = getCurrentUserId(principal);

        profileService.deleteProfile(userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Helper method: Get user id for currently logged-in user
     *
     * @param principal currently logged-in user
     * @return userId used for finding cart in database
     * @throws ResponseStatusException 401 Unauthorized if not logged-in
     */
    private int getCurrentUserId(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // get the currently logged-in username
        String userName = principal.getName();

        // find database user by username
        User user = userService.getByUserName(userName);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return user.getId();
    }
}
