package net.weirdninja9.neo_prism.entity.ai.navigation;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

public class ModPathNavigation extends GroundPathNavigation {
    public ModPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        nodeEvaluator = new WalkNodeEvaluator();
        nodeEvaluator.setCanPassDoors(true);
        return new ModPathFinder(nodeEvaluator, maxVisitedNodes);
    }

    @Override
    protected void followThePath() {
        Path path = Objects.requireNonNull(this.path);
        Vec3 entityPos = getTempMobPos();
        int pathLength = path.getNodeCount();

        for (int i = path.getNextNodeIndex(); i < path.getNodeCount(); i++) {
            if ((double) path.getNode(i).y != Math.floor(entityPos.y)) {
                pathLength = i;
                break;
            }
        }

        Vec3 base = entityPos.add(-mob.getBbWidth() * 0.5f, 0.0f, -mob.getBbWidth() * 0.5f);
        Vec3 max = base.add(mob.getBbWidth(), mob.getBbHeight(), mob.getBbWidth());
        if (tryShortcut(path, new Vec3(mob.getX(), mob.getY(), mob.getZ()), pathLength, base, max) &&
                (isAt(path, 0.5f) || atElevationChange(path) && isAt(path, mob.getBbWidth() * 0.5f))) {
            path.setNextNodeIndex(path.getNextNodeIndex() + 1);
        }

        mob.moveTo(entityPos.x, entityPos.y, entityPos.z, mob.getYRot(), mob.getXRot());
    }

    private boolean isAt(Path path, float threshold) {
        Vec3 pathPos = path.getNextEntityPos(mob);
        return Math.abs(mob.getX() - pathPos.x) < threshold
                && Math.abs(mob.getZ() - pathPos.z) < threshold
                && Math.abs(mob.getY() - pathPos.y) < 1.0f;
    }

    private boolean atElevationChange(Path path) {
        int curr = path.getNextNodeIndex();
        int end = Math.min(path.getNodeCount(), curr + Mth.ceil(mob.getBbWidth() * 0.5f) + 1);
        int currY = path.getNode(curr).y;

        for (int i = curr + 1; i < end; i++) {
            if (path.getNode(i).y != currY) {
                return true;
            }
        }

        return false;
    }

    private boolean tryShortcut(Path path, Vec3 entityPos, int pathLength, Vec3 base, Vec3 max) {
        int i = pathLength;

         while (--i > path.getNextNodeIndex()) {
             Vec3 vec = path.getEntityPosAtNode(mob, i).subtract(entityPos);
             if (sweep(vec, base, max)) {
                 path.setNextNodeIndex(i);
                 return false;
             }
         }

         return true;
    }

    private boolean sweep(Vec3 vec, Vec3 base, Vec3 max) {
        float t = 0.0f;
        float max_t = (float) vec.length();
        if (max_t < 1.0e-8f) {
            return true;
        } else {
            float[] tr = new float[3];
            int[] ldi = new int[3];
            int[] tri = new int[3];
            int[] step = new int[3];
            float[] tDelta = new float[3];
            float[] tNext = new float[3];
            float[] normed = new float[3];

            for (int i = 0; i < 3; i++) {
                float value = element(vec, i);
                boolean dir = value >= 0.0f;
                step[i] = dir ? 1 : -1;
                float lead = element(dir ? max : base, i);
                tr[i] = element(dir ? max : base, i);
                ldi[i] = leadEdgeToInt(lead, step[i]);
                tri[i] = trailEdgeToInt(tr[i], step[i]);
                normed[i] = value / max_t;
                tDelta[i] = Mth.abs(max_t / value);
                float dist = dir ? (float) (ldi[i] + 1) - lead : lead - (float) ldi[i];
                tNext[i] = tDelta[i] < Float.POSITIVE_INFINITY ? tDelta[i] * dist : Float.POSITIVE_INFINITY;
            }

            return true;
        }
    }

    protected boolean canUpdatePath(BlockPathTypes pathType) {
        if (pathType == BlockPathTypes.WATER) {
            return false;
        } else {
            return pathType != BlockPathTypes.LAVA && pathType != BlockPathTypes.OPEN;
        }
    }

    static int leadEdgeToInt(float coord, int step) {
        return Mth.floor(coord - (float) step * 1.0e-8f);
    }

    static int trailEdgeToInt(float coord, int step) {
        return Mth.floor(coord - (float) step * 1.0e-8f);
    }

    static float element(Vec3 v, int i) {
        return switch (i) {
            case 0 -> (float) v.x;
            case 1 -> (float) v.y;
            case 2 -> (float) v.z;
            default -> 0.0f;
        };
    }
}