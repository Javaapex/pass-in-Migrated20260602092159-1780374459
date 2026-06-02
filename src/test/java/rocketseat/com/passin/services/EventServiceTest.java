package rocketseat.com.passin.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rocketseat.com.passin.domain.attendee.Attendee;
import rocketseat.com.passin.domain.event.Event;
import rocketseat.com.passin.domain.event.exceptions.EventFullException;
import rocketseat.com.passin.domain.event.exceptions.EventNotFoundException;
import rocketseat.com.passin.dto.attendee.AttendeeIdDTO;
import rocketseat.com.passin.dto.attendee.AttendeeRequestDTO;
import rocketseat.com.passin.dto.event.EventIdDTO;
import rocketseat.com.passin.dto.event.EventRequestDTO;
import rocketseat.com.passin.dto.event.EventResponseDTO;
import rocketseat.com.passin.repositories.EventRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private AttendeeService attendeeService;

    @InjectMocks
    private EventService eventService;

    private EventRequestDTO eventRequestDTO;
    private Event event;
    private AttendeeRequestDTO attendeeRequestDTO;

    @BeforeEach
    void setUp() {
        eventRequestDTO = new EventRequestDTO("Test Event", "Event Details", 100);
        event = new Event();
        event.setId("event123");
        event.setTitle("Test Event");
        event.setDetails("Event Details");
        event.setMaximumAttendees(100);
        event.setSlug("test-event");
        attendeeRequestDTO = new AttendeeRequestDTO("John Doe", "john@example.com");
    }

    @Test
    void getEventDetail_ShouldReturnEventResponseDTO_WhenEventExists() {
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(attendeeService.getAllAttendeesFromEvent("event123")).thenReturn(List.of());

        EventResponseDTO result = eventService.getEventDetail("event123");

        assertNotNull(result);
        assertEquals(event.getTitle(), result.event().getTitle());
        assertEquals(0, result.attendeesCount());
    }

    @Test
    void getEventDetail_ShouldThrowEventNotFoundException_WhenEventDoesNotExist() {
        when(eventRepository.findById("event123")).thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class, () -> eventService.getEventDetail("event123"));
    }

    @Test
    void createEvent_ShouldReturnEventIdDTO_WhenValidEventRequestDTOIsProvided() {
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EventIdDTO result = eventService.createEvent(eventRequestDTO);

        assertNotNull(result);
        assertNotNull(result.event_id());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void createEvent_ShouldSetCorrectValues_WhenCreatingEvent() {
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        eventService.createEvent(eventRequestDTO);

        verify(eventRepository).save(argThat(e -> e.getTitle().equals("Test Event")));
        verify(eventRepository).save(argThat(e -> e.getDetails().equals("Event Details")));
        verify(eventRepository).save(argThat(e -> e.getMaximumAttendees() == 100));
        verify(eventRepository).save(argThat(e -> e.getSlug().equals("test-event")));
    }

    @Test
    void registerAttendeeOnEvent_ShouldRegisterAttendee_WhenEventHasSpace() {
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(attendeeService.getAllAttendeesFromEvent("event123")).thenReturn(List.of());
        when(attendeeService.registerAttendee(any(Attendee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AttendeeIdDTO result = eventService.registerAttendeeOnEvent("event123", attendeeRequestDTO);

        assertNotNull(result);
        assertNotNull(result.attendee_id());
        verify(attendeeService).registerAttendee(any(Attendee.class));
    }

    @Test
    void registerAttendeeOnEvent_ShouldThrowEventFullException_WhenEventIsFull() {
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(attendeeService.getAllAttendeesFromEvent("event123")).thenReturn(List.of(new Attendee(), new Attendee()));
        when(attendeeService.verifyAttendeeSubscription("john@example.com", "event123")).thenReturn(true);

        assertThrows(EventFullException.class, () -> eventService.registerAttendeeOnEvent("event123", attendeeRequestDTO));
    }

    @Test
    void registerAttendeeOnEvent_ShouldVerifyAttendeeSubscription_WhenRegisteringAttendee() {
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(attendeeService.getAllAttendeesFromEvent("event123")).thenReturn(List.of());

        eventService.registerAttendeeOnEvent("event123", attendeeRequestDTO);

        verify(attendeeService).verifyAttendeeSubscription("john@example.com", "event123");
    }

    @Test
    void createSlug_ShouldNormalizeAndFormatText_WhenGivenTitleWithSpecialCharacters() {
        String input = "Hello World! How Are You?";
        String expected = "hello-world-how-are-you";

        String result = eventService.createSlug(input);

        assertEquals(expected, result);
    }

    @Test
    void createSlug_ShouldHandleEmptyString_WhenGivenEmptyInput() {
        String input = "";
        String expected = "";

        String result = eventService.createSlug(input);

        assertEquals(expected, result);
    }

    @Test
    void createSlug_ShouldConvertToLowerCase_WhenGivenUppercaseInput() {
        String input = "HELLO WORLD";
        String expected = "hello-world";

        String result = eventService.createSlug(input);

        assertEquals(expected, result);
    }
}