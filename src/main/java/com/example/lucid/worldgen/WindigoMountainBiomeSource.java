package com.example.lucid.worldgen;

import java.util.Optional;
import java.util.stream.Stream;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;

/** Keeps vanilla Overworld biomes while inserting Lucid climate regions. */
public final class WindigoMountainBiomeSource extends BiomeSource {
    public static final MapCodec<WindigoMountainBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            MultiNoiseBiomeSourceParameterList.CODEC.fieldOf("preset").forGetter(source -> source.preset),
            Biome.CODEC.fieldOf("biome").forGetter(source -> source.windigoBiome),
            Biome.CODEC.fieldOf("transition_biome").forGetter(source -> source.transitionBiome),
            Biome.CODEC.optionalFieldOf("algae_biome").forGetter(source -> source.algaeBiome),
            Biome.CODEC.optionalFieldOf("abble_biome").forGetter(source -> source.abbleBiome),
            Biome.CODEC.optionalFieldOf("rosary_biome").forGetter(source -> source.rosaryBiome))
            .apply(instance, WindigoMountainBiomeSource::new));

    private final Holder<MultiNoiseBiomeSourceParameterList> preset;
    private final Holder<Biome> windigoBiome;
    private final Holder<Biome> transitionBiome;
    private final Optional<Holder<Biome>> algaeBiome;
    private final Optional<Holder<Biome>> abbleBiome;
    private final Optional<Holder<Biome>> rosaryBiome;
    private final MultiNoiseBiomeSource vanillaSource;

    public WindigoMountainBiomeSource(
            Holder<MultiNoiseBiomeSourceParameterList> preset,
            Holder<Biome> windigoBiome,
            Holder<Biome> transitionBiome,
            Optional<Holder<Biome>> algaeBiome,
            Optional<Holder<Biome>> abbleBiome,
            Optional<Holder<Biome>> rosaryBiome) {
        this.preset = preset;
        this.windigoBiome = windigoBiome;
        this.transitionBiome = transitionBiome;
        this.algaeBiome = algaeBiome;
        this.abbleBiome = abbleBiome;
        this.rosaryBiome = rosaryBiome;
        this.vanillaSource = MultiNoiseBiomeSource.createFromPreset(preset);
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        Stream<Holder<Biome>> lucidBiomes = Stream.of(
                Stream.of(this.windigoBiome, this.transitionBiome),
                this.algaeBiome.stream(),
                this.abbleBiome.stream(),
                this.rosaryBiome.stream()).flatMap(stream -> stream);
        return Stream.concat(this.vanillaSource.possibleBiomes().stream(), lucidBiomes);
    }

    @Override
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, Climate.Sampler sampler) {
        Climate.TargetPoint climate = sampler.sample(quartX, quartY, quartZ);
        WindigoMountainField.Sample field = WindigoMountainField.sample(
                Climate.unquantizeCoord(climate.continentalness()),
                Climate.unquantizeCoord(climate.erosion()),
                Climate.unquantizeCoord(climate.weirdness()));
        double temperature = Climate.unquantizeCoord(climate.temperature());
        double humidity = Climate.unquantizeCoord(climate.humidity());
        double continentalness = Climate.unquantizeCoord(climate.continentalness());
        double erosion = Climate.unquantizeCoord(climate.erosion());
        double weirdness = Climate.unquantizeCoord(climate.weirdness());
        if (field.inCore()) {
            if (this.rosaryBiome.isPresent()
                    && temperature > -0.2 && temperature < 0.55
                    && humidity > -0.35 && humidity < 0.4
                    && Math.abs(weirdness) > 0.55) {
                return this.rosaryBiome.orElseThrow();
            }
            if (this.abbleBiome.isPresent() && temperature > 0.2 && humidity < 0.35) {
                return this.abbleBiome.orElseThrow();
            }
            return this.windigoBiome;
        }
        if (field.inTransition()) {
            if (temperature <= 0.2) {
                return this.transitionBiome;
            }
            if (this.abbleBiome.isPresent() && humidity < 0.1) {
                return this.abbleBiome.orElseThrow();
            }
        }
        if (this.algaeBiome.isPresent()
                && temperature > 0.15 && temperature < 0.9
                && humidity > 0.35
                && continentalness > 0.05
                && erosion > -0.5 && erosion < 0.25
                && weirdness > 0.32) {
            return this.algaeBiome.orElseThrow();
        }
        return this.vanillaSource.getNoiseBiome(quartX, quartY, quartZ, sampler);
    }
}
