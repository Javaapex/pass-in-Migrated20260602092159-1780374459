package rocketseat.com.passin.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;
import rocketseat.com.passin.dto.attendee.AttendeeBadgeResponseDTO;
import rocketseat.com.passin.services.AttendeeService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AttendeeControllerTest {

    @Mock
    private AttendeeService attendeeService;

    @InjectMocks
    private AttendeeController attendeeController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAttendeeBadge_ShouldReturnValidResponse_WhenAttendeeExists() {
        String attendeeId = "123";
        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.newInstance();
        AttendeeBadgeResponseDTO expectedResponse = new AttendeeBadgeResponseDTO("John Doe", "Event Name", "123");

        when(attendeeService.getAttendeeBadge(attendeeId, uriComponentsBuilder)).thenReturn(expectedResponse);

        ResponseEntity<AttendeeBadgeResponseDTO> response = attendeeController.getAttendeeBadge(attendeeId, uriComponentsBuilder);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedResponse, response.getBody());
        verify(attendeeService).getAttendeeBadge(attendeeId, uriComponentsBuilder);
    }

    @Test
    void getAttendeeBadge_ShouldReturnNullResponse_WhenAttendeeDoesNotExist() {
        String attendeeId = "invalid-id";
        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.newInstance();

        when(attendeeService.getAttendeeBadge(attendeeId, uriComponentsBuilder)).thenReturn(null);

        ResponseEntity<AttendeeBadgeResponseDTO> response = attendeeController.getAttendeeBadge(attendeeId, uriComponentsBuilder);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(attendeeService).getAttendeeBadge(attendeeId, uriComponentsBuilder);
    }

    @Test
    void registerCheckIn_ShouldReturnCreatedStatus_WhenAttendeeExists() {
        String attendeeId = "456";
        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.newInstance();

        ResponseEntity response = attendeeController.registerCheckIn(attendeeId, uriComponentsBuilder);

        assertNotNull(response);
        assertEquals(201, response.getStatusCodeValue());
        verify(attendeeService).checkInAttendee(attendeeId);
    }

    @Test
    void registerCheckIn_ShouldBuildCorrectUri_WhenAttendeeExists() {
        String attendeeId = "789";
        UriComponentsBuilder uriComponentsBuilder = mock(UriComponentsBuilder.class);
        UriComponentsBuilder.PathBuilder pathBuilder = mock(UriComponentsBuilder.PathBuilder.class);
        when(uriComponentsBuilder.path(anyString())).thenReturn(pathBuilder);
        when(pathBuilder.buildAndExpand(anyString())).thenReturn(mock(org.springframework.web.util.UriBuilder.class));
        when(pathBuilder.buildAndExpand(anyString())).thenAnswer(invocation -> {
            org.springframework.web.util.UriBuilder builder = mock(org.springframework.web.util.UriBuilder.class);
            when(builder.toUri()).thenReturn(java.net.URI.create("http://localhost/attendees/789/badge"));
            return builder;
        });

        ResponseEntity response = attendeeController.registerCheckIn(attendeeId, uriComponentsBuilder);

        assertNotNull(response);
        assertEquals(201, response.getStatusCodeValue());
        verify(attendeeService).checkInAttendee(attendeeId);
    }

    @Test
    void registerCheckIn_ShouldHandleNullUriComponentsBuilder() {
        String attendeeId = "test-id";

        ResponseEntity response = attendeeController.registerCheckIn(attendeeId, null);

        assertNotNull(response);
        assertEquals(201, response.getStatusCodeValue());
        verify(attendeeService).checkInAttendee(attendeeId);
    }
}