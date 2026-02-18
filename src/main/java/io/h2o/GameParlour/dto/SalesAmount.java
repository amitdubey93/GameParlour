package io.h2o.GameParlour.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SalesAmount {
    private Double salesAmount;
    private String salesDate;
}
