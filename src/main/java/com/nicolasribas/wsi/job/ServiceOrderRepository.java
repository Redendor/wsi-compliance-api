package com.nicolasribas.wsi.job;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {

    boolean existsByOrderCode(String orderCode);
}
