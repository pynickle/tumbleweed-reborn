package com.euphony.tumbleweed.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Quaternionf;

public class TumbleweedRenderState extends EntityRenderState {
    public float alpha = 1.0f;
    public float scale = 1.0f;
    public float stretch = 1.0f;
    public final Quaternionf rotation = new Quaternionf();
    public float rotOffsetX;
    public float rotOffsetY;
    public float rotOffsetZ;
}
