package io.h2o.GameParlour.license;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LicenseInfoRepository extends JpaRepository<LicenseInfo, Long> {
}
