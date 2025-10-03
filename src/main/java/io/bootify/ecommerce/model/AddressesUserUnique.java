package io.bootify.ecommerce.model;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;

import io.bootify.ecommerce.service.AddressesService;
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
        validatedBy = AddressesUserUnique.AddressesUserUniqueValidator.class
)
public @interface AddressesUserUnique {

    String message() default "{Exists.addresses.User}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class AddressesUserUniqueValidator implements ConstraintValidator<AddressesUserUnique, Long> {

        private final AddressesService addressesService;
        private final HttpServletRequest request;

        public AddressesUserUniqueValidator(final AddressesService addressesService,
                final HttpServletRequest request) {
            this.addressesService = addressesService;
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
            final String currentId = pathVariables.get("addressId");
            if (currentId != null && value.equals(addressesService.get(Long.parseLong(currentId)).getUser())) {
                // value hasn't changed
                return true;
            }
            return !addressesService.userExists(value);
        }

    }

}
