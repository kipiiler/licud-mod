package com.example.lucid.worldgen;

import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;

/** Keeps vanilla Overworld biomes while reserving its largest cold peaks for Windigo country. */
public final class WindigoMountainBiomeSource extends BiomeSource {
    public static final MapCodec<WindigoMountainBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            MultiNoiseBiomeSourceParameterList.CODEC.fieldOf("preset").forGetter(source -> source.preset),
            Biome.CODEC.fieldOf("biome").forGetter(source -> source.windigoBiome),
            Biome.CODEC.fieldOf("transition_biome").forGetter(source -> source.transitionBiome))
            .apply(instance, WindigoMountainBiomeSource::new));

    private final Holder<MultiNoiseBiomeSourceParameterList> preset;
    private final Holder<Biome> windigoBiome;
    private final Holder<Biome> transitionBiome;
    private final MultiNoiseBiomeSource vanillaSource;

    public WindigoMountainBiomeSource(
            Holder<MultiNoiseBiomeSourceParameterList> preset,
            Holder<Biome> windigoBiome,
            Holder<Biome> transitionBiome) {
        this.preset = preset;
        this.windigoBiome = windigoBiome;
        this.transitionBiome = transitionBiome;
        this.vanillaSource = MultiNoiseBiomeSource.createFromPreset(preset);
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.concat(
                this.vanillaSource.possibleBiomes().stream(),
                Stream.of(this.windigoBiome, this.transitionBiome));
    }

    @Override
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, Climate.Sampler sampler) {
        Climate.TargetPoint climate = sampler.sample(quartX, quartY, quartZ);
        WindigoMountainField.Sample field = WindigoMountainField.sample(
                Climate.unquantizeCoord(climate.continentalness()),
                Climate.unquantizeCoord(climate.erosion()),
                Climate.unquantizeCoord(climate.weirdness()));
        if (field.inCore()) {
            return this.windigoBiome;
        }
        if (field.inTransition()) {
            return this.transitionBiome;
        }
        return this.vanillaSource.getNoiseBiome(quartX, quartY, quartZ, sampler);
    }
}
