package ru.practicum.shareit.user.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.practicum.shareit.validation.ValidationGatewayGroups;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Тестирование валидации UserGatewayRequestDto")
class UserValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Nested
    @DisplayName("Валидация поля name")
    class NameValidationTests {

        @Test
        @DisplayName("null name должен вызывать ошибку @NotBlank")
        void nullName_shouldFail() {
            UserGatewayRequestDto dto = new UserGatewayRequestDto(null, "user@example.com");
            Set<ConstraintViolation<UserGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Имя не может быть пустым");
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        @DisplayName("Пустой или пробельный name должен вызывать ошибку")
        void emptyOrBlankName_shouldFail(String name) {
            UserGatewayRequestDto dto = new UserGatewayRequestDto(name, "user@example.com");
            Set<ConstraintViolation<UserGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Имя не может быть пустым");
        }

        @Test
        @DisplayName("Валидное имя должно проходить")
        void validName_shouldPass() {
            UserGatewayRequestDto dto = new UserGatewayRequestDto("Ivan", "user@example.com");
            Set<ConstraintViolation<UserGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations).isEmpty();
        }
    }

    @Nested
    @DisplayName("Валидация поля email")
    class EmailValidationTests {

        @Test
        @DisplayName("null email должен вызывать ошибку @NotBlank")
        void nullEmail_shouldFail() {
            UserGatewayRequestDto dto = new UserGatewayRequestDto("Ivan", null);
            Set<ConstraintViolation<UserGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Email не может быть пустым");
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   ", "plainaddress", "@missingusername.com", "username@.com", "user@domain..com"})
        @DisplayName("Невалидные email должны вызывать ошибку")
        void invalidEmail_shouldFail(String email) {
            UserGatewayRequestDto dto = new UserGatewayRequestDto("Ivan", email);
            Set<ConstraintViolation<UserGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getPropertyPath)
                    .extracting(path -> path.toString())
                    .contains("email");
        }

        @ParameterizedTest
        @ValueSource(strings = {"user@example.com", "user.name@example.com", "user+filter@example.com", "123@example.com"})
        @DisplayName("Валидные email должны проходить")
        void validEmail_shouldPass(String email) {
            UserGatewayRequestDto dto = new UserGatewayRequestDto("Ivan", email);
            Set<ConstraintViolation<UserGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations).isEmpty();
        }
    }

    @Nested
    @DisplayName("Комплексная валидация")
    class FullValidationTests {

        @Test
        @DisplayName("Полностью валидный пользователь должен проходить")
        void fullyValidUser_shouldPass() {
            UserGatewayRequestDto dto = new UserGatewayRequestDto("Ivan", "user@example.com");
            Set<ConstraintViolation<UserGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("Пользователь со всеми невалидными полями должен возвращать ошибки")
        void allInvalidFields_shouldReturnErrors() {
            UserGatewayRequestDto dto = new UserGatewayRequestDto("", "invalid");
            Set<ConstraintViolation<UserGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations).hasSize(2);
        }
    }
}