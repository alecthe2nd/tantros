package tantros.type.effect.logic;

import arc.func.Boolf;
import arc.func.Cons;
import arc.struct.Seq;
import arc.util.Log;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.world.Tile;
import tantros.type.blockConfig.AutolinkConfig;
import tantros.type.blockConfig.logic.NodeLinkConfig;
import tantros.type.buildingState.logic.signalling.NodeLinkState;
import tantros.type.effect.BlockEffect;
import tantros.type.effect.projector.range.RangeConfig;
import tantros.type.effect.projector.range.RangeState;
import tantros.world.blocks.BlockExtended;
import tantros.world.meta.placement.NodePlacement;

import static mindustry.Vars.*;

public class AutolinksNodes implements BlockEffect {
    protected static final Seq<Building> tempBuilds = new Seq<>();
    protected static int returnInt = 0;
    public RangeConfig rangeConfig;
    public NodeLinkConfig nodeLinkConfig;
    public AutolinkConfig autolinkConfig;

    public AutolinksNodes(AutolinkConfig autolinkConfig, RangeConfig rangeConfig, NodeLinkConfig nodeLinkConfig){
        this.autolinkConfig = autolinkConfig;
        this.rangeConfig = rangeConfig;
        this.nodeLinkConfig = nodeLinkConfig;
    }

    @Override
    public void onPlace(BlockExtended.BuildExtended build) {
        Log.info("placed");
        if (autolinkConfig.onPlace) {
            final NodeLinkState nodeLinks = build.getState(NodeLinkState.class, this.nodeLinkConfig.nodeLinkName);
            final RangeState rangeState = rangeConfig.getState(build);
            if (nodeLinks == null || rangeState == null || net.client() || nodeLinks.any()) return;

            getPotentialLinks(build.tile, build.team, rangeState.range(),
                    (other)-> autolinkConfig.autoLinkValid.get(build, other),
                    other -> {
                        if (!nodeLinks.containsLink(build, other.pos())) {
                            build.configureAny(other.pos());
                        }
            });
        }
    }
    @Override
    public void update(BlockExtended.BuildExtended build) {

    }

    protected void getPotentialLinks(Tile tile, Team team, float range, Boolf<Building> valid, Cons<Building> others){
        tempBuilds.clear();

        var tree = team.data().buildingTree;
        if(tree != null){
            tree.intersect(tile.worldx() - range, tile.worldy() - range, range * 2, range * 2, build -> {
                Log.info(build);
                if(valid.get(build) && !tempBuilds.contains(build)){
                    Log.info("was valid");
                    tempBuilds.add(build);
                }
            });
        }

        tempBuilds.sort((a, b) -> Float.compare(a.dst2(tile), b.dst2(tile)));
        Log.info(tempBuilds);
        returnInt = 0;

        tempBuilds.each(valid, t -> {
            Log.info(returnInt + " -> " + (returnInt + 1));
            if(returnInt ++ < nodeLinkConfig.connections){
                others.get(t);
            }
        });
    }
}
