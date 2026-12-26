package com.example.matchlock_mod.entity;

import com.example.matchlock_mod.MatchlockMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

public class LeadBallEntity extends ThrownEntity {
    private static final float BASE_DAMAGE = 8.0f;
    private int lifeTicks = 0;

    public LeadBallEntity(EntityType<? extends LeadBallEntity> entityType, World world) {
        super(entityType, world);
    }

    public LeadBallEntity(World world, LivingEntity owner) {
        super(MatchlockMod.LEAD_BALL, owner, world);
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected float getGravity() {
        return 0.015f;
    }

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;
        if (this.getWorld().isClient) {
            this.getWorld().addParticle(
                ParticleTypes.SMOKE,
                this.getX(), this.getY(), this.getZ(),
                0.0, 0.0, 0.0
            );
        }
        if (lifeTicks > 80) {
            this.discard();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);
        Entity target = entityHitResult.getEntity();
        Entity owner = this.getOwner();
        if (!this.getWorld().isClient) {
            target.timeUntilRegen = 0; // Cho phép bắn liên thanh 0.3s / 0.4s không bị chặn bởi i-frame
            target.damage(this.getDamageSources().thrown(this, owner), BASE_DAMAGE);
            this.discard();
        }
    }

    @Override
    protected void onBlockHit(BlockHitResult blockHitResult) {
        super.onBlockHit(blockHitResult);
        if (!this.getWorld().isClient) {
            this.discard();
        }
    }
}
