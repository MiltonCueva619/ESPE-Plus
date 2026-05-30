package com.espe_plus.persistence.repository;

import com.espe_plus.persistence.HardwareEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HardwareRepository extends JpaRepository<HardwareEntity, Long> {
}
