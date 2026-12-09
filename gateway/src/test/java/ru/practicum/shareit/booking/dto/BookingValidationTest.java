package ru.practicum.shareit.booking.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Тестирование валидации BookingGatewayRequestDto")
class BookingValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Nested
    @DisplayName("Валидация поля itemId")
    class ItemIdValidationTests {

        @Test
        @DisplayName("null itemId должен вызывать ошибку")
        void nullItemId_shouldFail() {
            BookingGatewayRequestDto dto = new BookingGatewayRequestDto(null,
                    LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));
            Set<ConstraintViolation<BookingGatewayRequestDto>> violations = validator.validate(dto);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("ID вещи не может быть пустым");
        }

        @Test
        @DisplayName("валидный itemId должен проходить")
        void validItemId_shouldPass() {
            BookingGatewayRequestDto dto = new BookingGatewayRequestDto(1L,
                    LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));
            Set<ConstraintViolation<BookingGatewayRequestDto>> violations = validator.validate(dto);

            assertThat(violations).isEmpty();
        }
    }

    @Nested
    @DisplayName("Валидация поля start")
    class StartValidationTests {

        @Test
        @DisplayName("null start должен вызывать ошибку")
        void nullStart_shouldFail() {
            BookingGatewayRequestDto dto = new BookingGatewayRequestDto(1L, null,
                    LocalDateTime.now().plusDays(2));
            Set<ConstraintViolation<BookingGatewayRequestDto>> violations = validator.validate(dto);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Дата начала не может быть пустой");
        }

        @Test
        @DisplayName("start в прошлом должен вызывать ошибку @FutureOrPresent")
        void pastStart_shouldFail() {
            BookingGatewayRequestDto dto = new BookingGatewayRequestDto(1L,
                    LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(2));
            Set<ConstraintViolation<BookingGatewayRequestDto>> violations = validator.validate(dto);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Дата начала должна быть в настоящем или будущем");
        }

        @Test
        @DisplayName("start в будущем должен проходить")
        void futureStart_shouldPass() {
            BookingGatewayRequestDto dto = new BookingGatewayRequestDto(1L,
                    LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));
            Set<ConstraintViolation<BookingGatewayRequestDto>> violations = validator.validate(dto);

            assertThat(violations).isEmpty();
        }
    }

    @Nested
    @DisplayName("Валидация поля end")
    class EndValidationTests {

        @Test
        @DisplayName("null end должен вызывать ошибку")
        void nullEnd_shouldFail() {
            BookingGatewayRequestDto dto = new BookingGatewayRequestDto(1L,
                    LocalDateTime.now().plusDays(1), null);
            Set<ConstraintViolation<BookingGatewayRequestDto>> violations = validator.validate(dto);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Дата окончания не может быть пустой");
        }

        @Test
        @DisplayName("end в прошлом должен вызывать ошибку @Future")
        void pastEnd_shouldFail() {
            BookingGatewayRequestDto dto = new BookingGatewayRequestDto(1L,
                    LocalDateTime.now().plusDays(1), LocalDateTime.now().minusDays(1));
            Set<ConstraintViolation<BookingGatewayRequestDto>> violations = validator.validate(dto);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Дата окончания должна быть в будущем");
        }

        @Test
        @DisplayName("end в будущем должен проходить")
        void futureEnd_shouldPass() {
            BookingGatewayRequestDto dto = new BookingGatewayRequestDto(1L,
                    LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));
            Set<ConstraintViolation<BookingGatewayRequestDto>> violations = validator.validate(dto);

            assertThat(violations).isEmpty();
        }
    }

    @Nested
    @DisplayName("Комплексная валидация")
    class FullValidationTests {

        @Test
        @DisplayName("Полностью валидный Booking должен проходить")
        void fullyValidBooking_shouldPass() {
            BookingGatewayRequestDto dto = new BookingGatewayRequestDto(1L,
                    LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));
            Set<ConstraintViolation<BookingGatewayRequestDto>> violations = validator.validate(dto);

            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("Booking со всеми невалидными полями должен возвращать ошибки")
        void allInvalidFields_shouldReturnErrors() {
            BookingGatewayRequestDto dto = new BookingGatewayRequestDto(null, null, null);
            Set<ConstraintViolation<BookingGatewayRequestDto>> violations = validator.validate(dto);

            assertThat(violations).hasSize(3);
        }
    }
}