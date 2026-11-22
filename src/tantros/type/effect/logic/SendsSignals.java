package tantros.type.effect.logic;

import arc.func.Boolf2;
import arc.func.Func;
import arc.struct.Seq;
import arc.util.Log;
import mindustry.gen.Building;
import tantros.type.blockConfig.StateNameHolder;
import tantros.type.blockConfig.logic.SignalOutputConfig;
import tantros.type.buildConfig.UpdateSignal;
import tantros.type.buildingState.logic.signalling.LinkState;
import tantros.type.buildingState.logic.signalling.SignalOutputState;
import tantros.type.effect.BlockEffect;
import tantros.world.blocks.BlockExtended;

import static mindustry.Vars.net;

public class SendsSignals implements BlockEffect {

    public static Boolf2<BlockExtended.BuildExtended, Building> logicLinkable = (self, other)->other.block.configurations.containsKey(UpdateSignal.class);

    public Func<BlockExtended.BuildExtended, String> linksToCheck;
    public Seq<StateNameHolder<? extends LinkState>> possibleStateNames;

    public SignalOutputConfig outputConfig;

    public SendsSignals(SignalOutputConfig outputConfig, Func<BlockExtended.BuildExtended, String> linksToCheck, Seq<StateNameHolder<? extends LinkState>> possibleStateNames){
        this.outputConfig = outputConfig;
        this.linksToCheck = linksToCheck;
        this.possibleStateNames = possibleStateNames;
    }

    @Override
    public void apply(BlockExtended block) {
        outputConfig.outputStateName = block.postStateRequest(()->new SignalOutputState(outputConfig), "SignalOutput");
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {

        SignalOutputState signalOutput = build.getState(SignalOutputState.class, outputConfig.outputStateName);
        LinkState linked = build.getState(LinkState.class, linksToCheck.get(build));
        if(signalOutput == null || linked == null) return;
        boolean needsUpdate = signalOutput.dirty || linked.anyDirty();
        boolean updateAll = signalOutput.dirty;
        if(needsUpdate && (net.server() || !net.active())){
            LinkState.DirectedLinkCons cons = (link, i)->{
                if (link instanceof BlockExtended.BuildExtended recipient) {
                    UpdateSignal signal = UpdateSignal.getEmpty(build, i);
                    signal.addSignals(signalOutput.signals);
                    recipient.configureAny(signal);
                }
            };
            if(updateAll){
                linked.forEachLink(cons, build);
            }else {
                linked.forEachDirtyLink(cons, build);
            }
            signalOutput.dirty = false;

        }
        for(StateNameHolder<? extends LinkState> name: possibleStateNames) {
            LinkState toCheck = name.getState(build);
            if(toCheck == null) continue;
            toCheck.forEachRemoved((building) -> {
                if (building.isValid() && building instanceof BlockExtended.BuildExtended other) {
                    Log.info("clearing " + other + " - " + build.relativeTo(building));
                    other.configureAny(UpdateSignal.getEmpty(build, build.relativeTo(building)));
                }
            });
        }
    }

    @Override
    public void onRemoved(BlockExtended.BuildExtended build) {
        if(net.server() || !net.active()) {
            LinkState linked = build.getState(LinkState.class, linksToCheck.get(build));
            if(linked == null) return;
            linked.forEachLink((other, dir)->{
                if (!(other instanceof BlockExtended.BuildExtended recipient)) return;
                if (!other.isValid()) return;
                recipient.configureAny(UpdateSignal.getEmpty(build, dir));
            }, build);
            linked.forEachRemoved((other)->{
                if (!(other instanceof BlockExtended.BuildExtended recipient)) return;
                if (!other.isValid()) return;
                recipient.configureAny(UpdateSignal.getEmpty(build, build.relativeTo(recipient)));
            });
        }
    }
}
