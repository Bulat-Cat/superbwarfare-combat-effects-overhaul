package dev.sbwfx.client;

import dev.sbwfx.common.FxKind;
import dev.sbwfx.common.FxSettings;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Принимает «частицу-эмиттер», пришедшую с сервера, и раскладывает её в реальные эффекты. */
public final class EmitterDispatcher {
    private EmitterDispatcher() {}

    public static void dispatch(ClientLevel level, int kind, double x, double y, double z,
                                float scale, float nx, float ny, float nz, int stateId) {
        ClientTicker.ensureLevel(level);
        switch (kind) {
            case FxKind.BLOCK_IMPACT -> {
                if (!FxSettings.impactEffects) return;
                BlockPos bp = BlockPos.containing(x - nx * 0.1, y - ny * 0.1, z - nz * 0.1);
                BlockState st = Block.stateById(stateId);
                if (st.isAir()) st = level.getBlockState(bp);
                ImpactFx.blockImpact(level, x, y, z, nx, ny, nz, st, bp, scale);
            }
            case FxKind.VEHICLE_HIT -> {
                if (!FxSettings.vehicleHitEffects) return;
                ImpactFx.vehicleHit(level, x, y, z, nx, ny, nz, scale);
            }
            default -> {
            }
        }
    }
}
