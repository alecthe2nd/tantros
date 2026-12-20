package tantros.type.effect.logic;

import arc.math.geom.Point2;
import arc.struct.Seq;
import arc.util.Log;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.world.Tile;
import tantros.type.blockConfig.StateNameHolder;
import tantros.type.blockConfig.logic.*;
import tantros.type.buildConfig.UpdateSignal;
import tantros.type.buildingState.logic.signalling.*;
import tantros.type.effect.BlockEffect;
import tantros.type.effect.util.BlockEffectHolder;
import tantros.world.blocks.BlockExtended;

import static tantros.type.effect.logic.SendsSignals.logicLinkable;

public class RelaysSignals implements BlockEffect {

    public Seq<StateNameHolder<? extends LinkState>> possibleLinkStates = new Seq<>();

    public BeamLinkConfig beamLinkConfig;
    public SignalOutputConfig signalOutputConfig;
    public SignalInputConfig signalInputConfig;
    public NodeLinkConfig nodeLinkConfig;
    public SignalGraphConfig signalGraphConfig;

    public SendsSignalsToNeighbors sendsSignals;

    public int updateTimer;

    public RelaysSignals(
            BeamLinkConfig beamLinkConfig,
            SignalOutputConfig signalOutputConfig,
            SignalInputConfig signalInputConfig,
            NodeLinkConfig nodeLinkConfig,
            SignalGraphConfig signalGraphConfig){
        this.beamLinkConfig = beamLinkConfig;
        this.signalOutputConfig = signalOutputConfig;
        this.signalInputConfig = signalInputConfig;
        this.nodeLinkConfig = nodeLinkConfig;
        this.possibleLinkStates.addAll(nodeLinkConfig, beamLinkConfig);
        this.sendsSignals = new SendsSignalsToNeighbors(signalOutputConfig, beamLinkConfig);
        this.signalGraphConfig = signalGraphConfig;
    }

    public String linkStateName(BlockExtended.BuildExtended build){
        return beamLinkConfig.beamStateName;
    }

    public boolean hasLink(Building build){
        if(!(build instanceof BlockExtended.BuildExtended ex)) return false;
        NodeLinkState nodeLinkState = ex.getState(NodeLinkState.class, this.nodeLinkConfig.nodeLinkName);
        return (nodeLinkState != null && nodeLinkState.any());
    }

    @Override
    public void applySubEffects(BlockEffectHolder block) {
        block.effect(sendsSignals);
    }

    @Override
    public void apply(BlockExtended block) {
        updateTimer = block.timers++;
        this.nodeLinkConfig.nodeLinkName = block.postStateRequest(()->new NodeLinkState(nodeLinkConfig), "RelayNodeLinks", NodeLinkState.class, Seq.with(Integer.class, Point2[].class));
        this.signalInputConfig.inputStateName = block.postStateRequest(()->new SignalInputState(signalInputConfig), "SignalInput", SignalInputState.class, Seq.with(UpdateSignal.class));
        if(beamLinkConfig.condition == BeamLinkConfig.defaultCondition) beamLinkConfig.condition = logicLinkable;
        this.signalGraphConfig.graphStateName = block.postStateRequest(()->new SignalGraphState(signalGraphConfig), "SignalGraph");
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {
        final SignalInputState input = build.getState(SignalInputState.class, this.signalInputConfig.inputStateName);
        final SignalOutputState output = build.getState(SignalOutputState.class, this.sendsSignals.outputConfig.outputStateName);
        final BeamLinkState beamLinks = build.getState(BeamLinkState.class, this.beamLinkConfig.beamStateName);
        final NodeLinkState nodeLinks = build.getState(NodeLinkState.class, this.nodeLinkConfig.nodeLinkName);
        final SignalGraphState graphState = build.getState(SignalGraphState.class, signalGraphConfig.graphStateName);
        if(input == null || output == null || beamLinks == null || nodeLinks == null || graphState == null) return;

        if(input.dirty || graphState.dirty){
            input.doOperation(
                    (toPass, layer)->{
                        graphState.node.inputs[layer] = toPass;
                    },
                    (layer)->{
                        graphState.node.inputs[layer] = null;
                    },
                    true
            );
            input.dirty = false;
            graphState.dirty = false;
        }

        if(build.timer(updateTimer, 10)){
            for(int i = 0; i < signalGraphConfig.network.bandwidth; i++){
                Signal outSignal = output.get(i);
                Object prev = (outSignal != null)? outSignal.getData(): null;
                Object current = graphState.node.outputs[i];
                if(prev != current){
                    if(current == null){
                        output.stopSignal(i);
                    } else {
                        output.startSignal(build, current, i);
                    }
                }
            }
        }

    }

    @Override
    public void updateAlways(BlockExtended.BuildExtended build) {
        final NodeLinkState nodeLinks = build.getState(NodeLinkState.class, this.nodeLinkConfig.nodeLinkName);
        final SignalGraphState graphState = build.getState(SignalGraphState.class, signalGraphConfig.graphStateName);
        if(nodeLinks == null || graphState == null) return;
        nodeLinks.forEachAdded((link)->{
            if(link instanceof BlockExtended.BuildExtended linkEx) {
                SignalGraphState otherGraphState = linkEx.getState(SignalGraphState.class, signalGraphConfig.graphStateName);
                if(otherGraphState == null) return;
                graphState.merge(otherGraphState);
                Log.info("merged");
            }
        });
        nodeLinks.forEachRemoved((link)->{
            if(link instanceof BlockExtended.BuildExtended linkEx) {
                SignalGraphState otherGraphState = linkEx.getState(SignalGraphState.class, signalGraphConfig.graphStateName);
                if(otherGraphState == null) return;
                graphState.split(otherGraphState);
            }
        });
    }

    @Override
    public void onPlace(BlockExtended.BuildExtended build) {
        final NodeLinkState nodeLinks = build.getState(NodeLinkState.class, this.nodeLinkConfig.nodeLinkName);
        final SignalGraphState graphState = build.getState(SignalGraphState.class, signalGraphConfig.graphStateName);
        if(nodeLinks == null || graphState == null) return;
        nodeLinks.forEachLink((link, i)->{
            if(link instanceof BlockExtended.BuildExtended linkEx) {
                SignalGraphState otherGraphState = linkEx.getState(SignalGraphState.class, signalGraphConfig.graphStateName);
                if(otherGraphState == null) return;
                graphState.merge(otherGraphState);
            }
        }, build);
    }

    @Override
    public void onRemoved(BlockExtended.BuildExtended build) {
        final NodeLinkState nodeLinks = build.getState(NodeLinkState.class, this.nodeLinkConfig.nodeLinkName);
        final SignalGraphState graphState = build.getState(SignalGraphState.class, signalGraphConfig.graphStateName);
        if(nodeLinks == null || graphState == null) return;
        graphState.graph.remove(graphState.node);

        for(int i = 0; i < nodeLinks.links.size; ++i) {
            Tile other = Vars.world.tile(nodeLinks.links.get(i));
            if (other != null && (other.build instanceof BlockExtended.BuildExtended ex)) {
                final NodeLinkState otherNodeLinks = ex.getState(NodeLinkState.class, this.nodeLinkConfig.nodeLinkName);
                if (otherNodeLinks != null) {
                    otherNodeLinks.remove(build.pos());
                }
            }
        }

        nodeLinks.links.clear();
    }
}
