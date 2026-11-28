// language: Java, file: RenderAdvancedMicrobialFermenter.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedMicrobialFermenter;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Typed BER wrapper for the Advanced Microbial Fermenter.
 */
public class RenderAdvancedMicrobialFermenter extends RenderTieredMicrobialFermenter<TileEntityAdvancedMicrobialFermenter> {

    public RenderAdvancedMicrobialFermenter(BlockEntityRendererProvider.Context context) {
        super(context);
    }
}
