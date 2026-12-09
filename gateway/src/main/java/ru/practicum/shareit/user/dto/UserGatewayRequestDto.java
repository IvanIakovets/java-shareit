package ru.practicum.shareit.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import ru.practicum.shareit.validation.ValidationGatewayGroups;

@Data
@AllArgsConstructor
public class UserGatewayRequestDto {
    @NotBlank(groups = ValidationGatewayGroups.Create.class, message = "Имя не может быть пустым")
    private String name;

    @NotBlank(groups = ValidationGatewayGroups.Create.class, message = "Email не может быть пустым")
    @Email(groups = {ValidationGatewayGroups.Create.class, ValidationGatewayGroups.Update.class}, message = "Некорректный формат email")
    private String email;
}
