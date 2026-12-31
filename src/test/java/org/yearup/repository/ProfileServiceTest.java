package org.yearup.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.user.Profile;
import org.yearup.repository.ProfileRepository;
import org.yearup.service.ProfileService;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private ProfileService profileService;

    private Profile existingProfile() {
        Profile profile = new Profile();
        profile.setUserId(1);
        profile.setFirstName("Old");
        profile.setLastName("Name");
        profile.setPhone("111-1111");
        profile.setEmail("old@email.com");
        profile.setAddress("1 Old Street");
        profile.setCity("Old City");
        profile.setState("XX");
        profile.setZip("00000");
        return profile;
    }

    @Test
    void create_savesAndReturnsProfile() {
        Profile profile = existingProfile();
        when(profileRepository.save(profile)).thenReturn(profile);

        Profile result = profileService.create(profile);

        assertSame(profile, result);
        verify(profileRepository).save(profile);
    }

    @Test
    void getByUserId_returnsProfileFromRepository() {
        Profile profile = existingProfile();
        when(profileRepository.findByUserId(1)).thenReturn(profile);

        assertSame(profile, profileService.getByUserId(1));
    }

    @Test
    void getByUserId_returnsNullWhenProfileDoesNotExist() {
        when(profileRepository.findByUserId(99)).thenReturn(null);

        assertNull(profileService.getByUserId(99));
    }

    @Test
    void updateProfile_updatesAllProvidedFieldsAndKeepsUserId() {
        Profile existing = existingProfile();
        Profile updates = new Profile();
        updates.setFirstName("New");
        updates.setLastName("Person");
        updates.setPhone("222-2222");
        updates.setEmail("new@email.com");
        updates.setAddress("2 New Street");
        updates.setCity("New City");
        updates.setState("YY");
        updates.setZip("99999");

        when(profileRepository.findByUserId(1)).thenReturn(existing);
        when(profileRepository.save(existing)).thenReturn(existing);

        Profile result = profileService.updateProfile(1, updates);

        assertSame(existing, result);
        assertEquals(1, result.getUserId());
        assertEquals("New", result.getFirstName());
        assertEquals("Person", result.getLastName());
        assertEquals("222-2222", result.getPhone());
        assertEquals("new@email.com", result.getEmail());
        assertEquals("2 New Street", result.getAddress());
        assertEquals("New City", result.getCity());
        assertEquals("YY", result.getState());
        assertEquals("99999", result.getZip());
    }

    @Test
    void updateProfile_ignoresBlankAndNullFieldsKeepingExistingValues() {
        Profile existing = existingProfile();
        Profile updates = new Profile();
        updates.setFirstName("New");   // only this field changes
        updates.setLastName("   ");    // blank -> ignored
        updates.setAddress(null);      // null -> ignored

        when(profileRepository.findByUserId(1)).thenReturn(existing);
        when(profileRepository.save(existing)).thenReturn(existing);

        Profile result = profileService.updateProfile(1, updates);

        assertEquals("New", result.getFirstName());
        assertEquals("Name", result.getLastName());
        assertEquals("111-1111", result.getPhone());
        assertEquals("1 Old Street", result.getAddress());
        assertEquals("Old City", result.getCity());
    }

    @Test
    void updateProfile_throwsWhenProfileNotFoundAndSavesNothing() {
        when(profileRepository.findByUserId(99)).thenReturn(null);

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> profileService.updateProfile(99, new Profile()));

        assertEquals("Profile not found.", ex.getMessage());
        verify(profileRepository, never()).save(any());
    }

    @Test
    void deleteProfile_deletesByUserId() {
        profileService.deleteProfile(1);

        verify(profileRepository).deleteByUserId(1);
    }
}
