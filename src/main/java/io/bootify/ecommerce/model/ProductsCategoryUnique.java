package io.bootify.ecommerce.model;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;

import io.bootify.ecommerce.service.ProductsService;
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
 * Validate that the category value isn't taken yet.
 */
@Target({ FIELD, METHOD, ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(
        validatedBy = ProductsCategoryUnique.ProductsCategoryUniqueValidator.class
)
public @interface ProductsCategoryUnique {

    String message() default "{Exists.products.category}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class ProductsCategoryUniqueValidator implements ConstraintValidator<ProductsCategoryUnique, Long> {

        private final ProductsService productsService;
        private final HttpServletRequest request;

        public ProductsCategoryUniqueValidator(final ProductsService productsService,
                final HttpServletRequest request) {
            this.productsService = productsService;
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
            final String currentId = pathVariables.get("productId");
            if (currentId != null && value.equals(productsService.get(Long.parseLong(currentId)).getCategory())) {
                // value hasn't changed
                return true;
            }
            return !productsService.categoryExists(value);
        }

    }

}
