package com.example.lucid.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

/** Raises rare, seed-driven climate ridges into high-relief Windigo massifs. */
public record WindigoMountainDensityFunction(
        DensityFunction normal,
        DensityFunction continents,
        DensityFunction erosion,
        DensityFunction ridges) implements DensityFunction {
    private static final double MAX_MOUNTAIN_DENSITY = 2.3;
    public static final KeyDispatchDataCodec<WindigoMountainDensityFunction> CODEC = KeyDispatchDataCodec.of(
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    DensityFunction.CODEC.fieldOf("normal").forGetter(WindigoMountainDensityFunction::normal),
                    DensityFunction.CODEC.fieldOf("continents").forGetter(WindigoMountainDensityFunction::continents),
                    DensityFunction.CODEC.fieldOf("erosion").forGetter(WindigoMountainDensityFunction::erosion),
                    DensityFunction.CODEC.fieldOf("ridges").forGetter(WindigoMountainDensityFunction::ridges))
                    .apply(instance, WindigoMountainDensityFunction::new)));

    @Override
    public double compute(FunctionContext context) {
        double normalDensity = this.normal.compute(context);
        WindigoMountainField.Sample field = WindigoMountainField.sample(
                this.continents.compute(context),
                this.erosion.compute(context),
                this.ridges.compute(context));
        if (!field.affectsTerrain()) {
            return normalDensity;
        }

        double vertical = smoothstep(64.0, 232.0, context.blockY()) * 1.5;
        double mountainEnvelope = Math.max(0.0, field.heightDensity() - vertical);
        double raisedDensity = normalDensity + mountainEnvelope;

        // Vanilla cave noise is designed for normal terrain heights. Fade in a solid
        // envelope above the foothills so that noise cannot expose a horizontal cave
        // band across the added upper mountain, while retaining caves underground.
        double solidBlend = smoothstep(96.0, 136.0, context.blockY());
        double solidDensity = Math.max(raisedDensity, mountainEnvelope * 0.55);
        return raisedDensity + (solidDensity - raisedDensity) * solidBlend;
    }

    private static double smoothstep(double edge0, double edge1, double value) {
        double t = Math.max(0.0, Math.min(1.0, (value - edge0) / (edge1 - edge0)));
        return t * t * (3.0 - 2.0 * t);
    }

    @Override
    public void fillArray(double[] output, ContextProvider contextProvider) {
        for (int index = 0; index < output.length; index++) {
            output[index] = this.compute(contextProvider.forIndex(index));
        }
    }

    @Override
    public DensityFunction mapChildren(Visitor visitor) {
        return new WindigoMountainDensityFunction(
                visitor.apply(this.normal),
                visitor.apply(this.continents),
                visitor.apply(this.erosion),
                visitor.apply(this.ridges));
    }

    @Override
    public double minValue() {
        return this.normal.minValue();
    }

    @Override
    public double maxValue() {
        return this.normal.maxValue() + MAX_MOUNTAIN_DENSITY;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
