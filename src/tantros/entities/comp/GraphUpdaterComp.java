package tantros.entities.comp;

import ent.anno.Annotations;
import ent.anno.Annotations.EntityComponent;
import mindustry.gen.Entityc;
import mindustry.world.blocks.power.PowerGraph;
import tantros.gen.GraphUpdaterc;
import tantros.type.Graph;

@Annotations.EntityDef(value = {GraphUpdaterc.class}, serialize = false)
@EntityComponent
abstract class GraphUpdaterComp implements Entityc{
    public transient Graph graph;

    @Override
    public void update(){
        graph.update();
    }
}
