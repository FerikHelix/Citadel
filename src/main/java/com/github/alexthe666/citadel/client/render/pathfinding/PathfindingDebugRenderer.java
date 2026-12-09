package com.github.alexthe666.citadel.client.render.pathfinding;

import com.github.alexthe666.citadel.Citadel;
import com.github.alexthe666.citadel.server.entity.pathfinding.raycoms.MNode;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Set;

public class PathfindingDebugRenderer {
    /**
     * Set of visited nodes.
     */
    public static Set<MNode> lastDebugNodesVisited = new HashSet<>();

    /**
     * Set of not visited nodes.
     */
    public static Set<MNode> lastDebugNodesNotVisited = new HashSet<>();

    /**
     * Set of nodes that belong to the chosen path.
     */
    public static Set<MNode> lastDebugNodesPath = new HashSet<>();

    /**
     * Render debugging information for the pathfinding system using the 26.4 gizmo API.
     *
     * @param ctx rendering context
     */
    public static void render(final WorldEventContext ctx) {
        try {
            for (final MNode n : lastDebugNodesVisited) {
                debugDrawNode(n, 0xffff0000, ctx);
            }

            for (final MNode n : lastDebugNodesNotVisited) {
                debugDrawNode(n, 0xff0000ff, ctx);
            }

            for (final MNode n : lastDebugNodesPath) {
                if (n.isReachedByWorker()) {
                    debugDrawNode(n, 0xffff6600, ctx);
                } else {
                    debugDrawNode(n, 0xff00ff00, ctx);
                }
            }
        } catch (final ConcurrentModificationException exc) {
            Citadel.LOGGER.catching(exc);
        }
    }

    private static void debugDrawNode(final MNode n, final int argbColor, final WorldEventContext ctx) {
        final Entity entity = Minecraft.getInstance().getCameraEntity();
        if (entity != null && n.pos.closerThan(entity.blockPosition(), 5d)) {
            renderDebugText(n, ctx);
        }

        final AABB box = new AABB(
            n.pos.getX() + 0.375D, n.pos.getY() + 0.375D, n.pos.getZ() + 0.375D,
            n.pos.getX() + 0.625D, n.pos.getY() + 0.625D, n.pos.getZ() + 0.625D
        );
        Gizmos.cuboid(box, GizmoStyle.stroke(argbColor));

        if (n.parent != null) {
            final Vec3 from = new Vec3(n.pos.getX() + 0.5D, n.pos.getY() + 0.5D, n.pos.getZ() + 0.5D);
            final Vec3 to = new Vec3(n.parent.pos.getX() + 0.5D, n.parent.pos.getY() + 0.5D, n.parent.pos.getZ() + 0.5D);
            Gizmos.line(from, to, 0xffbfbfbf);
        }
    }

    private static void renderDebugText(@NotNull final MNode n, final WorldEventContext ctx) {
        final String s1 = String.format("F: %.3f [%d]", n.getCost(), n.getCounterAdded());
        final String s2 = String.format("G: %.3f [%d]", n.getScore(), n.getCounterVisited());
        final Vec3 pos = new Vec3(n.pos.getX() + 0.5D, n.pos.getY() + 0.75D, n.pos.getZ() + 0.5D);
        Gizmos.billboardText(s1, pos.add(0.0D, 0.2D, 0.0D), TextGizmo.Style.forColorAndCentered(0xFFFFFFFF).withScale(0.25F)).setAlwaysOnTop();
        Gizmos.billboardText(s2, pos, TextGizmo.Style.forColorAndCentered(0xFFFFFFFF).withScale(0.25F)).setAlwaysOnTop();
    }
}
