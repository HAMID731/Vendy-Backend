package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.dto.request.ChangePasswordRequest;
import com.vendy.vendy_backend.dto.request.PayoutAccountRequest;
import com.vendy.vendy_backend.dto.request.UpdateProfileRequest;
import com.vendy.vendy_backend.dto.response.MessageResponse;
import com.vendy.vendy_backend.dto.response.SettingsResponse;
import com.vendy.vendy_backend.model.AccountType;
import com.vendy.vendy_backend.model.PayoutAccount;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.PayoutAccountRepository;
import com.vendy.vendy_backend.repository.UserRepository;
import com.vendy.vendy_backend.service.SettingsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SettingsServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PayoutAccountRepository payoutAccountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private SettingsService settingsService;

    private User individualUser;
    private User businessUser;

    @BeforeEach
    void setUp() {
        individualUser = new User();
        individualUser.setId("ind-1");
        individualUser.setEmail("hamid@example.com");
        individualUser.setFirstName("Hamid");
        individualUser.setLastName("Abari");
        individualUser.setPhoneNumber("+2348012345678");
        individualUser.setPassword("encoded-old-pass");
        individualUser.setAccountType(AccountType.INDIVIDUAL);

        businessUser = new User();
        businessUser.setId("biz-1");
        businessUser.setEmail("ops@vendyshop.com");
        businessUser.setFirstName("Hamid");
        businessUser.setLastName("Abari");
        businessUser.setBusinessName("Vendy Stores");
        businessUser.setPhoneNumber("+2348098765432");
        businessUser.setPassword("encoded-old-pass");
        businessUser.setAccountType(AccountType.BUSINESS);
    }

    @Test
    void updateProfile_forIndividual_updatesNameAndPhoneAndKeepsBusinessNameNull() {
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFirstName("  Abdulhamid  ");
        request.setLastName("  Ajibola  ");
        request.setBusinessName("Should Be Ignored");
        request.setPhoneNumber("  +2348055555555  ");

        when(userRepository.findById("ind-1")).thenReturn(Optional.of(individualUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(payoutAccountRepository.findByUserId("ind-1")).thenReturn(Optional.empty());

        SettingsResponse response = settingsService.updateProfile("ind-1", request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertEquals("Abdulhamid", saved.getFirstName());
        assertEquals("Ajibola", saved.getLastName());
        assertEquals("+2348055555555", saved.getPhoneNumber());
        assertNull(saved.getBusinessName());
        assertEquals(AccountType.INDIVIDUAL, response.getAccountType());
        assertNull(response.getBusinessName());
    }

    @Test
    void updateProfile_forBusiness_updatesBusinessNameAndPhone() {
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setBusinessName("  Vendy Mart Ltd  ");
        request.setPhoneNumber("  +2348077777777  ");

        when(userRepository.findById("biz-1")).thenReturn(Optional.of(businessUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(payoutAccountRepository.findByUserId("biz-1")).thenReturn(Optional.empty());

        SettingsResponse response = settingsService.updateProfile("biz-1", request);

        assertEquals("Vendy Mart Ltd", response.getBusinessName());
        assertEquals("+2348077777777", response.getPhoneNumber());
        assertEquals(AccountType.BUSINESS, response.getAccountType());
    }

    @Test
    void updateProfile_forBusinessWithBlankBusinessName_throwsIllegalArgument() {
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setBusinessName("   ");

        when(userRepository.findById("biz-1")).thenReturn(Optional.of(businessUser));

        assertThrows(
                IllegalArgumentException.class,
                () -> settingsService.updateProfile("biz-1", request)
        );
        verify(userRepository, never()).save(any());
    }

    @Test
    void savePayoutAccount_forBusinessWithoutExplicitAccountName_usesBusinessName() {
        PayoutAccountRequest request = new PayoutAccountRequest();
        request.setBankName("  GTBank  ");
        request.setAccountNumber("  0123456789  ");

        when(userRepository.findById("biz-1")).thenReturn(Optional.of(businessUser));
        when(payoutAccountRepository.findByUserId("biz-1")).thenReturn(Optional.empty());
        when(payoutAccountRepository.save(any(PayoutAccount.class))).thenAnswer(inv -> inv.getArgument(0));

        SettingsResponse response = settingsService.savePayoutAccount("biz-1", request);

        ArgumentCaptor<PayoutAccount> captor = ArgumentCaptor.forClass(PayoutAccount.class);
        verify(payoutAccountRepository).save(captor.capture());
        PayoutAccount savedPayout = captor.getValue();

        assertEquals("GTBank", savedPayout.getBankName());
        assertEquals("0123456789", savedPayout.getAccountNumber());
        assertEquals("Vendy Stores", savedPayout.getAccountName());
        assertEquals("Vendy Stores", response.getAccountName());
    }

    @Test
    void savePayoutAccount_forIndividualWithoutExplicitAccountName_usesFullName() {
        PayoutAccountRequest request = new PayoutAccountRequest();
        request.setBankName("Access Bank");
        request.setAccountNumber("0987654321");

        when(userRepository.findById("ind-1")).thenReturn(Optional.of(individualUser));
        when(payoutAccountRepository.findByUserId("ind-1")).thenReturn(Optional.empty());
        when(payoutAccountRepository.save(any(PayoutAccount.class))).thenAnswer(inv -> inv.getArgument(0));

        SettingsResponse response = settingsService.savePayoutAccount("ind-1", request);

        assertEquals("Hamid Abari", response.getAccountName());
    }

    @Test
    void changePassword_whenValid_encodesAndSavesNewPassword() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("oldPass123");
        request.setNewPassword("newPass456");
        request.setConfirmPassword("newPass456");

        when(userRepository.findById("ind-1")).thenReturn(Optional.of(individualUser));
        when(passwordEncoder.matches("oldPass123", "encoded-old-pass")).thenReturn(true);
        when(passwordEncoder.encode("newPass456")).thenReturn("encoded-new-pass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        MessageResponse response = settingsService.changePassword("ind-1", request);

        assertEquals("Password updated successfully", response.getMessage());
        assertEquals("encoded-new-pass", individualUser.getPassword());
        verify(userRepository).save(individualUser);
    }

    @Test
    void changePassword_whenCurrentPasswordWrong_throwsIllegalArgument() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrongPass");
        request.setNewPassword("newPass456");
        request.setConfirmPassword("newPass456");

        when(userRepository.findById("ind-1")).thenReturn(Optional.of(individualUser));
        when(passwordEncoder.matches("wrongPass", "encoded-old-pass")).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> settingsService.changePassword("ind-1", request)
        );
        verify(userRepository, never()).save(any());
    }
}