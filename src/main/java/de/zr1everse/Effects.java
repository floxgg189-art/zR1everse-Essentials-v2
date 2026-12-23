package de.zr1everse;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class Effects {
    private static LivingEntity target;
    private static int ticksLeft;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && Config.get.enabled && entity instanceof LivingEntity living) {
                target = living;
                ticksLeft = 100;
                if (Config.get.maceEffects && player.getMainHandItem().is(Items.MACE)) {
                    BURSTS.add(new Burst(living, Config.get.maceStyle));
                }
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null) BURSTS.clear();
            else if (!client.isPaused()) tickBursts(client.level);
            if (target == null) return;
            if (client.level == null || target.level() != client.level || --ticksLeft <= 0) {
                target = null;
            } else if (target.isDeadOrDying()) {
                if (Config.get.enabled && Config.get.killEffects) {
                    BURSTS.add(new Burst(target, Config.get.killStyle));
                }
                target = null;
            }
        });
    }

    /** Laufende Animation: Schockwelle, Doppelspirale, Explosion oben. */
    private static final class Burst {
        final Level level;
        final double x, y, z;
        final int style;
        int age;

        Burst(LivingEntity e, int style) {
            this.style = style;
            level = e.level();
            x = e.getX();
            y = e.getY();
            z = e.getZ();
        }
    }

    private static final List<Burst> BURSTS = new ArrayList<>();

    private static void tickBursts(Level current) {
        BURSTS.removeIf(b -> b.level != current || b.age > 20);
        for (Burst b : BURSTS) {
            switch (b.style) {
                case 1 -> lightning(b);
                case 2 -> icicles(b);
                case 3 -> whirl(b);
                default -> frost(b);
            }
            b.age++;
        }
    }

    private static void frost(Burst b) {
            if (b.age == 0) {
                for (int i = 0; i < 48; i++) {
                    double a = Math.PI * 2 * i / 48;
                    b.level.addParticle(ParticleTypes.SNOWFLAKE, b.x, b.y + 0.1, b.z,
                            Math.cos(a) * 0.4, 0.01, Math.sin(a) * 0.4);
                }
            }
            if (b.age < 14) {
                for (int arm = 0; arm < 2; arm++) {
                    double a = b.age * 0.6 + Math.PI * arm;
                    double r = 1.1 - b.age * 0.06;
                    b.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                            b.x + Math.cos(a) * r, b.y + b.age * 0.18, b.z + Math.sin(a) * r, 0, 0.01, 0);
                }
            }
            if (b.age == 14) {
                for (int i = 0; i < 60; i++) {
                    double h = 1 - 2 * (i + 0.5) / 60;
                    double r = Math.sqrt(1 - h * h);
                    double a = i * 2.39996;
                    b.level.addParticle(ParticleTypes.END_ROD, b.x, b.y + 2.5, b.z,
                            Math.cos(a) * r * 0.22, h * 0.22, Math.sin(a) * r * 0.22);
                }
            }
    }

    /** Gezackter Blitz von oben, danach Funken am Boden. */
    private static void lightning(Burst b) {
        if (b.age == 0 || b.age == 4) {
            double x = 0, z = 0;
            for (int i = 60; i >= 0; i--) {
                if (i % 6 == 0) {
                    x = (Math.random() - 0.5) * 0.8;
                    z = (Math.random() - 0.5) * 0.8;
                }
                b.level.addParticle(ParticleTypes.END_ROD, b.x + x, b.y + i * 0.1, b.z + z, 0, 0, 0);
            }
            for (int i = 0; i < 30; i++) {
                double a = Math.PI * 2 * i / 30;
                b.level.addParticle(ParticleTypes.ELECTRIC_SPARK, b.x, b.y + 0.2, b.z,
                        Math.cos(a) * 1.5, 0.3, Math.sin(a) * 1.5);
            }
        }
    }

    /** Eiszapfen wachsen ringfoermig aus dem Boden. */
    private static void icicles(Burst b) {
        if (b.age >= 12) return;
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8;
            double r = 1.2 - b.age * 0.02;
            b.level.addParticle(ParticleTypes.END_ROD,
                    b.x + Math.cos(a) * r, b.y + b.age * 0.12, b.z + Math.sin(a) * r, 0, 0, 0);
            b.level.addParticle(ParticleTypes.SNOWFLAKE,
                    b.x + Math.cos(a) * r, b.y + 0.1, b.z + Math.sin(a) * r, 0, 0.02, 0);
        }
    }

    /** Schneewirbel, der sich nach oben oeffnet. */
    private static void whirl(Burst b) {
        for (int i = 0; i < 12; i++) {
            double h = (b.age + i / 12.0) * 0.14;
            double a = b.age * 0.7 + i * 0.9;
            double r = 0.25 + h * 0.4;
            b.level.addParticle(ParticleTypes.SNOWFLAKE,
                    b.x + Math.cos(a) * r, b.y + h, b.z + Math.sin(a) * r, 0, 0, 0);
        }
    }
}
