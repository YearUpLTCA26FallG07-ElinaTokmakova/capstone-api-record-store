package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

import java.util.NoSuchElementException;

@Service
public class ProfileService {
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    /**
     * Create user profile record when a user registers for an account
     *
     * @param profile
     * @return
     */
    public Profile create(Profile profile) {
        return profileRepository.save(profile);
    }

    /**
     * Get profile
     *
     * @param userId currently logged-in user
     * @return
     */
    public Profile getByUserId(int userId) {
        return profileRepository.findByUserId(userId);
    }

    /**
     * Update profile information
     *
     * @param userId  currenty logged-in user
     * @param profile fields to be updated
     * @return updated user's profile
     */
    public Profile updateProfile(int userId, Profile profile) {
        //         this.firstName = firstName;
        //        this.lastName = lastName;
        //        this.phone = phone;
        //        this.email = email;
        //        this.address = address;
        //        this.city = city;
        //        this.state = state;
        //        this.zip = zip;
        // // Check name
        //        if (product.getName() == null
        //                || product.getName().isBlank()) {
        //            throw new IllegalArgumentException("Product name cannot be empty.");
        //        }
        Profile existing = profileRepository.findByUserId(userId);

        if (existing == null) {
            throw new NoSuchElementException("Profile not found.");
        }

        if (profile.getFirstName() != null
                && !profile.getFirstName().isBlank()) {
            existing.setFirstName(profile.getFirstName());
        }

        if (profile.getLastName() != null
                && !profile.getLastName().isBlank()) {
            existing.setLastName(profile.getLastName());
        }

        if (profile.getPhone() != null
                && !profile.getPhone().isBlank()) {
            existing.setPhone(profile.getPhone());
        }

        if (profile.getEmail() != null
                && !profile.getEmail().isBlank()) {
            existing.setEmail(profile.getEmail());
        }

        if (profile.getAddress() != null
                && !profile.getAddress().isBlank()) {
            existing.setAddress(profile.getAddress());
        }

        if (profile.getCity() != null
                && !profile.getCity().isBlank()) {
            existing.setCity(profile.getCity());
        }

        if (profile.getState() != null
                && !profile.getState().isBlank()) {
            existing.setState(profile.getState());
        }

        if (profile.getZip() != null
                && !profile.getZip().isBlank()) {
            existing.setZip(profile.getZip());
        }

        return profileRepository.save(existing);
    }
}
