package io.bootify.ecommerce.model;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;

import io.bootify.ecommerce.service.OrderItemsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Map;
import org.springframework.web.servlet.HandlerMapping;


/**
 * Validate that the product value isn't taken yet.
 */
@Target({ FIELD, METHOD, ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(
        validatedBy = OrderItemsProductUnique.OrderItemsProductUniqueValidator.class
)
public @interface OrderItemsProductUnique {

    String message() default "{Exists.orderItems.product}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class OrderItemsProductUniqueValidator implements ConstraintValidator<OrderItemsProductUnique, Long> {

        private final OrderItemsService orderItemsService;
        private final HttpServletRequest request;

        public OrderItemsProductUniqueValidator(final OrderItemsService orderItemsService,
                final HttpServletRequest request) {
            this.orderItemsService = orderItemsService;
            this.request = request;
        }

        @Override
        public boolean isValid(final Long value, final ConstraintValidatorContext cvContext) {
            if (value == null) {
                // no value present
                return true;
            }
            @SuppressWarnings("unchecked") final Map<String, String> pathVariables =
                    ((Map<String, String>)request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE));
            final String currentId = pathVariables.get("orderItemId");
            if (currentId != null && value.equals(orderItemsService.get(Long.parseLong(currentId)).getProduct())) {
                // value hasn't changed
                return true;
            }
            return !orderItemsService.productExists(value);
        }

    }

}
