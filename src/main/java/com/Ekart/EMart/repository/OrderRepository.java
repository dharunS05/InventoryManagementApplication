package com.Ekart.EMart.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Ekart.EMart.entity.Orders;

public interface OrderRepository extends JpaRepository<Orders, Long> {
	public Optional<Orders> findByReferenceId(String refId);
	public List<Orders> findAllByOrderByIdDesc();
}
