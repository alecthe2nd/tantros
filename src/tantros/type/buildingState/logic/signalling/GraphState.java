package tantros.type.buildingState.logic.signalling;

import tantros.type.Graph;
import tantros.type.buildingState.BuildingState;

public class GraphState<E extends Graph> implements BuildingState {

    public E graph;

    public GraphState(E graph){
        this.graph = graph;
    }

    @Override
    public String getName() {
        return "GraphState";
    }

    @Override
    public int getVersion() {
        return 0;
    }

    @Override
    public void reset() {

    }
}
