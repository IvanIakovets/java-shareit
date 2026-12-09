package ru.practicum.shareit.item.dto;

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

@DisplayName("Тестирование валидации ItemGatewayRequestDto")
class ItemValidationTest {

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
        @DisplayName("null name должен вызывать ошибку")
        void nullName_shouldFail() {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto(null, "desc", true, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Название не может быть пустым");
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        @DisplayName("Пустой или пробельный name должен вызывать ошибку")
        void emptyOrBlankName_shouldFail(String name) {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto(name, "desc", true, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Название не может быть пустым");
        }

        @Test
        @DisplayName("Валидное название должно проходить")
        void validName_shouldPass() {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto("Item", "desc", true, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations).isEmpty();
        }
    }

    @Nested
    @DisplayName("Валидация поля description")
    class DescriptionValidationTests {

        @Test
        @DisplayName("null description должен вызывать ошибку")
        void nullDescription_shouldFail() {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto("Item", null, true, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Описание не может быть пустым");
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        @DisplayName("Пустой или пробельный description должен вызывать ошибку")
        void emptyOrBlankDescription_shouldFail(String desc) {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto("Item", desc, true, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Описание не может быть пустым");
        }

        @Test
        @DisplayName("Валидное описание должно проходить")
        void validDescription_shouldPass() {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto("Item", "desc", true, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations).isEmpty();
        }
    }

    @Nested
    @DisplayName("Валидация поля available")
    class AvailableValidationTests {

        @Test
        @DisplayName("null available должен вызывать ошибку")
        void nullAvailable_shouldFail() {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto("Item", "desc", null, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations)
                    .isNotEmpty()
                    .extracting(ConstraintViolation::getMessage)
                    .contains("Статус доступности должен быть указан");
        }

        @Test
        @DisplayName("true available должен проходить")
        void trueAvailable_shouldPass() {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto("Item", "desc", true, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("false available должен проходить")
        void falseAvailable_shouldPass() {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto("Item", "desc", false, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations).isEmpty();
        }
    }

    @Nested
    @DisplayName("Комплексная валидация")
    class FullValidationTests {

        @Test
        @DisplayName("Полностью валидный Item должен проходить")
        void fullyValidItem_shouldPass() {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto("Item", "desc", true, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations).isEmpty();
        }

        @Test
        @DisplayName("Item со всеми невалидными полями должен возвращать ошибки")
        void allInvalidFields_shouldReturnErrors() {
            ItemGatewayRequestDto dto = new ItemGatewayRequestDto("", "", null, null);
            Set<ConstraintViolation<ItemGatewayRequestDto>> violations =
                    validator.validate(dto, ValidationGatewayGroups.Create.class);

            assertThat(violations).hasSize(3);
        }
    }
}