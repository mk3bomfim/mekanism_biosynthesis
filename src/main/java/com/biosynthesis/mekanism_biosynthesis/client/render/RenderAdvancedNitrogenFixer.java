// language: Java, file: RenderAdvancedNitrogenFixer.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedNitrogenFixer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Typed BER wrapper for the Advanced Atmospheric Nitrogen Fixer.
 */
public class RenderAdvancedNitrogenFixer extends RenderTieredNitrogenFixer<TileEntityAdvancedNitrogenFixer> {

    public RenderAdvancedNitrogenFixer(BlockEntityRendererProvider.Context context) {
        super(context);
    }
}
