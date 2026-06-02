package rocketseat.com.passin.services;

.com.passin.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.Optional;

import rocketseat.com.passin.domain.attendee.Attendee;
import rocketseat.com.passin.domain.checkin.CheckIn;
import rocketseat.com.passin.domain.checkin.exceptions.CheckInAlreadyExistsException;
import rocketseat.com.passin.repositories.CheckinRepository;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class CheckInServiceTest {

    @Mock
    private CheckinRepository checkinRepository;

    @InjectMocks
    private CheckInService checkInService;

    @BeforeEach
    public void setup() {
        when(checkinRepository.findByAttendeeId(any())).thenReturn(Optional.empty());
    }

    @Test
    public void registerCheckIn_WhenAttendeeAlreadyCheckedIn_ThrowsCheckInAlreadyExistsException() {
        // Arrange
        Attendee attendee = new Attendee();
        attendee.setId("attendee-id");
        when(checkinRepository.findByAttendeeId(attendee.getId())).thenReturn(Optional.of(new CheckIn()));

        // Act and Assert
        assertThatThrownBy(() -> checkInService.registerCheckIn(attendee))
                .isInstanceOf(CheckInAlreadyExistsException.class)
                .hasMessageContaining("Attendee already checked in");
    }

    @Test
    public void registerCheckIn_WhenAttendeeNotCheckedIn_SavesNewCheckIn() {
        // Arrange
        Attendee attendee = new Attendee();
        attendee.setId("attendee-id");

        // Act
        checkInService.registerCheckIn(attendee);

        // Assert
        verifyCheckInSaved(attendee);
    }

    @Test
    public void registerCheckIn_WhenAttendeeNotCheckedIn_SetsCreatedAtToCurrentTime() {
        // Arrange
        Attendee attendee = new Attendee();
        attendee.setId("attendee-id");

        // Act
        checkInService.registerCheckIn(attendee);

        // Assert
        verifyCheckInCreatedAtIsCurrentTime();
    }

    private void verifyCheckInSaved(Attendee attendee) {
        when(checkinRepository.findByAttendeeId(attendee.getId())).thenReturn(Optional.of(new CheckIn()));
        checkInService.registerCheckIn(attendee);
        verify(checkinRepository).save(any());
    }

    private void verifyCheckInCreatedAtIsCurrentTime() {
        when(checkinRepository.findByAttendeeId(any())).thenReturn(Optional.empty());
        checkInService.registerCheckIn(new Attendee());
        CheckIn checkIn = checkInService.getCheckIn("attendee-id").orElseThrow();
        assertThat(checkIn.getCreatedAt()).isCloseTo(LocalDateTime.now(), org.junit.jupiter.api.Assertions.RelaxedEqualityMode.IGNORE_NULLS);
    }

    @Test
    public void getCheckIn_WhenAttendeeCheckedIn_ReturnsCheckIn() {
        // Arrange
        Attendee attendee = new Attendee();
        attendee.setId("attendee-id");
        when(checkinRepository.findByAttendeeId(attendee.getId())).thenReturn(Optional.of(new CheckIn()));

        // Act
        Optional<CheckIn> checkIn = checkInService.getCheckIn(attendee.getId());

        // Assert
        assertThat(checkIn).isPresent();
    }

    @Test
    public void getCheckIn_WhenAttendeeNotCheckedIn_ReturnsEmptyOptional() {
        // Arrange
        Attendee attendee = new Attendee();
        attendee.setId("attendee-id");
        when(checkinRepository.findByAttendeeId(attendee.getId())).thenReturn(Optional.empty());

        // Act
        Optional<CheckIn> checkIn = checkInService.getCheckIn(attendee.getId());

        // Assert
        assertThat(checkIn).isEmpty();
    }
}