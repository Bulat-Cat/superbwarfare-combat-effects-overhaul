package dev.sbwfx.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Дешёвый поиск поверхности под точкой (сканирование столбца без raycast). */
public final class Ground {
    public final boolean found;
    public final double y;
    public final BlockPos pos;
    public final BlockState state;
    public final boolean water;

    private static final Ground NONE = new Ground(false, 0, BlockPos.ZERO, Blocks.AIR.defaultBlockState(), false);

    private Ground(boolean found, double y, BlockPos pos, BlockState state, boolean water) {
        this.found = found;
        this.y = y;
        this.pos = pos;
        this.state = state;
        this.water = water;
    }

    public static Ground find(Level level, double x, double y, double z, int maxDown) {
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        int bx = Mth.floor(x), bz = Mth.floor(z), by = Mth.floor(y);
        for (int i = 0; i <= maxDown; i++) {
            mp.set(bx, by - i, bz);
            if (!level.hasChunkAt(mp)) return NONE;
            BlockState s = level.getBlockState(mp);
            if (!s.getFluidState().isEmpty()) {
                return new Ground(true, mp.getY() + 0.9, mp.immutable(), s, true);
            }
            VoxelShape shape = s.getCollisionShape(level, mp);
            if (!shape.isEmpty()) {
                return new Ground(true, mp.getY() + shape.max(Direction.Axis.Y), mp.immutable(), s, false);
            }
        }
        return NONE;
    }
}
