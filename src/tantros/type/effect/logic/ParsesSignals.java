package tantros.type.effect.logic;

import arc.math.Mathf;
import arc.struct.Seq;
import mindustry.ctype.Content;
import mindustry.logic.LAccess;
import mindustry.logic.LVar;
import mindustry.logic.Senseable;
import tantros.logic.sense.CustomSense;
import tantros.type.blockConfig.logic.BeamLinkConfig;
import tantros.type.blockConfig.logic.SignalInputConfig;
import tantros.type.blockConfig.logic.SignalOutputConfig;
import tantros.type.buildConfig.SetParseType;
import tantros.type.buildConfig.UpdateSignal;
import tantros.type.buildingState.logic.SignalParserState;
import tantros.type.buildingState.logic.signalling.Signal;
import tantros.type.buildingState.logic.signalling.SignalInputState;
import tantros.type.buildingState.logic.signalling.SignalOutputState;
import tantros.type.effect.BlockEffect;
import tantros.type.effect.util.BlockEffectHolder;
import tantros.world.blocks.BlockExtended;

import java.util.Objects;

public class ParsesSignals implements BlockEffect {

    public String parserStateName = "";

    public SendsSignalsToNeighbors sendsSignals;

    public SignalInputConfig inputConfig;

    public int timer;

    public ParsesSignals(BeamLinkConfig beamLinkConfig, SignalOutputConfig outputConfig, SignalInputConfig inputConfig){
        sendsSignals = new SendsSignalsToNeighbors(outputConfig, beamLinkConfig);
        this.inputConfig = inputConfig;
    }

    @Override
    public void applySubEffects(BlockEffectHolder block) {
        block.effect(sendsSignals);
    }

    @Override
    public void apply(BlockExtended block) {
        timer = block.timers++;
        inputConfig.inputStateName = block.postStateRequest(()->new SignalInputState(inputConfig), "SignalParseInput", SignalInputState.class, Seq.with(UpdateSignal.class));
        parserStateName = block.postStateRequest(SignalParserState::new, "SignalParseType", SignalParserState.class, Seq.with(SetParseType.class));
    }

    @Override
    public void update(BlockExtended.BuildExtended build) {
        final SignalInputState input = build.getState(SignalInputState.class, inputConfig.inputStateName);
        final SignalOutputState output = build.getState(SignalOutputState.class, sendsSignals.outputConfig.outputStateName);
        final SignalParserState state = build.getState(SignalParserState.class, parserStateName);
        if(input == null || output == null || state == null ) return;

        boolean timeUp = build.timer(timer, 20);
        if(input.dirty || state.dirty || timeUp) {
            final Object sense = state.getParseType();
            input.doOperation((in, layer)->{

                Object out = parse(build, in, sense);

                if(out instanceof Integer i) out = i.doubleValue();
                if(out instanceof Float f) out = f.doubleValue();

                if(out instanceof Double d){
                    if (LVar.invalid(d)) out = null;
                    if(Mathf.zero(d)) out = 0D;
                }

                Object prev = null;
                Signal prevSig = output.get(layer);
                if(prevSig != null) prev = prevSig.getData();

                if(shouldUpdateSignal(out, prev)) {
                    if (out == null) {
                        output.stopSignal(layer);
                        //Fx.ballfire.create(build.x, build.y, 0, Color.white, null);
                    } else {
                        output.startSignal(build, out, layer);
                        //Fx.freezing.create(build.x, build.y, 0, Color.white, null);
                    }
                } else {

                    //Fx.attackCommand.create(build.x, build.y, 0, Color.white, null);
                }
            }, output::stopSignal, true);
            input.dirty = false;
            state.dirty = false;
        }


    }

    public Object parse(BlockExtended.BuildExtended build, Object target, Object sense){

        //note that remote units/buildings can be sensed as well
        if(target instanceof Senseable se){
            if(sense instanceof Content co){
                return se.sense(co);
            }else if(sense instanceof LAccess la){
                Object objOut = se.senseObject(la);

                if(objOut == Senseable.noSensed){
                    //numeric output
                    return se.sense(la);
                }else{
                    //object output
                    return objOut;
                }
            } else if (sense instanceof CustomSense custom && se instanceof CustomSense.CustomSenseable cse){
                Object objOut = cse.senseObject(custom);

                if(objOut == Senseable.noSensed){
                    //numeric output
                    return cse.sense(custom);
                }else{
                    //object output
                    return objOut;
                }
            }
        }else{
            if(sense == LAccess.size || sense == LAccess.bufferSize){
                if(target instanceof CharSequence seq){
                    return seq.length();
                }else if(target instanceof Seq<?> seq){
                    return seq.size;
                }
            }
        }
        return null;
    }

    public boolean shouldUpdateSignal(Object value, Object prev){
        if(Objects.equals(value, prev)) return false;
        if(value instanceof Float floatValue && prev instanceof Float floatPrev && Mathf.equal(floatValue, floatPrev)) return false;
        if(value instanceof Double doubleValue && prev instanceof Double doublePrev && Math.abs(doubleValue - doublePrev) <= 0.00001) return false;
        return true;
    }
}
