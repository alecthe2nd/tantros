package tantros.type.blockInput;

import mindustry.gen.Building;
import tantros.type.blockConfig.StateNameHolder;
import tantros.type.buildingState.BuildingState;
import tantros.type.buildingState.logic.signalling.LinkState;
import tantros.world.blocks.BlockExtended;

public class LinkStateInput<E extends BuildingState & LinkState> implements BlockInput{

    public Class<E> linksType;
    public StateNameHolder<E> nameHolder;

    public LinkStateInput(Class<E> linksType, StateNameHolder<E> nameHolder){
        this.linksType = linksType;
        this.nameHolder = nameHolder;
    }

    @Override
    public void apply(BlockExtended block) {
        block.configurable = true;
    }

    @Override
    public boolean onConfigureBuildTapped(BlockExtended.BuildExtended build, Building other) {
        LinkState links = build.getState(linksType, nameHolder.getName(linksType));

        if(build == other){
            build.deselect();
            return false;
        }
        if(links == null) return true;

        if(links.validLink(build, other) || links.containsLink(build, other.pos())){
            build.configure(other.pos());
            return false;
        }
        return true;
    }
}
