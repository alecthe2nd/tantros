package tantros.world.draw.recipe;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Eachable;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.blocks.heat.HeatBlock;
import mindustry.world.draw.DrawBlock;
import tantros.type.Recipe;

public class DrawRecipeHeatOutput extends DrawBlock {

    public Recipe recipe;

    public TextureRegion heat;
    public TextureRegion glow;
    public TextureRegion top1;
    public TextureRegion top2;
    public Color heatColor = new Color(1.0F, 0.22F, 0.22F, 0.8F);
    public float heatPulse = 0.3F;
    public float heatPulseScl = 10.0F;
    public float glowMult = 1.2F;
    public int rotOffset = 0;
    public boolean drawGlow = true;

    public DrawRecipeHeatOutput(Recipe recipe) {
        this.recipe = recipe;
    }

    public DrawRecipeHeatOutput(Recipe recipe, int rotOffset, boolean drawGlow) {
        this(recipe);
        this.rotOffset = rotOffset;
        this.drawGlow = drawGlow;
    }

    public void draw(Building build) {
        float rotdeg = (float)((build.rotation + this.rotOffset) * 90);
        Draw.rect(Mathf.mod(build.rotation + this.rotOffset, 4) > 1 ? this.top2 : this.top1, build.x, build.y, rotdeg);
        if (build instanceof HeatBlock heater) {
            if (heater.heat() > 0.0F) {
                Draw.z(31.0F);
                Draw.blend(Blending.additive);
                Draw.color(this.heatColor, heater.heatFrac() * this.heatColor.a * (1.0F - this.heatPulse + Mathf.absin(this.heatPulseScl, this.heatPulse)));
                if (this.heat.found()) {
                    Draw.rect(this.heat, build.x, build.y, rotdeg);
                }

                Draw.color(Draw.getColor().mul(this.glowMult));
                if (this.drawGlow && this.glow.found()) {
                    Draw.rect(this.glow, build.x, build.y);
                }

                Draw.blend();
                Draw.color();
            }
        }

    }

    public void drawPlan(Block block, BuildPlan plan, Eachable<BuildPlan> list) {
        Draw.rect(Mathf.mod(plan.rotation + this.rotOffset, 4) > 1 ? this.top2 : this.top1, plan.drawx(), plan.drawy(), (float)((plan.rotation + this.rotOffset) * 90));
    }

    public void load(Block block) {
        this.heat = Core.atlas.find(block.name + "-" + recipe.name + "-heat");
        this.glow = Core.atlas.find(block.name + "-" + recipe.name + "-glow");
        this.top1 = Core.atlas.find(block.name + "-" + recipe.name + "-top1");
        this.top2 = Core.atlas.find(block.name + "-" + recipe.name + "-top2");
    }
}
