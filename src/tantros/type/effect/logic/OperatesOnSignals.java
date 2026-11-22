package tantros.type.effect.logic;

import arc.graphics.Color;
import arc.struct.Seq;
import mindustry.content.Fx;
import tantros.type.blockConfig.logic.BeamLinkConfig;
import tantros.type.blockConfig.OperationConfig;
import tantros.type.blockConfig.logic.SignalInputConfig;
import tantros.type.blockConfig.logic.SignalOutputConfig;
import tantros.type.buildConfig.SetOperation;
import tantros.type.buildConfig.UpdateSignal;
import tantros.type.buildingState.logic.OperationSettingState;
import tantros.type.buildingState.logic.signalling.Signal;
import tantros.type.buildingState.logic.signalling.SignalInputState;
import tantros.type.buildingState.logic.signalling.SignalOutputState;
import tantros.type.effect.BlockEffect;
import tantros.type.effect.util.BlockEffectHolder;
import tantros.world.blocks.BlockExtended;

public class OperatesOnSignals implements BlockEffect {

    public SignalInputConfig inputConfig;

    public SendsSignalsToNeighbors sendsSignals;

    public OperationConfig ops;

    public static Seq<Object> params = new Seq<>();

    public OperatesOnSignals(BeamLinkConfig beamLinkConfig, SignalOutputConfig signalOutputConfig, SignalInputConfig inputConfig, OperationConfig ops) {
        this.ops = ops;
        this.inputConfig = inputConfig;
        this.sendsSignals = new SendsSignalsToNeighbors(signalOutputConfig, beamLinkConfig);
    }

    @Override
    public void applySubEffects(BlockEffectHolder block) {
        block.effect(sendsSignals);
    }

    @Override
    public void apply(BlockExtended block) {
        //timer = block.timers++;
        inputConfig.inputStateName = block.postStateRequest(()->new SignalInputState(inputConfig), "OperationInput", SignalInputState.class, Seq.with(UpdateSignal.class));
        ops.operationStateName = block.postStateRequest(()->new OperationSettingState(ops), "OperationSetting", OperationSettingState.class, Seq.with(SetOperation.class));
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {
        final SignalInputState input = build.getState(SignalInputState.class, inputConfig.inputStateName);
        final SignalOutputState outputState = build.getState(SignalOutputState.class, sendsSignals.outputConfig.outputStateName);
        final OperationSettingState state = build.getState(OperationSettingState.class, ops.operationStateName);
        if(input == null || outputState == null || state == null ) return;

        if(input.dirty || state.dirty){

            input.doOperation((layer)->{
                params.clear();
                boolean failed = false;
                for(int i = 0; i < state.currentOperation.params; i++){
                    Signal param = (state.currentOperation.params == 1 || i >= state.paramPriority.length)? input.get(layer): input.get(layer, build.fromLocalDir(state.paramPriority[i]));

                    if(param == null){
                        failed = true;
                        break;
                    }else{
                        params.add(param.getData());
                    }
                }

                if(failed){
                    outputState.stopSignal(layer);
                    Fx.freezing.create(build.x, build.y, 0, Color.white, null);
                } else{
                    Object prev = outputState.get(layer);
                    Object output = null;
                    if(state.currentOperation.acceptsParams(params)){
                        output = state.currentOperation.operate(params);
                    }
                    if(output == null){
                        outputState.stopSignal(layer);
                        Fx.despawn.create(build.x, build.y, 0, Color.white, null);
                    } else if(!output.equals(prev)) {
                        outputState.startSignal(build, output, layer);
                        Fx.attackCommand.create(build.x, build.y, 0, Color.white, null);
                    }
                }
            });
            input.dirty = false;
            state.dirty = false;
        }
    }
}
