package dev.sbwfx.common;

/** Типы эффектов, которые сервер просит воспроизвести на клиентах (один маленький пакет). */
public final class FxKind {
    private FxKind() {}

    /** Попадание снаряда в блок: пыль + осыпание материала наружу и внутрь. */
    public static final int BLOCK_IMPACT = 0;
    /** Попадание снаряда в технику (танк — полный эффект, БТР/БМП — уменьшенный). */
    public static final int VEHICLE_HIT = 1;
}
