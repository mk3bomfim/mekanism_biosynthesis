// language: Java, file: RenderAdvancedPyrolyticRetort.java, target: NeoForge 1.21.1 + Mekanism 10.7
package com.biosynthesis.mekanism_biosynthesis.client.render;

import com.biosynthesis.mekanism_biosynthesis.common.tile.machine.advanced.TileEntityAdvancedPyrolyticRetort;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Typed BER wrapper for the Advanced Pyrolytic Retort.
 */
public class RenderAdvancedPyrolyticRetort extends RenderTieredPyrolyticRetort<TileEntityAdvancedPyrolyticRetort> {

    public RenderAdvancedPyrolyticRetort(BlockEntityRendererProvider.Context context) {
        super(context);
    }
}
