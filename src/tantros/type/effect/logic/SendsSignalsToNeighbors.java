package tantros.type.effect.logic;

import arc.struct.Seq;
import tantros.type.blockConfig.StateNameHolder;
import tantros.type.blockConfig.logic.BeamLinkConfig;
import tantros.type.blockConfig.logic.SignalOutputConfig;
import tantros.type.buildingState.logic.signalling.BeamLinkState;
import tantros.type.buildingState.logic.signalling.LinkState;
import tantros.type.effect.BlockEffect;
import tantros.type.effect.util.BlockEffectHolder;
import tantros.world.blocks.BlockExtended;

import static tantros.type.effect.logic.SendsSignals.logicLinkable;

public class SendsSignalsToNeighbors implements BlockEffect {

    public Seq<StateNameHolder<? extends LinkState>> possibleLinkStates = new Seq<>();

    public BeamLinkConfig beamConfig;
    public SendsSignals sendsSignals;
    public SignalOutputConfig outputConfig;

    public SendsSignalsToNeighbors(SignalOutputConfig outputConfig, BeamLinkConfig beamConfig){
        this.beamConfig = beamConfig;
        this.outputConfig = outputConfig;
        this.possibleLinkStates.add(beamConfig);
        this.sendsSignals = new SendsSignals(outputConfig, (b)-> beamConfig.beamStateName, possibleLinkStates);
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {

    }

    @Override
    public void applySubEffects(BlockEffectHolder block) {
        block.effect(sendsSignals);
    }

    @Override
    public void apply(BlockExtended block) {
        beamConfig.beamStateName = block.postStateRequest(()->new BeamLinkState(beamConfig), "SignalBeams");
        if(beamConfig.condition == BeamLinkConfig.defaultCondition) beamConfig.condition = logicLinkable;
    }
}
