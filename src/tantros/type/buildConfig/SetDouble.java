package tantros.type.buildConfig;

import arc.util.io.Reads;
import arc.util.io.Writes;

public class SetDouble extends BuildConfigurationUnit{

    public double number = 0;

    @Override
    public void read(Reads read) {
        number = read.d();
    }

    @Override
    public void write(Writes write) {
        write.d(number);
    }

    @Override
    public void reset() {
        number = 0;
    }
}
