package com.wildfire.render;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Puts custom armor geometry through the same shader pass as vanilla armor under Angelica. */
final class AngelicaArmorGlint {

    private static final AngelicaArmorGlint HOOKS = findHooks();

    private final Object glintCondition;
    private final Method setupCondition;
    private final Method teardownCondition;
    private final Method beginGlint;
    private final Method endGlint;

    private AngelicaArmorGlint(Field glint, Class<?> programs, Class<?> shaderGlint)
            throws ReflectiveOperationException {
        glintCondition = glint.get(null);
        setupCondition = programs.getMethod("setupSpecialRenderCondition", glint.getType());
        teardownCondition = programs.getMethod("teardownSpecialRenderCondition");
        beginGlint = shaderGlint.getMethod("beginGlint");
        endGlint = shaderGlint.getMethod("endGlint");
    }

    private static AngelicaArmorGlint findHooks() {
        try {
            ClassLoader loader = AngelicaArmorGlint.class.getClassLoader();
            Class<?> condition = loader.loadClass("net.coderbot.iris.gbuffer_overrides.matching.SpecialCondition");
            Class<?> programs = loader.loadClass("net.coderbot.iris.layer.GbufferPrograms");
            Class<?> shaderGlint = loader.loadClass("com.gtnewhorizons.angelica.shadercompat.ShaderGlint");
            return new AngelicaArmorGlint(condition.getField("GLINT"), programs, shaderGlint);
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            // Older renderers and plain Forge use the fixed-function glint pass.
            return null;
        }
    }

    static void render(Runnable draw) {
        if (HOOKS == null) {
            draw.run();
            return;
        }
        HOOKS.renderWithShader(draw);
    }

    private void renderWithShader(Runnable draw) {
        invoke(setupCondition, glintCondition);
        try {
            invoke(beginGlint);
            try {
                draw.run();
            } finally {
                invoke(endGlint);
            }
        } finally {
            invoke(teardownCondition);
        }
    }

    private static void invoke(Method hook, Object... arguments) {
        try {
            hook.invoke(null, arguments);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not enter or leave Angelica's armor glint pass", failure);
        }
    }
}
