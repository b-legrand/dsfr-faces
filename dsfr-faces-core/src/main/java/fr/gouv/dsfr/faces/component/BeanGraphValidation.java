package fr.gouv.dsfr.faces.component;

import jakarta.faces.context.FacesContext;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Bean Validation calls of {@code dsfr:graphValidator}, in their own class: loaded only when used, so that a
 * runtime without Bean Validation only fails there ({@code NoClassDefFoundError}, caught by the component).
 */
final class BeanGraphValidation {

    /** Application attribute of the Faces BeanValidator (same factory as field validation). */
    private static final String FACTORY_KEY = "jakarta.faces.validator.beanValidator.ValidatorFactory";

    private BeanGraphValidation() {
    }

    /** Messages of the constraint violations of {@code object}, in a stable order. */
    static List<String> validate(FacesContext context, Object object, Object groups) {
        Map<String, Object> application = context.getExternalContext().getApplicationMap();
        ValidatorFactory factory = application.get(FACTORY_KEY) instanceof ValidatorFactory f ? f : null;
        if (factory == null) {
            factory = Validation.buildDefaultValidatorFactory();
            application.put(FACTORY_KEY, factory);
        }
        List<String> messages = new ArrayList<>();
        factory.getValidator().validate(object, groups(groups)).stream()
                .sorted(java.util.Comparator.comparing((ConstraintViolation<Object> v) -> v.getPropertyPath().toString())
                        .thenComparing(ConstraintViolation::getMessage))
                .forEach(v -> messages.add(v.getMessage()));
        return messages;
    }

    /** {@code Class}, {@code Class[]}, collection, or class names separated by commas / spaces. */
    private static Class<?>[] groups(Object groups) {
        List<Class<?>> result = new ArrayList<>();
        if (groups instanceof Class<?> c) {
            result.add(c);
        } else if (groups instanceof Class<?>[] array) {
            result.addAll(List.of(array));
        } else if (groups instanceof Collection<?> collection) {
            for (Object g : collection) {
                result.addAll(List.of(groups(g)));
            }
        } else if (groups != null && !groups.toString().isBlank()) {
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            for (String name : groups.toString().trim().split("[\\s,]+")) {
                try {
                    result.add(Class.forName(name, true, loader));
                } catch (ClassNotFoundException e) {
                    throw new IllegalArgumentException("graphValidator : groupe introuvable " + name, e);
                }
            }
        }
        return result.toArray(new Class<?>[0]);
    }
}
