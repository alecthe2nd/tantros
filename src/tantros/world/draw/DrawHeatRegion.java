
package tantros.world.draw;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.blocks.heat.HeatConsumer;
import mindustry.world.blocks.production.HeatCrafter;
import mindustry.world.draw.DrawBlock;

public class DrawHeatRegion extends DrawBlock {
    public Color color = new Color(1.0F, 0.22F, 0.22F, 0.8F);
    public float pulse = 0.3F;
    public float pulseScl = 10.0F;
    public float layer = 31.0F;
    public TextureRegion heat;
    public String suffix = "-glow";

    public DrawHeatRegion(float layer) {
        this.layer = layer;
    }

    public DrawHeatRegion(String suffix) {
        this.suffix = suffix;
    }

    public DrawHeatRegion() {
    }

    public void draw(Building build) {
        Draw.z(31.0F);
        if (build instanceof HeatConsumer hc) {
            float heat = 0;
            for(float side: hc.sideHeat()){
                heat += side;
            }
            if (heat > 0.0F) {
                float z = Draw.z();
                if (this.layer > 0.0F) {
                    Draw.z(this.layer);
                }

                Draw.blend(Blending.additive);
                Draw.color(this.color, Mathf.clamp(heat / hc.heatRequirement()) * this.color.a * (1.0F - this.pulse + Mathf.absin(this.pulseScl, this.pulse)));
                Draw.rect(this.heat, build.x, build.y);
                Draw.blend();
                Draw.color();
                Draw.z(z);
            }
        }

    }

    public void load(Block block) {
        this.heat = Core.atlas.find(block.name + this.suffix);
    }
}
