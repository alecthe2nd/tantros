package tantros.type.blockConfig.logic;

import arc.func.Boolf2;
import arc.func.Boolp;
import arc.func.Func;
import mindustry.gen.Building;
import tantros.type.blockConfig.BlockConfig;
import tantros.type.blockConfig.StateNameHolder;
import tantros.type.buildingState.logic.signalling.BeamLinkState;
import tantros.type.buildingState.logic.signalling.NodeLinkState;
import tantros.type.buildingState.logic.signalling.SignalGraphState;
import tantros.world.blocks.BlockExtended;

public class NodeLinkConfig implements BlockConfig, StateNameHolder<NodeLinkState> {

    public String nodeLinkName = "";

    public int connections = 1;

    /**
    * When true, this block linking to a block will have that block link back.
    * */
    public boolean syncedLink = false;

    public Boolf2<BlockExtended.BuildExtended, Building> filter = (b,o)->true;

    @Override
    public String getName(Class<NodeLinkState> type) {
        return this.nodeLinkName;
    }

    @Override
    public Class<NodeLinkState> getType() {
        return NodeLinkState.class;
    }

    public boolean validLinks(BlockExtended.BuildExtended build, Building other){
        NodeLinkState nodeLinks = this.getState(build);
        return nodeLinks != null && nodeLinks.validLink(build, other);
    }
}
