package fr.gouv.dsfr.faces.component;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Copies of a bean for {@code dsfr:graphValidator}. */
final class BeanCopies {

    private static final Logger LOG = Logger.getLogger(BeanCopies.class.getName());

    private BeanCopies() {
    }

    /**
     * Public {@code clone()} of a {@code Cloneable}, else a new instance of the class (CDI / proxy subclasses:
     * the first class that is not a proxy) with the read-write properties copied; {@code null} if impossible.
     */
    static Object copy(Object bean) {
        if (bean instanceof Cloneable) {
            try {
                Method clone = bean.getClass().getMethod("clone");
                return clone.invoke(bean);
            } catch (NoSuchMethodException e) {
                // Object.clone() is protected: copy the properties
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOG.log(Level.FINE, "graphValidator : clone() en échec", e);
            }
        }
        Class<?> type = userClass(bean.getClass());
        try {
            Object copy = type.getConstructor().newInstance();
            for (PropertyDescriptor property : Introspector.getBeanInfo(type, Object.class).getPropertyDescriptors()) {
                Method read = property.getReadMethod();
                Method write = property.getWriteMethod();
                if (read != null && write != null) {
                    write.invoke(copy, read.invoke(bean));
                }
            }
            return copy;
        } catch (ReflectiveOperationException | java.beans.IntrospectionException | RuntimeException e) {
            LOG.log(Level.FINE, "graphValidator : copie impossible de " + type.getName(), e);
            return null;
        }
    }

    /** The class of the bean behind a proxy subclass (Weld, OpenWebBeans…). */
    static Class<?> userClass(Class<?> type) {
        Class<?> current = type;
        while (current.getSuperclass() != null && current.getSuperclass() != Object.class
                && (current.isSynthetic() || current.getName().contains("$$") || current.getName().contains("$Proxy$")
                || current.getName().contains("_$$_"))) {
            current = current.getSuperclass();
        }
        return Modifier.isPublic(current.getModifiers()) ? current : type;
    }
}
