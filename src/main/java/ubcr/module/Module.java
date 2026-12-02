package ubcr.module;

/**
 * One feature of the plugin. Every module lives in its own package under {@code ubcr}.
 *
 * <p>The module's {@link #id()} is also its config section name: {@code modules.<id>}.
 * A module is only enabled when {@code modules.<id>.enabled} is true.
 */
public interface Module {

    /** Config section name under {@code modules}, e.g. {@code "distance"}. Lower-case, no spaces. */
    String id();

    /**
     * Called once when the module is enabled. Register listeners and commands through the context so
     * they are tracked and removed again in {@link ModuleContext#close()} when the module is disabled.
     */
    void enable(ModuleContext context);

    /** Called once when the module is disabled. Listeners registered through the context are removed afterwards. */
    void disable();
}
