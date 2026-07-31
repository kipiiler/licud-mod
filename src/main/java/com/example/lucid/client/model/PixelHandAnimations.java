package com.example.lucid.client.model;

// Generated from assets/lucid/models/entity/pixel_hand_ily.bbmodel.
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class PixelHandAnimations {
    private PixelHandAnimations() {}

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(2F).looping()
            .addAnimation("hand_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, -2F, -1F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 2F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2F, KeyframeAnimations.degreeVec(0F, -2F, -1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("hand_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1F, KeyframeAnimations.posVec(0F, 0.18F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(-1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1F, KeyframeAnimations.degreeVec(1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2F, KeyframeAnimations.degreeVec(-1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition IDLE_TO_PUNCH = AnimationDefinition.Builder.withLength(0.29167F)
            .addAnimation("hand_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(45F, 177.5F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("hand_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("index_proximal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.16667F, KeyframeAnimations.degreeVec(32.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(68.47F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("index_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(72.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("index_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(47.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("little_proximal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.16667F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(65.56F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("little_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(65F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("little_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(32.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("thumb_proximal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.16667F, KeyframeAnimations.degreeVec(3.4397F, -40.137F, -13.0777F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(49.6881F, -79.2745F, -68.4536F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("thumb_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(92.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("thumb_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(0F, 0F, 47.5F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("middle_knuckle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.16667F, KeyframeAnimations.degreeVec(25F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(75.56F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("middle_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(82.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("middle_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(50F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ring_knuckle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.16667F, KeyframeAnimations.degreeVec(27.5F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(89.86F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ring_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(61.2965F, -14.365F, -29.47F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ring_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.29167F, KeyframeAnimations.degreeVec(72.5F, 2.3842F, -0.7522F), AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition PUNCH_TO_IDLE = AnimationDefinition.Builder.withLength(0.25F)
            .addAnimation("hand_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(45F, 177.5F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("hand_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, -7F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.04167F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("index_proximal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(59.3043F, 8.833F, 9.4077F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("index_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(54.6299F, -3.1964F, 12.1166F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("index_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(60.5343F, 12.5965F, 16.0118F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("little_proximal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(62.72F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("little_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(52.376F, -4.6717F, 9.9759F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("little_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(35.7151F, -1.6174F, -7.7029F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("thumb_proximal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(34.9644F, -65.8791F, -7.6103F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("thumb_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(71.8771F, -2.5194F, 49.2162F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("thumb_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 47.5F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("middle_knuckle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(58.7362F, 6.2582F, 5.0836F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("middle_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(58.0812F, -3.7565F, -9.3435F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("middle_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(58.9954F, 7.5511F, 7.2393F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ring_knuckle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(58.9472F, 4.5644F, -2.8279F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ring_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(58.3054F, -6.8639F, -13.3698F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ring_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0F, KeyframeAnimations.degreeVec(67.8321F, 3.1331F, 11.7684F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.20833F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition PUNCH = AnimationDefinition.Builder.withLength(0.41667F)
            .addAnimation("hand_root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(45F, 177.5F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("hand_root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, -7F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.08333F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.16667F, KeyframeAnimations.posVec(0F, 0F, -7F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.25F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.33333F, KeyframeAnimations.posVec(0F, 0F, -7F), AnimationChannel.Interpolations.LINEAR),
                    new Keyframe(0.41667F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("index_proximal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(59.3043F, 8.833F, 9.4077F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("index_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(54.6299F, -3.1964F, 12.1166F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("index_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(60.5343F, 12.5965F, 16.0118F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("little_proximal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(62.72F, 0F, 0F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("little_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(52.376F, -4.6717F, 9.9759F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("little_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(35.7151F, -1.6174F, -7.7029F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("thumb_proximal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(34.9644F, -65.8791F, -7.6103F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("thumb_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(71.8771F, -2.5194F, 49.2162F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("thumb_tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(0F, 0F, 47.5F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("middle_knuckle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(58.7362F, 6.2582F, 5.0836F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("middle_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(58.0812F, -3.7565F, -9.3435F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("middle_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(58.9954F, 7.5511F, 7.2393F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ring_knuckle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(58.9472F, 4.5644F, -2.8279F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ring_middle", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(58.3054F, -6.8639F, -13.3698F), AnimationChannel.Interpolations.LINEAR)))
            .addAnimation("ring_distal", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.375F, KeyframeAnimations.degreeVec(67.8321F, 3.1331F, 11.7684F), AnimationChannel.Interpolations.LINEAR)))
            .build();
}
