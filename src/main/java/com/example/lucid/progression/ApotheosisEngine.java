package com.example.lucid.progression;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.example.lucid.LucidMod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Attribute-based synthesis used when no canonical wiki recipe matches exactly. */
public final class ApotheosisEngine {
    private ApotheosisEngine() {
    }

    public static Result synthesize(Container inputs) {
        List<WeightedProfile> sources = new ArrayList<>();
        double totalWeight = 0.0;
        double totalEnergy = 0.0;
        for (int slot = 0; slot < inputs.getContainerSize(); slot++) {
            ItemStack stack = inputs.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            Profile profile = profile(stack.getItem());
            double weight = stack.getCount();
            sources.add(new WeightedProfile(profile, weight));
            totalWeight += weight;
            totalEnergy += profile.energy * weight;
        }
        if (sources.isEmpty()) {
            return null;
        }
        Profile average = average(sources, totalWeight, totalEnergy);
        Item best = null;
        Profile bestProfile = null;
        double bestDistance = Double.MAX_VALUE;
        for (Item candidate : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(candidate);
            if (!LucidMod.MODID.equals(id.getNamespace()) || excluded(id.getPath())) {
                continue;
            }
            Profile profile = profile(candidate);
            double distance = distance(average, profile);
            if (distance < bestDistance) {
                best = candidate;
                bestProfile = profile;
                bestDistance = distance;
            }
        }
        if (best == null || bestProfile == null) {
            return null;
        }
        int count = Math.max(1, Math.min(best.getDefaultMaxStackSize(),
                (int)Math.round(totalEnergy / Math.max(0.15, bestProfile.energy))));
        int rarity = bestProfile.essences[Essence.RANK.ordinal()] >= 0.7 ? 3
                : bestProfile.essences[Essence.RANK.ordinal()] >= 0.35 ? 2 : 1;
        return new Result(best, count, rarity, BuiltInRegistries.ITEM.getKey(best).toString());
    }

    private static Profile average(List<WeightedProfile> sources, double totalWeight, double totalEnergy) {
        double[] essences = new double[Essence.values().length];
        double red = 0.0;
        double green = 0.0;
        double blue = 0.0;
        EnumSet<Trait> suggestedTags = EnumSet.noneOf(Trait.class);
        for (WeightedProfile source : sources) {
            for (int index = 0; index < essences.length; index++) {
                essences[index] += source.profile.essences[index] * source.weight / totalWeight;
            }
            red += ((source.profile.color >> 16) & 0xFF) * source.weight / totalWeight;
            green += ((source.profile.color >> 8) & 0xFF) * source.weight / totalWeight;
            blue += (source.profile.color & 0xFF) * source.weight / totalWeight;
            suggestedTags.addAll(source.profile.outputTags);
        }
        Set<Trait> tags = EnumSet.noneOf(Trait.class);
        for (Trait trait : Trait.values()) {
            double presence = 0.0;
            for (WeightedProfile source : sources) {
                if (source.profile.tags.contains(trait)) {
                    presence += source.weight / totalWeight;
                }
            }
            if (presence >= 0.34) {
                tags.add(trait);
            }
        }
        tags.addAll(suggestedTags);
        int color = ((int)red << 16) | ((int)green << 8) | (int)blue;
        return new Profile(essences, tags, suggestedTags, color, totalEnergy);
    }

    private static double distance(Profile expected, Profile candidate) {
        double essence = 0.0;
        for (int index = 0; index < expected.essences.length; index++) {
            double delta = expected.essences[index] - candidate.essences[index];
            essence += delta * delta * (index < 5 ? 1.4 : 1.0);
        }
        EnumSet<Trait> union = EnumSet.noneOf(Trait.class);
        union.addAll(expected.tags);
        union.addAll(candidate.tags);
        EnumSet<Trait> intersection = EnumSet.noneOf(Trait.class);
        intersection.addAll(expected.tags);
        intersection.retainAll(candidate.tags);
        double tagDistance = union.isEmpty() ? 0.0 : 1.0 - (double)intersection.size() / union.size();
        int er = (expected.color >> 16) & 0xFF;
        int eg = (expected.color >> 8) & 0xFF;
        int eb = expected.color & 0xFF;
        int cr = (candidate.color >> 16) & 0xFF;
        int cg = (candidate.color >> 8) & 0xFF;
        int cb = candidate.color & 0xFF;
        double colorDistance = (square(er - cr) + square(eg - cg) + square(eb - cb)) / (255.0 * 255.0 * 3.0);
        double outputTagPenalty = 0.0;
        for (Trait required : expected.outputTags) {
            if (!candidate.tags.contains(required)) {
                outputTagPenalty += 2.5;
            }
        }
        return essence * 4.0 + tagDistance * 2.0 + colorDistance + outputTagPenalty;
    }

    private static double square(double value) {
        return value * value;
    }

    private static Profile profile(Item item) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        String name = id.getPath().toLowerCase(Locale.ROOT);
        EnumSet<Trait> tags = EnumSet.noneOf(Trait.class);
        if (item instanceof BlockItem) tags.add(Trait.BLOCK);
        addIf(tags, Trait.PLANT, name, "plant", "seed", "fruit", "nut", "moss", "grass", "leaf", "flower", "berry", "pulp");
        addIf(tags, Trait.WATER, name, "water", "bubble", "snorkel", "flipper", "sponge", "algae");
        addIf(tags, Trait.STONE, name, "stone", "limestone", "tile", "amethyst", "agate", "clay");
        addIf(tags, Trait.METAL, name, "metal", "iron", "gear", "magnet", "armor", "choker");
        addIf(tags, Trait.MAGIC, name, "qualia", "blessing", "revelation", "style", "mystery", "rosary", "divine", "anchor");
        addIf(tags, Trait.MEAT, name, "flesh", "meat", "cyst");
        addIf(tags, Trait.PLASTIC, name, "plastic", "balloon", "ball_wand");
        addIf(tags, Trait.TOOL, name, "pick", "knife", "wand", "gun", "hook", "pouch");
        addIf(tags, Trait.WEARABLE, name, "hat", "ring", "bracelet", "earring", "boots", "shoes", "necklace", "talisman", "ribbon", "clip", "garb", "armor", "choker", "torus", "snorkel", "flipper");
        addIf(tags, Trait.FOOD, name, "flesh", "nut", "popsicle", "dough", "fruit");
        addIf(tags, Trait.WEAPON, name, "knife", "wand", "gun", "windigo", "thorn");
        addIf(tags, Trait.STRING, name, "string", "ribbon", "bracelet", "vocal");
        addIf(tags, Trait.WOOD, name, "wood", "log", "stick", "pick");
        addIf(tags, Trait.GEM, name, "amethyst", "agate", "magnetite");

        double[] essence = new double[Essence.values().length];
        essence[Essence.CLAY.ordinal()] = score(tags, Trait.STONE, Trait.BLOCK);
        essence[Essence.PHLEGM.ordinal()] = score(tags, Trait.WATER, Trait.MEAT);
        essence[Essence.SULFUR.ordinal()] = score(tags, Trait.WEAPON, Trait.METAL);
        essence[Essence.MERCURY.ordinal()] = score(tags, Trait.METAL, Trait.MAGIC);
        essence[Essence.AQUA.ordinal()] = score(tags, Trait.WATER, Trait.PLANT);
        essence[Essence.UTILITY.ordinal()] = score(tags, Trait.TOOL, Trait.WEARABLE);
        essence[Essence.EDIBILITY.ordinal()] = tags.contains(Trait.FOOD) ? 1.0 : 0.0;
        essence[Essence.DANGER.ordinal()] = score(tags, Trait.WEAPON, Trait.MAGIC);
        essence[Essence.WEARABILITY.ordinal()] = tags.contains(Trait.WEARABLE) ? 1.0 : 0.0;
        essence[Essence.BLOCKINESS.ordinal()] = tags.contains(Trait.BLOCK) ? 1.0 : 0.0;
        essence[Essence.RANK.ordinal()] = tags.contains(Trait.MAGIC) ? 0.75 : tags.contains(Trait.GEM) ? 0.5 : 0.15;
        essence[Essence.BIAS.ordinal()] = tags.contains(Trait.MAGIC) ? 0.15 : 0.0;
        essence[Essence.HATE.ordinal()] = tags.contains(Trait.WEAPON) ? 0.65 : 0.0;
        essence[Essence.LUST.ordinal()] = score(tags, Trait.WEARABLE, Trait.FOOD);
        essence[Essence.FAITH.ordinal()] = tags.contains(Trait.MAGIC) ? 0.8 : 0.05;

        EnumSet<Trait> outputTags = EnumSet.noneOf(Trait.class);
        if (name.contains("style_seed")) outputTags.add(Trait.WEARABLE);
        if (name.contains("gear")) outputTags.add(Trait.METAL);
        int color = palette(tags, id.getPath().hashCode());
        double energy = item instanceof BlockItem ? 0.45 : tags.contains(Trait.MAGIC) ? 0.8 : 0.3;
        return new Profile(essence, tags, outputTags, color, energy);
    }

    private static void addIf(EnumSet<Trait> tags, Trait tag, String name, String... fragments) {
        for (String fragment : fragments) {
            if (name.contains(fragment)) {
                tags.add(tag);
                return;
            }
        }
    }

    private static double score(Set<Trait> tags, Trait first, Trait second) {
        return (tags.contains(first) ? 0.6 : 0.0) + (tags.contains(second) ? 0.4 : 0.0);
    }

    private static int palette(Set<Trait> tags, int fallback) {
        if (tags.contains(Trait.WATER)) return 0x58AFC0;
        if (tags.contains(Trait.PLANT)) return 0x76905A;
        if (tags.contains(Trait.MEAT)) return 0xC9788D;
        if (tags.contains(Trait.MAGIC)) return 0xA27AC2;
        if (tags.contains(Trait.METAL)) return 0x858B98;
        if (tags.contains(Trait.STONE)) return 0x99968B;
        return fallback & 0xFFFFFF;
    }

    private static boolean excluded(String name) {
        return name.contains("spawn_egg") || name.equals("example_item") || name.equals("ball_projectile")
                || name.equals("mystery_synthesis") || name.equals("rosary")
                || name.equals("revelation_block") || name.equals("lavender_block")
                || name.equals("divine_ground") || name.equals("janqualia_block");
    }

    public record Result(Item item, int count, int rarityLights, String discoveryKey) {
    }

    private record Profile(double[] essences, Set<Trait> tags, Set<Trait> outputTags, int color, double energy) {
    }

    private record WeightedProfile(Profile profile, double weight) {
    }

    private enum Essence {
        CLAY, PHLEGM, SULFUR, MERCURY, AQUA, UTILITY, EDIBILITY, DANGER,
        WEARABILITY, BLOCKINESS, RANK, BIAS, HATE, LUST, FAITH
    }

    private enum Trait {
        BLOCK, PLANT, WATER, STONE, METAL, MAGIC, MEAT, PLASTIC,
        TOOL, WEARABLE, FOOD, WEAPON, STRING, WOOD, GEM
    }
}
