package dev.orbes;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class GuardianModel extends HierarchicalModel<GuardianEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OrbesMod.id("guardian"), "main");

    private final ModelPart root, head, rightArm, leftArm, rightLeg, leftLeg;

    public GuardianModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        rightArm = root.getChild("right_arm");
        leftArm = root.getChild("left_arm");
        rightLeg = root.getChild("right_leg");
        leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.offset(0, 6, 0));
        head.addOrReplaceChild("horns",
                CubeListBuilder.create().texOffs(32, 0).addBox(-4, -11, -1, 2, 3, 2)
                        .texOffs(32, 0).addBox(2, -11, -1, 2, 3, 2), PartPose.ZERO);
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 16).addBox(-5, 0, -3, 10, 10, 6), PartPose.offset(0, 6, 0));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(32, 16).addBox(-3, -1, -2, 3, 11, 4), PartPose.offset(-5, 7, 0));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(32, 16).mirror().addBox(0, -1, -2, 3, 11, 4), PartPose.offset(5, 7, 0));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(46, 16).addBox(-2, 0, -2, 4, 8, 4), PartPose.offset(-2.5f, 16, 0));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(46, 16).mirror().addBox(-2, 0, -2, 4, 8, 4), PartPose.offset(2.5f, 16, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(GuardianEntity entity, float swing, float amount, float age, float yaw, float pitch) {
        head.yRot = yaw * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD;
        rightLeg.xRot = Mth.cos(swing * 0.66f) * 1.2f * amount;
        leftLeg.xRot = -rightLeg.xRot;
        float punch = Mth.sin(attackTime * Mth.PI) * 1.8f;
        rightArm.xRot = -rightLeg.xRot - punch;
        leftArm.xRot = rightLeg.xRot - punch;
    }
}
