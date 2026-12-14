package com.Ekart.EMart.service;




import java.math.BigDecimal;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;


import com.Ekart.EMart.dto.CreateOrderRequest;
import com.Ekart.EMart.dto.OrderItemDto;
import com.Ekart.EMart.dto.OrderListDto;
import com.Ekart.EMart.dto.OrderResponseDto;
import com.Ekart.EMart.dto.OrdersDto;
import com.Ekart.EMart.entity.OrderItem;
import com.Ekart.EMart.entity.Orders;
import com.Ekart.EMart.entity.Product;
import com.Ekart.EMart.exception.EmptyOrderException;
import com.Ekart.EMart.exception.InsufficientStockException;
import com.Ekart.EMart.exception.ProductNotFoundException;
import com.Ekart.EMart.exception.ReferenceIdNotFoundException;
import com.Ekart.EMart.repository.OrderRepository;
import com.Ekart.EMart.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import jakarta.transaction.Transactional;

@Service
public class OrderService {
	@Autowired
	private ProductRepository prodRepo;
	@Autowired
	private OrderRepository orderRepo;
	@Autowired
	private InventoryManagement inventory;
	
	//Order Status
	private final String[] statusList = {"PENDING","COMPLETED","REJECTED","CANCELLED"};
	
	
	
	@Transactional
	public OrderResponseDto createOrder(CreateOrderRequest orderreq) {
		
		    if (orderreq.getOrderlist() == null || orderreq.getOrderlist().isEmpty()) {
		        throw new EmptyOrderException();
		    }

		    Orders orders = new Orders();
		  

		    OrderResponseDto res = new OrderResponseDto();

		    BigDecimal totalItemPrice = BigDecimal.ZERO;
		    BigDecimal taxAmount      = BigDecimal.ZERO;
		    BigDecimal totalAmount    = BigDecimal.ZERO;
		    String status = statusList[0];

		    String refid = UUID.randomUUID().toString();
		    res.setReferenceId(refid);

		    for (OrderListDto order : orderreq.getOrderlist()) {
		        OrderItem oi = new OrderItem();

		        Product product = prodRepo.findById(order.getProductId())
		                .orElseThrow(() -> new ProductNotFoundException(order.getProductId()));
		        oi.setProduct(product);

		        if (order.getQuantity() <= product.getStock()) {
		            oi.setQuantity(order.getQuantity());
		            // stock Updation
		            
		            inventory.stockUpdation(product, oi, true);
		            
		        } else {
		            throw new InsufficientStockException(
		                    order.getProductId(), order.getQuantity(), product.getStock());
		        }

		        oi.setName(product.getName());
		        oi.setImage(product.getImages().isEmpty() ? null : product.getImages().get(0).getPublicId());
		        oi.setPrice(product.getPrice());

		        // ✅ Fixed: multiply + reassign
		        totalItemPrice = totalItemPrice.add(
		                BigDecimal.valueOf(product.getPrice()).multiply(BigDecimal.valueOf(order.getQuantity()))
		        );

		        orders.getOrderlist().add(oi);
		        
		     
			   
		    }

		    // ✅ Fixed: add() instead of +
		    totalAmount = totalItemPrice.add(taxAmount);

		    orders.setStatus(status);
		    orders.setTaxPrice(taxAmount);
		    orders.setTotalItemPrice(totalItemPrice);
		    orders.setTotalAmount(totalAmount);
		    orders.setReferenceId(refid);

		    orderRepo.save(orders);

		    // Consider echoing totals back to the client
		    res.setStatus(status);
		    res.setTotalItemPrice(totalItemPrice);
		    res.setTaxPrice(taxAmount);
		    res.setTotalAmount(totalAmount);
		    
		    

		    return res;
		}
	
	public OrdersDto convertOrderDto(Orders o) {
		OrdersDto orders = new OrdersDto();
		orders.setReferenceId(o.getReferenceId());
		
		List<OrderItem> orderlist = o.getOrderlist();
		List<OrderItemDto> orderlists = orderlist.stream().map(order -> convertOrderList(order) ).collect(Collectors.toList());
		
		orders.setOrderlist(orderlists);
		orders.setStatus(o.getStatus());
		orders.setTotalItemPrice(o.getTotalItemPrice());
		orders.setTaxPrice(o.getTaxPrice());
		orders.setTotalAmount(o.getTotalAmount());
		
		return orders;
	}
	
	private OrderItemDto convertOrderList(OrderItem order) {
		OrderItemDto dto = new OrderItemDto();
		dto.setId(order.getProduct().getId());
		dto.setName(order.getName());
		dto.setPrice(order.getPrice());
		dto.setQuantity(order.getQuantity());
		dto.setImage(order.getImage());
		
		return dto;
	}

	public OrdersDto findByReferenceID(String refid) {
		 Orders orders = orderRepo.findByReferenceId(refid).orElseThrow(() -> new ReferenceIdNotFoundException(refid));
		 OrdersDto convertOrderDto = convertOrderDto(orders);
		 return convertOrderDto;
	}

	public List<OrdersDto> findAllOrders() {
		return orderRepo.findAllByOrderByIdDesc().stream().map(this::convertOrderDto).collect(Collectors.toList());
	}
	
	//===========================================================
	//			Order Remove and Updation
	//===========================================================
		
	@Transactional
	public OrdersDto updateStatus(String refid, String requestedStatus) {
		Orders orders = orderRepo.findByReferenceId(refid).orElseThrow(() -> new ReferenceIdNotFoundException(refid));
		String next = requestedStatus == null ? "" : requestedStatus.trim().toUpperCase();
		if (!List.of(statusList).contains(next)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported order status");
		}
		String current = orders.getStatus() == null ? "PENDING" : orders.getStatus().toUpperCase();
		if (!current.equals("PENDING") && !current.equals(next)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending orders can be updated");
		}
		if (!current.equals(next) && (next.equals("CANCELLED") || next.equals("REJECTED"))) {
			orders.getOrderlist().forEach(item -> {
				if (item.getProduct() != null) inventory.stockUpdation(item.getProduct(), item, false);
			});
		}
		orders.setStatus(next);
		return convertOrderDto(orders);
	}

	@Transactional
	public void deleteOrder(String refid) {
		Orders orders = orderRepo.findByReferenceId(refid).orElseThrow(() -> new ReferenceIdNotFoundException(refid));
		String status = orders.getStatus() == null ? "PENDING" : orders.getStatus().toUpperCase();
		if (status.equals("PENDING")) {
			orders.getOrderlist().forEach(item -> {
				if (item.getProduct() != null) inventory.stockUpdation(item.getProduct(), item, false);
			});
		}
		orderRepo.delete(orders);
	}
}
