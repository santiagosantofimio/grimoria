package io.github.santiagosantofimio.grimoria.block;

import net.minecraft.util.Mth;
import net.minecraft.world.level.block.OreBlock;

import java.util.Random;

public class EtherOreBlock extends OreBlock {

    public EtherOreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected int xpOnDrop(Random random) {
        return Mth.nextInt(random, 1, 4);
    }
}
