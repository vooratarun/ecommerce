package io.bootify.ecommerce.service;

import io.bootify.ecommerce.domain.Orders;
import io.bootify.ecommerce.domain.User;
import io.bootify.ecommerce.events.BeforeDeleteOrders;
import io.bootify.ecommerce.events.BeforeDeleteUser;
import io.bootify.ecommerce.model.OrdersDTO;
import io.bootify.ecommerce.repos.OrdersRepository;
import io.bootify.ecommerce.repos.UserRepository;
import io.bootify.ecommerce.util.NotFoundException;
import io.bootify.ecommerce.util.ReferencedException;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class OrdersService {

    private final OrdersRepository ordersRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher publisher;

    public OrdersService(final OrdersRepository ordersRepository,
            final UserRepository userRepository, final ApplicationEventPublisher publisher) {
        this.ordersRepository = ordersRepository;
        this.userRepository = userRepository;
        this.publisher = publisher;
    }

    public List<OrdersDTO> findAll() {
        final List<Orders> orderses = ordersRepository.findAll(Sort.by("orderId"));
        return orderses.stream()
                .map(orders -> mapToDTO(orders, new OrdersDTO()))
                .toList();
    }

    public OrdersDTO get(final Long orderId) {
        return ordersRepository.findById(orderId)
                .map(orders -> mapToDTO(orders, new OrdersDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final OrdersDTO ordersDTO) {
        final Orders orders = new Orders();
        mapToEntity(ordersDTO, orders);
        return ordersRepository.save(orders).getOrderId();
    }

    public void update(final Long orderId, final OrdersDTO ordersDTO) {
        final Orders orders = ordersRepository.findById(orderId)
                .orElseThrow(NotFoundException::new);
        mapToEntity(ordersDTO, orders);
        ordersRepository.save(orders);
    }

    public void delete(final Long orderId) {
        final Orders orders = ordersRepository.findById(orderId)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteOrders(orderId));
        ordersRepository.delete(orders);
    }

    private OrdersDTO mapToDTO(final Orders orders, final OrdersDTO ordersDTO) {
        ordersDTO.setOrderId(orders.getOrderId());
        ordersDTO.setTotalAmount(orders.getTotalAmount());
        ordersDTO.setStatus(orders.getStatus());
        ordersDTO.setCreatedAt(orders.getCreatedAt());
        ordersDTO.setUpdatedAt(orders.getUpdatedAt());
        ordersDTO.setUser(orders.getUser() == null ? null : orders.getUser().getUserId());
        return ordersDTO;
    }

    private Orders mapToEntity(final OrdersDTO ordersDTO, final Orders orders) {
        orders.setTotalAmount(ordersDTO.getTotalAmount());
        orders.setStatus(ordersDTO.getStatus());
        orders.setCreatedAt(ordersDTO.getCreatedAt());
        orders.setUpdatedAt(ordersDTO.getUpdatedAt());
        final User user = ordersDTO.getUser() == null ? null : userRepository.findById(ordersDTO.getUser())
                .orElseThrow(() -> new NotFoundException("user not found"));
        orders.setUser(user);
        return orders;
    }

    @EventListener(BeforeDeleteUser.class)
    public void on(final BeforeDeleteUser event) {
        final ReferencedException referencedException = new ReferencedException();
        final Orders userOrders = ordersRepository.findFirstByUserUserId(event.getUserId());
        if (userOrders != null) {
            referencedException.setKey("user.orders.user.referenced");
            referencedException.addParam(userOrders.getOrderId());
            throw referencedException;
        }
    }

}
