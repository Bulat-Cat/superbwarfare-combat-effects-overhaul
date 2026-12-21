package dev.sbwfx.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

/**
 * Клуб пыли/дыма.
 *
 * Текстура монотонная (белая, меняется только альфа) — цвет задаётся тонировкой,
 * поэтому наслоение частиц не даёт тёмных полос (п.8).
 * Начальный импульс (взрыв) быстро гасится, а скорость плавно подтягивается к
 * скорости ветра — облако не стоит на месте и не уходит столбом вверх (п.6).
 * Подъёмная сила затухает кубически; частица живёт сотни тиков и плавно тает.
 * Без коллизий ({@code hasPhysics=false}) — частица дёшево обновляется.
 *
 * Рендер: {@link FxRenderTypes#SMOKE_NO_DEPTH_WRITE} — полупрозрачная отрисовка
 * с depthMask(false). Частицы не пишут глубину и не вырезают друг друга своими
 * прозрачными краями, но по-прежнему скрываются за блоками мира.
 */
public class DustParticle extends TextureSheetParticle {
    /** Заполняется провайдером при загрузке ресурсов. */
    public static SpriteSet sprites;

    private final float halfSize;
    private final float growth;
    private final float maxAlpha;
    private final float buoyancy;
    private final float windFactor;
    private final float spin;
    private boolean counted = true;

    public DustParticle(ClientLevel level, double x, double y, double z,
                        double vx, double vy, double vz,
                        float size, int rgb, float alpha, int life,
                        float growth, float buoyancy, float windFactor) {
        super(level, x, y, z);
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.hasPhysics = false;
        this.gravity = 0f;
        this.friction = 1f;
        this.lifetime = life;
        this.rCol = ((rgb >> 16) & 255) / 255f;
        this.gCol = ((rgb >> 8) & 255) / 255f;
        this.bCol = (rgb & 255) / 255f;
        this.alpha = 0f;
        this.maxAlpha = alpha;
        this.halfSize = size * 0.5f;
        this.quadSize = this.halfSize;
        this.growth = growth;
        this.buoyancy = buoyancy;
        this.windFactor = windFactor;
        this.roll = this.oRoll = this.random.nextFloat() * 6.2831855f;
        this.spin = (this.random.nextFloat() - 0.5f) * 0.012f;
        if (sprites != null) this.pickSprite(sprites);
        FxBudget.active++;
        this.counted = true;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.oRoll = this.roll;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        float t = (float) this.age / (float) this.lifetime;

        // горизонталь: гасим импульс и подтягиваем к ветру (связь усиливается со временем)
        double k = Math.min(0.5, this.windFactor * (0.035 + 0.06 * t));
        double wx = FxWind.x(this.x, this.z);
        double wz = FxWind.z(this.x, this.z);
        this.xd *= 0.975;
        this.zd *= 0.975;
        this.xd += (wx - this.xd) * k;
        this.zd += (wz - this.zd) * k;

        // вертикаль: подъём быстро затухает, к концу жизни — медленное оседание
        float lift = (1f - t);
        this.yd += this.buoyancy * lift * lift * lift;
        this.yd *= 0.93;
        this.yd -= 0.0004 * t;

        this.move(this.xd, this.yd, this.zd);
        this.roll += this.spin;

        float fadeIn = Math.min(1f, this.age / 7f);
        float fadeOut = t > 0.5f ? 1f - (t - 0.5f) / 0.5f : 1f;
        this.alpha = this.maxAlpha * fadeIn * fadeOut * (0.4f + 0.6f * fadeOut);
    }

    @Override
    public float getQuadSize(float partialTicks) {
        float t = Math.min(1f, (this.age + partialTicks) / (float) this.lifetime);
        float ease = 1f - (1f - t) * (1f - t);
        return this.halfSize * (1f + this.growth * ease);
    }

    @Override
    public void remove() {
        if (this.counted) {
            this.counted = false;
            if (FxBudget.active > 0) FxBudget.active--;
        }
        super.remove();
    }

    @Override
    public ParticleRenderType getRenderType() {
        // было: ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT (пишет глубину -> щели между клубами)
        return FxRenderTypes.SMOKE_NO_DEPTH_WRITE;
    }
}
