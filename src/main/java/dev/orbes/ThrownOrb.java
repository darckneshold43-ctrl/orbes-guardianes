package dev.orbes;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownOrb extends ThrowableItemProjectile {
    public ThrownOrb(EntityType<? extends ThrownOrb> type, Level level) {
        super(type, level);
    }

    public ThrownOrb(Level level, Player player) {
        super(OrbesMod.THROWN_ORB, player, level);
    }

    @Override
    protected Item getDefaultItem() {
        return OrbesMod.ORBS.get(Element.FUEGO);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel server)) return;

        if (getOwner() instanceof Player player && getItem().getItem() instanceof OrbItem orbItem) {
            boolean returnsOrb = !player.getAbilities().instabuild;
            GuardianEntity guardian = OrbesMod.GUARDIAN.create(server);
            if (guardian != null && !GuardianEntity.hasActive(server, player.getUUID())) {
                Vec3 pos = result.getLocation();
                guardian.moveTo(pos.x, pos.y + 0.2, pos.z, player.getYRot() + 180.0f, 0.0f);
                guardian.summon(player, orbItem.element, returnsOrb);
                server.addFreshEntity(guardian);
                server.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y + 1, pos.z, 3, 0.3, 0.3, 0.3, 0);
                server.playSound(null, pos.x, pos.y, pos.z,
                        SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 1.4f);
            } else if (returnsOrb) {
                player.getInventory().placeItemBackInInventory(new ItemStack(orbItem));
            }
        }
        discard();
    }
}
