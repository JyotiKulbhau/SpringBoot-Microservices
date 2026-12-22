package com.orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.orderservice.entity.CustomerOrder;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

}
