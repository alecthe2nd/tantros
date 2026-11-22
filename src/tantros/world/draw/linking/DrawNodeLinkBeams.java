package tantros.world.draw.linking;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.util.Tmp;
import mindustry.core.Renderer;
import mindustry.game.Team;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.world.Block;
import mindustry.world.blocks.power.PowerNode;
import tantros.type.blockConfig.StateNameHolder;
import tantros.type.blockConfig.logic.BeamLinkConfig;
import tantros.type.buildingState.logic.signalling.BeamLinkState;
import tantros.type.buildingState.logic.signalling.NodeLinkState;
import tantros.world.blocks.BlockExtended;
import tantros.world.draw.extended.DrawBlockExtended;

import static mindustry.Vars.tilesize;

public class DrawNodeLinkBeams extends DrawBlockExtended {

    public Color laserColor1 = Color.white;
    public Color laserColor2 = Color.valueOf("ffd9c2");
    public float pulseScl = 7, pulseMag = 0.05f;
    public float laserWidth = 0.4f;

    public boolean useLod = true;

    public StateNameHolder<NodeLinkState> nodeNameHolder;

    TextureRegion laser, laserEnd;

    public DrawNodeLinkBeams(StateNameHolder<NodeLinkState> nodeNameHolder){
        this.nodeNameHolder = nodeNameHolder;
    }

    @Override
    public void load(Block block) {
        laser = Core.atlas.find(block.name + "-beam", "tantros-default-beam");
        laserEnd = Core.atlas.find(block.name + "-beam-end", "tantros-default-beam-end");
    }

    @Override
    public void draw(BlockExtended.BuildExtended build) {

        NodeLinkState nodeState = nodeNameHolder.getState(build);
        if (nodeState == null) return;

        if(Mathf.zero(Renderer.laserOpacity) || build.team == Team.derelict) return;

        Draw.z(Layer.power);

        Draw.color(laserColor1, laserColor2, Mathf.absin(3f, 0.1f));
        Draw.alpha(Renderer.laserOpacity);
        float w = laserWidth + Mathf.absin(pulseScl, pulseMag);

        nodeState.forEachLink(
            (other, dir) -> {

                if(!nodeState.validLink(build, other)) return;

                //if(link.block instanceof PowerNode && link.id >= id) return;

                drawLaser(build.x, build.y, other.x, other.y, build.block.size, other.block.size);
            },
            build
        );

    }

    public void drawLaser(float x1, float y1, float x2, float y2, int size1, int size2){
        drawLaser(x1, y1, x2, y2, size1, size2, true);
    }

    public void drawLaser(float x1, float y1, float x2, float y2, int size1, int size2, boolean light){
        float angle1 = Angles.angle(x1, y1, x2, y2),
                vx = Mathf.cosDeg(angle1), vy = Mathf.sinDeg(angle1),
                len1 = size1 * tilesize / 2f - 1.5f, len2 = size2 * tilesize / 2f - 1.5f;

        Drawf.laser(laser, laserEnd, laserEnd, x1 + vx*len1, y1 + vy*len1, x2 - vx*len2, y2 - vy*len2, laserWidth + Mathf.absin(pulseScl, pulseMag), light, useLod);
    }
}
