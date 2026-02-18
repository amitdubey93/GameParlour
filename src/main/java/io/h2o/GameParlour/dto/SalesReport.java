package io.h2o.GameParlour.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SalesReport {

    private Long systemId;
    private String systemName;
    private Double upiAmount;
    private Double cashAmount;
    private Double totalAmount;

}
