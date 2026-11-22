package tantros.type.effect.util;

import tantros.type.effect.BlockEffect;

public interface BlockEffectHolder {

    BlockEffect effect(BlockEffect effect);

    void effect(BlockEffect... effects);
}
