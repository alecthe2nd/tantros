package tantros.type.blockConfig;

import arc.func.Boolf;
import arc.func.Boolf2;
import mindustry.gen.Building;
import tantros.world.blocks.BlockExtended;

public class AutolinkConfig implements BlockConfig{

    public boolean onPlace = false;
    public boolean onUpdate = false;

    public Boolf2<BlockExtended.BuildExtended, Building> autoLinkValid = (build, other)->true;


}
