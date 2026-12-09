package ru.practicum.shareit.item.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ItemGatewayResponseDto {
    private Long id;
    private String name;
    private String description;
    private Boolean available;
    private BookingInfoGatewayDto lastBooking;
    private BookingInfoGatewayDto nextBooking;
    private List<CommentGatewayResponseDto> comments;
}
