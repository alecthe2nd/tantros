package tantros.logic;

import arc.struct.IntSet;
import arc.struct.Queue;
import arc.struct.Seq;
import arc.util.pooling.Pool;
import tantros.gen.GraphUpdater;
import tantros.type.Graph;
import tantros.type.buildingState.logic.signalling.Signal;
import tantros.world.blocks.BlockExtended;

public class SignalGraph implements Graph {
    private static final Queue<Node> queue = new Queue<>();
    private static final IntSet seen = new IntSet();

    public final Seq<Node> nodes = new Seq<>();

    public final Network network;

    public final Object[] signals;

    private final GraphUpdater entity;

    private final int graphID;
    private static int lastGraphID;

    public SignalGraph(Network network){
        entity = GraphUpdater.create();
        entity.graph = this;
        entity.add();
        graphID = lastGraphID++;
        this.network = network;
        this.signals = new Object[network.bandwidth];
    }

    public void pullInputs(){
        Object current;
        Object incoming;
        for(int layer = 0; layer < signals.length; layer++){
            current = null;
            for(Node node : nodes){
                incoming = node.inputs[layer];
                if(incoming != null){
                    if(current == null){
                        current = incoming;
                    } else {
                        current = Signal.NOISE;
                    }
                }
            }
            signals[layer] = current;
        }
    }

    public void pushOutputs(){
        for(Node node: nodes) {
            System.arraycopy(signals, 0, node.outputs, 0, signals.length);
        }
    }

    @Override
    public void update() {
        nodes.removeAll((node)->!node.valid);
        if(entity != null && nodes.isEmpty()) entity.remove();
        pullInputs();
        pushOutputs();
    }

    public SignalGraph addGraph(SignalGraph graph){
        if(graph == this || graph.network != this.network) return this;

        //merge into other graph instead.
        if(graph.nodes.size > nodes.size){
            return graph.addGraph(this);
        }

        if(graph.entity != null) graph.entity.remove();

        for(Node tile : graph.nodes){
            add(tile);
        }

        checkAdd();
        return this;
    }

    public void add(Node node){
        if(node.graph != null && node.graph != this){
            node.graph.clear();
        }
        node.assign(this);
        nodes.add(node);
    }

    public void checkAdd(){
        if(entity != null) entity.add();
    }

    public void clear(){

        nodes.clear();
        //nothing left
        if(entity != null) entity.remove();
    }

    public void reflow(Node node){
        queue.clear();
        queue.addLast(node);
        seen.clear();
        while(queue.size > 0){
            Node child = queue.removeFirst();
            add(child);
            checkAdd();
            for(Node next : child.links){
                if(seen.add(next.build.pos())){
                    queue.addLast(next);
                }
            }
        }
    }

    /** Note that this does not actually remove the building from the graph;
     * it creates *new* graphs that contain the correct buildings. Doing this invalidates the graph. */
    public void remove(Node node){

        //go through all the connections of this node
        for(Node other : node.links){
            //a graph has already been assigned to this node from a previous call, skip it
            if(other.graph != this) continue;

            //create graph for this branch
            SignalGraph graph = new SignalGraph(this.network);
            graph.checkAdd();
            graph.add(other);
            //add to queue for BFS
            queue.clear();
            queue.addLast(other);
            while(queue.size > 0){
                //get child from queue
                Node child = queue.removeFirst();
                //add it to the new branch graph
                graph.add(child);
                //go through connections
                for(Node next : child.links){
                    //make sure it hasn't looped back, and that the new graph being assigned hasn't already been assigned
                    //also skip closed tiles
                    if(next != node && next.graph != graph){
                        graph.add(next);
                        queue.addLast(next);
                    }
                }
            }
            //update the graph once so direct consumers without any connected producer lose their power
            graph.update();
        }

        //implied empty graph here
        if(entity != null) entity.remove();
    }


    public static class Node implements Pool.Poolable {
        public Object[] inputs;
        public Object[] outputs;
        public Seq<Node> links = new Seq<>();
        public BlockExtended.BuildExtended build;
        public boolean valid = false;
        public SignalGraph graph;

        public void assign(SignalGraph graph){
            this.graph = graph;
            this.inputs = new Object[graph.network.bandwidth];
            this.outputs = new Object[graph.network.bandwidth];
        }

        public void init(SignalGraph graph, BlockExtended.BuildExtended build){
            this.assign(graph);
            this.build = build;
            valid = true;
        }

        @Override
        public void reset() {
            graph = null;
            inputs = null;
            outputs = null;
            valid = false;
            build = null;
            for(Node node: links){
                node.links.remove(this);
            }
            links.clear();
        }
    }

    public static class Network {
        public final int bandwidth;

        public Network(int bandwidth){
            this.bandwidth = bandwidth;
        }
    }
}
