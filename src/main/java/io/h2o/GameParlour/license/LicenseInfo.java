package io.h2o.GameParlour.license;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class LicenseInfo {
    @Id
    private Long id = 1L;
    private String info;
//    private String infoHash;
}
