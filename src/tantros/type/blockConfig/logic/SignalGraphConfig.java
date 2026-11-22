package tantros.type.blockConfig.logic;

import tantros.logic.SignalGraph;
import tantros.type.blockConfig.BlockConfig;

public class SignalGraphConfig implements BlockConfig {

    public String graphStateName = "";

    public SignalGraph.Network network;

    public SignalGraphConfig(SignalGraph.Network network){
        this.network = network;
    }

}
