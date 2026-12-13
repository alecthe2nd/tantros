package tantros.world.meta;

import mindustry.type.Liquid;

public class OutputRules {

    public static final OutputRules DEFAULT = new OutputRules();

    public final DirectionalOutput<Liquid> liquidOutputDirs;

    public final int heatOutputDir;

    public OutputRules(DirectionalOutput<Liquid> liquidOutputDirs, int heatOutputDir) {
        this.liquidOutputDirs = liquidOutputDirs;
        this.heatOutputDir = heatOutputDir;
    }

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
