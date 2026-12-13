package tantros.world.meta;

import mindustry.type.Liquid;

public record OutputRules(DirectionalOutput<Liquid> liquidOutputDirs, int heatOutputDir) {

    public static final OutputRules DEFAULT = new OutputRules();

    public OutputRules(DirectionalOutput<Liquid> liquidOutputDirs) {
        this(liquidOutputDirs, 0);
    }

    public OutputRules(int heatOutputDir) {
        this(DirectionalOutput.DEFAULT_LIQUID_OUTPUT, heatOutputDir);
    }

    public OutputRules() {
        this(DirectionalOutput.DEFAULT_LIQUID_OUTPUT, 0);
    }

}
