package tantros.world.draw;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.util.Eachable;
import mindustry.Vars;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;
import tantros.graphics.DrawPsuedoParrallax;

import static mindustry.Vars.player;

public class DrawPress extends DrawBlock {

    public TextureRegion pressRegion;

    public float delay = 0.3f;

    public float initialScale = 1.1f;

    public float finalScale = 1f;

    public boolean parallax = true;

    @Override
    public void draw(Building build) {
        float progress = build.progress();
        float delayed = (progress - delay) / (1f - delay);
        float scaled = delayed * finalScale;
        float fin = initialScale + (delayed * (finalScale - initialScale));
        float z = Draw.z();
        Draw.z(Layer.block);
        float px = build.x;
        float py = build.y;
        if(parallax) {
            px = DrawPsuedoParrallax.xHeight(build.x, 0.9f * scaled);
            py = DrawPsuedoParrallax.yHeight(build.y, 0.9f * scaled);
        }
        Draw.rect(pressRegion, px, py, build.block.size * Vars.tilesize * fin, build.block.size * Vars.tilesize * fin);
        Draw.z(z);
    }

    @Override
    public void drawPlan(Block block, BuildPlan plan, Eachable<BuildPlan> list) {
        Draw.rect(pressRegion, plan.drawx(), plan.drawy());
    }

    @Override
    public TextureRegion[] icons(Block block) {
        return new TextureRegion[]{pressRegion};
    }

    @Override
    public void load(Block block) {
        pressRegion = Core.atlas.find(block.name + "-press");
    }
}
