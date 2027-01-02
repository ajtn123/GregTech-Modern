package com.gregtechceu.gtceu.gametest.framework;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.gametest.util.TestRecipeType;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforgespi.language.ModFileScanData;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.lang.annotation.ElementType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Registers the {@link GameTest} methods of {@link GameTestHolder} classes as 26.1 GameTests, as NeoForge did before
 * 26.1.
 * <p>
 * Each method becomes a test function and a test instance, both named {@code <namespace>:<class>.<method>}. The tests
 * of one batch share a test environment, {@code gtceu:batch/<batch>}, whose setup and teardown run the batch's
 * {@link BeforeBatch} and {@link AfterBatch} methods; 26.1 batches tests by environment.
 */
@EventBusSubscriber(modid = GTCEu.MOD_ID)
public final class GTGameTests {

    public static final String DEFAULT_BATCH = "defaultBatch";

    private record TestMethod(Identifier id, Method method, GameTest annotation, Identifier structure) {}

    private static List<TestMethod> tests;
    private static Map<String, List<Method>> beforeBatch;
    private static Map<String, List<Method>> afterBatch;

    private GTGameTests() {}

    // GTRegistrate binds the machine recipe types at LOW. Read their slot counts after that.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerRecipeTypes(RegisterEvent event) {
        event.register(Registries.RECIPE_TYPE, TestRecipeType::register);
    }

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.TEST_ENVIRONMENT_DEFINITION_TYPE, GTCEu.id("batch"), () -> BatchEnvironment.CODEC);
        event.register(Registries.TEST_FUNCTION, helper -> {
            for (TestMethod test : tests()) {
                // the tests were written for the relative positions from before 26.1
                helper.register(test.id(), (Consumer<GameTestHelper>) gameTestHelper -> run(test.method(),
                        new LegacyOriginGameTestHelper(gameTestHelper.testInfo)));
            }
        });
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Map<String, Holder<TestEnvironmentDefinition<?>>> environments = new HashMap<>();
        for (TestMethod test : tests()) {
            GameTest annotation = test.annotation();
            String batch = annotation.batch();
            var environment = environments.computeIfAbsent(batch, name -> event.registerEnvironment(
                    GTCEu.id("batch/" + name.toLowerCase(Locale.ROOT)), new BatchEnvironment(name)));
            var data = new TestData<>(environment, test.structure(), annotation.timeoutTicks(),
                    (int) annotation.setupTicks(), annotation.required(),
                    // manual-only tests are registered only when their batch is asked for, which runs them
                    Rotation.values()[Math.floorMod(annotation.rotationSteps(), 4)], false,
                    annotation.attempts(), annotation.requiredSuccesses(), annotation.skyAccess(), 0);
            event.registerTest(test.id(), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, test.id()), data));
        }
    }

    private static synchronized List<TestMethod> tests() {
        if (tests == null) {
            discover();
        }
        return tests;
    }

    private static void discover() {
        tests = new ArrayList<>();
        beforeBatch = new LinkedHashMap<>();
        afterBatch = new LinkedHashMap<>();
        for (ModFileScanData scanData : ModList.get().getAllScanData()) {
            scanData.getAnnotatedBy(GameTestHolder.class, ElementType.TYPE).forEach(data -> {
                Class<?> holder;
                try {
                    // not initialised: a test class's static fields may need item components, which are not bound yet
                    holder = Class.forName(data.clazz().getClassName(), false, GTGameTests.class.getClassLoader());
                } catch (ClassNotFoundException e) {
                    throw new IllegalStateException("Cannot load GameTest holder " + data.clazz().getClassName(), e);
                }
                addHolder(holder);
            });
        }
        // -Dgtceu.gametest.batch=<batch> runs only that batch, including its manual-only tests
        String only = System.getProperty("gtceu.gametest.batch");
        if (only != null && !only.isBlank()) {
            tests.removeIf(test -> !test.annotation().batch().equalsIgnoreCase(only));
        } else {
            tests.removeIf(test -> test.annotation().manualOnly());
        }
        GTCEu.LOGGER.info("Found {} GameTests", tests.size());
    }

    private static void addHolder(Class<?> holder) {
        String namespace = holder.getAnnotation(GameTestHolder.class).value();
        String className = holder.getSimpleName().toLowerCase(Locale.ROOT);
        for (Method method : holder.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) continue;
            if (method.isAnnotationPresent(BeforeBatch.class)) {
                beforeBatch.computeIfAbsent(method.getAnnotation(BeforeBatch.class).batch(), b -> new ArrayList<>())
                        .add(method);
            }
            if (method.isAnnotationPresent(AfterBatch.class)) {
                afterBatch.computeIfAbsent(method.getAnnotation(AfterBatch.class).batch(), b -> new ArrayList<>())
                        .add(method);
            }
            GameTest annotation = method.getAnnotation(GameTest.class);
            if (annotation == null) continue;

            String methodName = method.getName().toLowerCase(Locale.ROOT);
            String template = annotation.template().isEmpty() ? methodName : annotation.template();
            PrefixGameTestTemplate prefix = method.getAnnotation(PrefixGameTestTemplate.class);
            if (prefix == null) prefix = holder.getAnnotation(PrefixGameTestTemplate.class);
            if (prefix == null || prefix.value()) template = className + "." + template;

            method.setAccessible(true);
            tests.add(new TestMethod(Identifier.fromNamespaceAndPath(namespace, className + "." + methodName),
                    method, annotation, Identifier.fromNamespaceAndPath(namespace, template.toLowerCase(Locale.ROOT))));
        }
    }

    private static void run(Method method, Object argument) {
        try {
            method.invoke(null, argument);
        } catch (InvocationTargetException e) {
            // rethrow what the test threw, so its assertion is reported as the failure
            if (e.getCause() instanceof RuntimeException runtimeException) throw runtimeException;
            if (e.getCause() instanceof Error error) throw error;
            throw new IllegalStateException(e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * The environment of one batch: it runs the batch's {@link BeforeBatch} methods when the batch starts and its
     * {@link AfterBatch} methods when it ends.
     */
    public record BatchEnvironment(String batch) implements TestEnvironmentDefinition<Object> {

        public static final MapCodec<BatchEnvironment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
                .group(Codec.STRING.fieldOf("batch").forGetter(BatchEnvironment::batch))
                .apply(instance, BatchEnvironment::new));

        @Override
        public Object setup(ServerLevel level) {
            tests();
            beforeBatch.getOrDefault(this.batch, List.of()).forEach(method -> run(method, level));
            return this;
        }

        @Override
        public void teardown(ServerLevel level, Object saveData) {
            afterBatch.getOrDefault(this.batch, List.of()).forEach(method -> run(method, level));
        }

        @Override
        public MapCodec<BatchEnvironment> codec() {
            return CODEC;
        }
    }
}
