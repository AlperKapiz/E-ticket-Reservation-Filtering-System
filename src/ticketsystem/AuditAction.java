package ticketsystem;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom runtime annotation used to mark important operations in TicketSystem.
 * Annotated methods are inspected via reflection in TicketSystem.getAuditedOperationsReport().
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface AuditAction {
	String description();
	String category() default "GENERAL";
}
