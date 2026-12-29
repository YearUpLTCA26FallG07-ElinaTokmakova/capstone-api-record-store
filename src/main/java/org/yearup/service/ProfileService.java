package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    /**
     * Create user profile record when a user registers for an account
     *
     * @param profile
     * @return
     */
    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    public Profile getByUserId (int userId) {

        return profileRepository.findByUserId(userId);

    }
}
