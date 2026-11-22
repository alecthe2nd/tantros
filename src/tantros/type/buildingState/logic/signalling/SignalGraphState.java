package tantros.type.buildingState.logic.signalling;

import arc.util.Log;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.world.Tile;
import tantros.logic.SignalGraph;
import tantros.type.blockConfig.logic.SignalGraphConfig;
import tantros.type.buildingState.BuildingState;
import tantros.world.blocks.BlockExtended;

public class SignalGraphState implements BuildingState {

    public SignalGraphConfig config;

    public SignalGraph graph;

    public SignalGraph.Node node;

    public boolean dirty = false;

    public SignalGraphState(SignalGraphConfig config){
        this.config = config;
    }

    @Override
    public void initState(BlockExtended ownerType, BlockExtended.BuildExtended owner) {
        graph = new SignalGraph(config.network);
        this.node = Pools.obtain(SignalGraph.Node.class, SignalGraph.Node::new);
        this.node.init(graph,owner);
        this.graph.add(node);
    }

    @Override
    public void onRemove(BlockExtended.BuildExtended build) {
        graph.remove(node);
        Pools.free(node);
    }

    @Override
    public String getName() {
        return "SignalGraphState";
    }

    @Override
    public int getVersion() {
        return 0;
    }

    @Override
    public void reset() {

    }

    public void merge(SignalGraphState other){
        Log.info("merging " + this.graph + " and " + other.graph);
        if(this.graph == other.graph) return;
        SignalGraph merged = this.graph.addGraph(other.graph);
        this.graph = merged;
        other.graph = merged;
        this.node.links.add(other.node);
        other.node.links.add(this.node);
        Log.info(this.graph + " and " + other.graph + "should be alike");
        dirty = true;
        other.dirty = true;
    }

    public void split(SignalGraphState other){
        Log.info("splitting " + this.graph + " and " + other.graph);
        if(this.graph != other.graph) return;
        SignalGraph original = this.graph;
        SignalGraph split = new SignalGraph(original.network);
        SignalGraph otherSplit = new SignalGraph(original.network);
        this.node.links.remove(other.node);
        other.node.links.remove(this.node);
        other.graph = otherSplit;
        this.graph = split;
        split.reflow(this.node);
        otherSplit.reflow(other.node);
        Log.info(this.graph + " and " + other.graph + "should be different");
        dirty = true;
        other.dirty = true;
    }
}
