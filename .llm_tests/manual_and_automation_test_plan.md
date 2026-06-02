**Test Plan for Migrated Java Project**
=====================================

### Unit Test Inventory

| Class/Function | Description | Expected Result |
| --- | --- | --- |
| `PassInApplication` | Main application class | Successful application startup |
| `ExceptionEntityHandler` | Exception handling class | Correct HTTP status codes and error responses |
| `AttendeeController` | Attendee controller class | Correct attendee badge and check-in responses |
| `AttendeeService` | Attendee service class | Correct attendee badge and check-in logic |
| `CheckInService` | Check-in service class | Correct check-in logic |

### Automated Test Plan

#### Integration/API Checks

| Test Case | Description | Expected Result |
| --- | --- | --- |
| API endpoint availability | Check if API endpoints are available | 200 OK |
| Attendee badge response | Check if attendee badge response is correct | Correct attendee badge response |
| Check-in response | Check if check-in response is correct | Correct check-in response |

#### Regression Suite

| Test Case | Description | Expected Result |
| --- | --- | --- |
| Attendee already exists | Check if attendee already exists error is handled correctly | 409 Conflict |
| Attendee not found | Check if attendee not found error is handled correctly | 404 Not Found |
| Event full | Check if event full error is handled correctly | 400 Bad Request |
| Event not found | Check if event not found error is handled correctly | 404 Not Found |

### Manual Test Cases

| Test Case | Description | Steps | Expected Result |
| --- | --- | --- | --- |
| Register attendee | Register a new attendee | 1. Send POST request to `/attendees` endpoint with attendee data | Attendee is created successfully |
| Get attendee badge | Get attendee badge | 1. Send GET request to `/attendees/{attendeeId}/badge` endpoint | Attendee badge is returned correctly |
| Check-in attendee | Check-in attendee | 1. Send POST request to `/attendees/{attendeeId}/check-in` endpoint | Check-in is successful |

### Version-Migration Focus

| Test Case | Description | Expected Result |
| --- | --- | --- |
| Dependency version changes | Check if dependency version changes affect application functionality | Application functionality is not affected |
| Runtime version changes | Check if runtime version changes affect application functionality | Application functionality is not affected |
| Spring Boot version changes | Check if Spring Boot version changes affect application functionality | Application functionality is not affected |

### Test Data

| Test Data | Description |
| --- | --- |
| Attendee data | Attendee data for registration and check-in |
| Event data | Event data for event full and event not found errors |
| Error data | Error data for attendee already exists and attendee not found errors |

### Test Environment

| Test Environment | Description |
| --- | --- |
| Java version | Java 11 or later |
| Spring Boot version | Spring Boot 2.3 or later |
| Database | MySQL or PostgreSQL |
| API endpoint | `/attendees` endpoint |