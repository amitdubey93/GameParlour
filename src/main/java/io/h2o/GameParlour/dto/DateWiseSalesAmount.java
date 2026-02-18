package io.h2o.GameParlour.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DateWiseSalesAmount {
    private LocalDate reportDate;
    private Double upiAmount;
    private Double cashAmount;
    private Double totalAmount;
}
