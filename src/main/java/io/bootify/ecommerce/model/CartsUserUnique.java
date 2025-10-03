package io.bootify.ecommerce.model;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;

import io.bootify.ecommerce.service.CartsService;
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
 * Validate that the user value isn't taken yet.
 */
@Target({ FIELD, METHOD, ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(
        validatedBy = CartsUserUnique.CartsUserUniqueValidator.class
)
public @interface CartsUserUnique {

    String message() default "{Exists.carts.user}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class CartsUserUniqueValidator implements ConstraintValidator<CartsUserUnique, Long> {

        private final CartsService cartsService;
        private final HttpServletRequest request;

        public CartsUserUniqueValidator(final CartsService cartsService,
                final HttpServletRequest request) {
            this.cartsService = cartsService;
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
            final String currentId = pathVariables.get("cartId");
            if (currentId != null && value.equals(cartsService.get(Long.parseLong(currentId)).getUser())) {
                // value hasn't changed
                return true;
            }
            return !cartsService.userExists(value);
        }

    }

}
