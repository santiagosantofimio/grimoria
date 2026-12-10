package io.github.santiagosantofimio.grimoria.block;

import io.github.santiagosantofimio.grimoria.ModContent;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

public class MoonbloomCropBlock extends CropBlock {

    public MoonbloomCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModContent.MOONBLOOM_SEEDS.get();
    }
}
