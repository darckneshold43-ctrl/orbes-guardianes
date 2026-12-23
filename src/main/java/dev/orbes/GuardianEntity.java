package dev.orbes;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class GuardianEntity extends TamableAnimal {
    private static final int LIFETIME_TICKS = 20 * 90; // 90 segundos
    private static final EntityDataAccessor<Integer> ELEMENT =
            SynchedEntityData.defineId(GuardianEntity.class, EntityDataSerializers.INT);

    private int ticksLeft = LIFETIME_TICKS;
    private boolean returnsOrb = true;

    public GuardianEntity(EntityType<? extends GuardianEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    public static boolean hasActive(ServerLevel level, UUID owner) {
        return !level.getEntities(OrbesMod.GUARDIAN,
                g -> g.isAlive() && owner.equals(g.getOwnerUUID())).isEmpty();
    }

    public void summon(Player owner, Element element, boolean returnsOrb) {
        this.returnsOrb = returnsOrb;
        setTame(true, false);
        setOwnerUUID(owner.getUUID());
        entityData.set(ELEMENT, element.ordinal());
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(element.health);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(element.damage);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(element.speed);
        setHealth(getMaxHealth());
        setCustomName(Component.translatable("guardian.orbesguardianes." + element.id));
        setCustomNameVisible(true);
    }

    public Element element() {
        return Element.values()[entityData.get(ELEMENT)];
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ELEMENT, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.1, 8.0f, 3.0f));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0f));

        // Primero los guardianes rivales, luego defender al dueno, luego monstruos
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, GuardianEntity.class, 10, true, false,
                other -> other instanceof GuardianEntity g && g.getOwnerUUID() != null
                        && !g.getOwnerUUID().equals(getOwnerUUID())));
        targetSelector.addGoal(2, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(3, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(4, new HurtByTargetGoal(this));
        targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                m -> !(m instanceof Creeper)));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level() instanceof ServerLevel server && isAlive()) {
            if (tickCount % 5 == 0) {
                var particle = switch (element()) {
                    case FUEGO -> ParticleTypes.FLAME;
                    case AGUA -> ParticleTypes.SPLASH;
                    case TIERRA -> ParticleTypes.HAPPY_VILLAGER;
                    case VIENTO -> ParticleTypes.CLOUD;
                };
                server.sendParticles(particle, getX(), getY() + 1.0, getZ(), 2, 0.4, 0.5, 0.4, 0.01);
            }
            if (--ticksLeft <= 0) recall();
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            switch (element()) {
                case FUEGO -> living.igniteForSeconds(4);
                case AGUA -> living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
                case TIERRA -> living.knockback(1.0, getX() - living.getX(), getZ() - living.getZ());
                case VIENTO -> living.push(0.0, 0.45, 0.0);
            }
        }
        return hit;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof GuardianEntity rival && rival.element().beats(element())) {
            amount *= 1.5f;
        }
        return super.hurt(source, amount);
    }

    /** Clic derecho del dueno: el guardian vuelve a su orbe. */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && isOwnedBy(player)) {
            if (!level().isClientSide) recall();
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    private void recall() {
        giveBackOrb();
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.POOF, getX(), getY() + 1.0, getZ(), 20, 0.4, 0.6, 0.4, 0.02);
        }
        discard();
    }

    private void giveBackOrb() {
        if (!returnsOrb || level().isClientSide) return;
        returnsOrb = false; // evita duplicados
        ItemStack orb = new ItemStack(OrbesMod.ORBS.get(element()));
        if (getOwner() instanceof ServerPlayer player && player.isAlive()) {
            player.getInventory().placeItemBackInInventory(orb);
        } else {
            spawnAtLocation(orb);
        }
    }

    @Override
    public void die(DamageSource source) {
        giveBackOrb();
        super.die(source);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Element", entityData.get(ELEMENT));
        tag.putInt("TicksLeft", ticksLeft);
        tag.putBoolean("ReturnsOrb", returnsOrb);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ELEMENT, tag.getInt("Element"));
        ticksLeft = tag.getInt("TicksLeft");
        returnsOrb = tag.getBoolean("ReturnsOrb");
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }
}
