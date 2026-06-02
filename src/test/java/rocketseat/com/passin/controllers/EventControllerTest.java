package rocketseat.com.passin.controllers;

.com.passin.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import rocketseat.com.passin.dto.attendee.AttendeeIdDTO;
import rocketseat.com.passin.dto.attendee.AttendeeRequestDTO;
import rocketseat.com.passin.dto.attendee.AttendeesListResponseDTO;
import rocketseat.com.passin.dto.event.EventIdDTO;
import rocketseat.com.passin.dto.event.EventRequestDTO;
import rocketseat.com.passin.dto.event.EventResponseDTO;
import rocketseat.com.passin.services.AttendeeService;
import rocketseat.com.passin.services.EventService;

@ExtendWith(MockitoExtension.class)
public class EventControllerTest {

    @Mock
    private EventService eventService;

    @Mock
    private AttendeeService attendeeService;

    @Mock
    private UriComponentsBuilder uriComponentsBuilder;

    @InjectMocks
    private EventController eventController;

    @BeforeEach
    void setup() {
        when(uriComponentsBuilder.path("/events/{id}").buildAndExpand(any(String.class)).toUri()).thenReturn("http://example.com/events/123");
        when(uriComponentsBuilder.path("/attendees/{attendId}/badge").buildAndExpand(any(String.class)).toUri()).thenReturn("http://example.com/attendees/123/badge");
    }

    @Test
    void testGetEvent() {
        // Arrange
        String eventId = "123";
        EventResponseDTO event = new EventResponseDTO();
        when(eventService.getEventDetail(eventId)).thenReturn(event);

        // Act
        ResponseEntity<EventResponseDTO> response = eventController.getEvent(eventId);

        // Assert
        assertEquals(ResponseEntity.ok(event), response);
    }

    @Test
    void testGetEventNotFound() {
        // Arrange
        String eventId = "123";
        when(eventService.getEventDetail(eventId)).thenReturn(null);

        // Act and Assert
        assertThrows(NullPointerException.class, () -> eventController.getEvent(eventId));
    }

    @Test
    void testCreateEvent() {
        // Arrange
        EventRequestDTO body = new EventRequestDTO();
        EventIdDTO eventIdDTO = new EventIdDTO();
        eventIdDTO.setEventId("123");
        when(eventService.createEvent(body)).thenReturn(eventIdDTO);

        // Act
        ResponseEntity<EventIdDTO> response = eventController.createEvent(body, uriComponentsBuilder);

        // Assert
        assertEquals(ResponseEntity.created("http://example.com/events/123").body(eventIdDTO), response);
    }

    @Test
    void testCreateEventInvalidBody() {
        // Arrange
        EventRequestDTO body = null;
        when(eventService.createEvent(body)).thenThrow(new NullPointerException());

        // Act and Assert
        assertThrows(NullPointerException.class, () -> eventController.createEvent(body, uriComponentsBuilder));
    }

    @Test
    void testRegisterParticipant() {
        // Arrange
        String eventId = "123";
        AttendeeRequestDTO body = new AttendeeRequestDTO();
        AttendeeIdDTO attendeeIdDTO = new AttendeeIdDTO();
        attendeeIdDTO.setAttendeeId("123");
        when(eventService.registerAttendeeOnEvent(eventId, body)).thenReturn(attendeeIdDTO);

        // Act
        ResponseEntity<AttendeeIdDTO> response = eventController.registerParticipant(eventId, body, uriComponentsBuilder);

        // Assert
        assertEquals(ResponseEntity.created("http://example.com/attendees/123/badge").body(attendeeIdDTO), response);
    }

    @Test
    void testRegisterParticipantNotFound() {
        // Arrange
        String eventId = "123";
        AttendeeRequestDTO body = new AttendeeRequestDTO();
        when(eventService.registerAttendeeOnEvent(eventId, body)).thenReturn(null);

        // Act and Assert
        assertThrows(NullPointerException.class, () -> eventController.registerParticipant(eventId, body, uriComponentsBuilder));
    }

    @Test
    void testGetEventAttendees() {
        // Arrange
        String id = "123";
        AttendeesListResponseDTO attendeesListResponse = new AttendeesListResponseDTO();
        when(attendeeService.getEventsAttendee(id)).thenReturn(attendeesListResponse);

        // Act
        ResponseEntity<AttendeesListResponseDTO> response = eventController.getEventAttendees(id);

        // Assert
        assertEquals(ResponseEntity.ok(attendeesListResponse), response);
    }

    @Test
    void testGetEventAttendeesNotFound() {
        // Arrange
        String id = "123";
        when(attendeeService.getEventsAttendee(id)).thenReturn(null);

        // Act and Assert
        assertThrows(NullPointerException.class, () -> eventController.getEventAttendees(id));
    }
}