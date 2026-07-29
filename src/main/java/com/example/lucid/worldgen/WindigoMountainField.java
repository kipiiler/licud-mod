package com.example.lucid.worldgen;

/** Shared climate mask used by both terrain density and biome placement. */
final class WindigoMountainField {
    private static final double TRANSITION_START = 0.48;
    private static final double CORE_START = 0.58;

    private WindigoMountainField() {}

    static Sample sample(double continentalness, double erosion, double weirdness) {
        double inland = smoothstep(0.18, 0.48, continentalness);
        double intactTerrain = 1.0 - smoothstep(-0.72, -0.25, erosion);
        double ridge = peaksAndValleys(weirdness);

        // Continentalness and erosion select a broad, irregular mountain country.
        // Weirdness then cuts separate mountains and ridgelines through that country.
        double rangeSignal = inland * 0.56 + intactTerrain * 0.44;
        double range = smoothstep(0.36, 0.78, rangeSignal);
        double mountain = smoothstep(0.22, 0.82, ridge);
        double crest = Math.pow(ridge, 4.0);

        // Low foothills keep the range blended into vanilla terrain. Mountains rise
        // above those foothills, while narrow crests provide visible ridges and peaks.
        double foothills = range * 0.34;
        double mountainMass = range * mountain * 1.02;
        double ridgeRelief = range * crest * 0.64;
        double heightDensity = foothills + mountainMass + ridgeRelief;

        // Biomes follow the broad range, not individual ridges. This keeps the snowy
        // transition continuous while terrain noise creates many peaks inside it.
        return new Sample(rangeSignal, heightDensity, range);
    }

    private static double peaksAndValleys(double weirdness) {
        double value = -3.0 * (Math.abs(Math.abs(weirdness) - 2.0 / 3.0) - 1.0 / 3.0);
        return clamp(value);
    }

    private static double smoothstep(double edge0, double edge1, double value) {
        double t = clamp((value - edge0) / (edge1 - edge0));
        return t * t * (3.0 - 2.0 * t);
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    record Sample(double signal, double heightDensity, double range) {
        boolean inCore() {
            return this.signal >= CORE_START;
        }

        boolean inTransition() {
            return this.signal >= TRANSITION_START;
        }

        boolean affectsTerrain() {
            return this.range > 0.01;
        }
    }
}
