package io.bootify.ecommerce.service;

import io.bootify.ecommerce.domain.OrderItems;
import io.bootify.ecommerce.domain.Orders;
import io.bootify.ecommerce.domain.Products;
import io.bootify.ecommerce.events.BeforeDeleteOrders;
import io.bootify.ecommerce.events.BeforeDeleteProducts;
import io.bootify.ecommerce.model.OrderItemsDTO;
import io.bootify.ecommerce.repos.OrderItemsRepository;
import io.bootify.ecommerce.repos.OrdersRepository;
import io.bootify.ecommerce.repos.ProductsRepository;
import io.bootify.ecommerce.util.NotFoundException;
import io.bootify.ecommerce.util.ReferencedException;
import java.util.List;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class OrderItemsService {

    private final OrderItemsRepository orderItemsRepository;
    private final OrdersRepository ordersRepository;
    private final ProductsRepository productsRepository;

    public OrderItemsService(final OrderItemsRepository orderItemsRepository,
            final OrdersRepository ordersRepository, final ProductsRepository productsRepository) {
        this.orderItemsRepository = orderItemsRepository;
        this.ordersRepository = ordersRepository;
        this.productsRepository = productsRepository;
    }

    public List<OrderItemsDTO> findAll() {
        final List<OrderItems> orderItemses = orderItemsRepository.findAll(Sort.by("orderItemId"));
        return orderItemses.stream()
                .map(orderItems -> mapToDTO(orderItems, new OrderItemsDTO()))
                .toList();
    }

    public OrderItemsDTO get(final Long orderItemId) {
        return orderItemsRepository.findById(orderItemId)
                .map(orderItems -> mapToDTO(orderItems, new OrderItemsDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public Long create(final OrderItemsDTO orderItemsDTO) {
        final OrderItems orderItems = new OrderItems();
        mapToEntity(orderItemsDTO, orderItems);
        return orderItemsRepository.save(orderItems).getOrderItemId();
    }

    public void update(final Long orderItemId, final OrderItemsDTO orderItemsDTO) {
        final OrderItems orderItems = orderItemsRepository.findById(orderItemId)
                .orElseThrow(NotFoundException::new);
        mapToEntity(orderItemsDTO, orderItems);
        orderItemsRepository.save(orderItems);
    }

    public void delete(final Long orderItemId) {
        final OrderItems orderItems = orderItemsRepository.findById(orderItemId)
                .orElseThrow(NotFoundException::new);
        orderItemsRepository.delete(orderItems);
    }

    private OrderItemsDTO mapToDTO(final OrderItems orderItems, final OrderItemsDTO orderItemsDTO) {
        orderItemsDTO.setOrderItemId(orderItems.getOrderItemId());
        orderItemsDTO.setQuantity(orderItems.getQuantity());
        orderItemsDTO.setPrice(orderItems.getPrice());
        orderItemsDTO.setOrderItems(orderItems.getOrderItems() == null ? null : orderItems.getOrderItems().getOrderId());
        orderItemsDTO.setProduct(orderItems.getProduct() == null ? null : orderItems.getProduct().getProductId());
        return orderItemsDTO;
    }

    private OrderItems mapToEntity(final OrderItemsDTO orderItemsDTO, final OrderItems orderItems) {
        orderItems.setQuantity(orderItemsDTO.getQuantity());
//        orderItems.setPrice(orderItemsDTO.getPrice());
//        final Orders orderItems = orderItemsDTO.getOrderItems() == null ? null : ordersRepository.findById(orderItemsDTO.getOrderItems())
//                .orElseThrow(() -> new NotFoundException("orderItems not found"));
//        orderItems.setOrderItems(orderItems);
//        final Products product = orderItemsDTO.getProduct() == null ? null : productsRepository.findById(orderItemsDTO.getProduct())
//                .orElseThrow(() -> new NotFoundException("product not found"));
//        orderItems.setProduct(product);
        return orderItems;
    }

    public boolean productExists(final Long productId) {
        return orderItemsRepository.existsByProductProductId(productId);
    }

    @EventListener(BeforeDeleteOrders.class)
    public void on(final BeforeDeleteOrders event) {
        final ReferencedException referencedException = new ReferencedException();
        final OrderItems orderItemsOrderItems = orderItemsRepository.findFirstByOrderItemsOrderId(event.getOrderId());
        if (orderItemsOrderItems != null) {
            referencedException.setKey("orders.orderItems.orderItems.referenced");
            referencedException.addParam(orderItemsOrderItems.getOrderItemId());
            throw referencedException;
        }
    }

    @EventListener(BeforeDeleteProducts.class)
    public void on(final BeforeDeleteProducts event) {
        final ReferencedException referencedException = new ReferencedException();
        final OrderItems productOrderItems = orderItemsRepository.findFirstByProductProductId(event.getProductId());
        if (productOrderItems != null) {
            referencedException.setKey("products.orderItems.product.referenced");
            referencedException.addParam(productOrderItems.getOrderItemId());
            throw referencedException;
        }
    }

}
