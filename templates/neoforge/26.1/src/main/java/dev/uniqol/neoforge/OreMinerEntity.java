package dev.uniqol.neoforge;

import dev.uniqol.core.MinerScanPolicy;
import dev.uniqol.core.MinerWorldQueryBudget;
import dev.uniqol.core.MinerNavigationPolicy;
import dev.uniqol.core.NavigationRecoveryManager;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class OreMinerEntity extends Zombie {
    private static final String OWNER_KEY = "uniqol_owner";
    private static final String ANCHOR_X_KEY = "uniqol_anchor_x";
    private static final String ANCHOR_Y_KEY = "uniqol_anchor_y";
    private static final String ANCHOR_Z_KEY = "uniqol_anchor_z";
    private static final int APPROACH_QUERY_COST = 72;
    private static final int PATHFINDING_QUERY_COST = 48;
    private static final int CANDIDATE_PATH_QUERY_COST = 2 + APPROACH_QUERY_COST + PATHFINDING_QUERY_COST;
    private static final int TARGET_VALIDATION_QUERY_COST = 4;
    private static final int MINE_QUERY_COST = 8;
    private static final int MAX_SCAN_CANDIDATES = 32;
    private static final int MAX_REMEMBERED_DESTINATIONS = 256;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final TagKey<Block> COMMON_ORES = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath("c", "ores"));
    private static final TagKey<Block> FORGE_ORES = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath("forge", "ores"));

    private final NavigationRecoveryManager recoveryManager = new NavigationRecoveryManager();
    private final MinerWorldQueryBudget worldQueryBudget = new MinerWorldQueryBudget();
    private final List<ScoredOre> scanCandidates = new ArrayList<>();
    private final List<ScoredOre> rankedCandidates = new ArrayList<>();
    private final Map<BlockPos, DestinationFailure> obstacleMemory = new LinkedHashMap<>(256, 0.75F, true);
    private BlockPos deploymentAnchor;
    private long lastScanStartedAt;
    private boolean scanActive;
    private BlockPos scanOrigin;
    private int scanCursor;
    private int candidateSearchCursor;
    private BlockPos excludedCandidate;
    private boolean candidateSearchActive;
    private BlockPos targetOre;
    private BlockPos targetApproach;
    private BlockPos stagingPosition;
    private boolean stagedMovement;
    private boolean returningToAnchor;
    private UUID ownerId;

    public OreMinerEntity(EntityType<? extends Zombie> entityType, Level level) {
        super(entityType, level);
        lastScanStartedAt = level.getGameTime();
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new MinerGroundPathNavigation(this, level);
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    public void setOwner(UUID owner) {
        ownerId = owner;
    }

    public void setDeploymentAnchor(BlockPos anchor) {
        deploymentAnchor = anchor.immutable();
    }

    public boolean isOwnedBy(UUID owner) {
        return ownerId != null && ownerId.equals(owner);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (ownerId != null) {
            output.putString(OWNER_KEY, ownerId.toString());
        }
        if (deploymentAnchor != null) {
            output.putInt(ANCHOR_X_KEY, deploymentAnchor.getX());
            output.putInt(ANCHOR_Y_KEY, deploymentAnchor.getY());
            output.putInt(ANCHOR_Z_KEY, deploymentAnchor.getZ());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        String owner = input.getStringOr(OWNER_KEY, "");
        try {
            ownerId = owner.isEmpty() ? null : UUID.fromString(owner);
        } catch (IllegalArgumentException exception) {
            ownerId = null;
        }
        int anchorX = input.getIntOr(ANCHOR_X_KEY, Integer.MIN_VALUE);
        int anchorY = input.getIntOr(ANCHOR_Y_KEY, Integer.MIN_VALUE);
        int anchorZ = input.getIntOr(ANCHOR_Z_KEY, Integer.MIN_VALUE);
        deploymentAnchor = anchorX == Integer.MIN_VALUE || anchorY == Integer.MIN_VALUE
                || anchorZ == Integer.MIN_VALUE ? null : new BlockPos(anchorX, anchorY, anchorZ);
    }

    public ItemStack takePickaxe() {
        ItemStack pickaxe = getMainHandItem().copy();
        setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        return pickaxe;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        worldQueryBudget.beginTick(level.getGameTime());
        if (!UniqolConfig.ORE_MINER_ENABLED.get()) {
            scanActive = false;
            candidateSearchActive = false;
            clearTarget();
            return;
        }

        if (!isMinerWithinWorkingArea()) {
            returnToDeploymentAnchor();
            return;
        }
        returningToAnchor = false;

        boolean candidateSearchWasActive = candidateSearchActive;
        tickScan(level);
        if (!candidateSearchWasActive) {
            tickOreTarget(level);
        }
    }

    private void tickScan(ServerLevel level) {
        long gameTime = level.getGameTime();
        if (candidateSearchActive) {
            advanceCandidateSearch(level);
            return;
        }
        if (targetOre == null && !scanActive
                && MinerScanPolicy.shouldStartScan(gameTime, lastScanStartedAt, false)) {
            scanActive = true;
            scanOrigin = blockPosition().immutable();
            scanCursor = 0;
            scanCandidates.clear();
            lastScanStartedAt = gameTime;
        }
        if (!scanActive) {
            return;
        }

        int radius = UniqolConfig.MINER_SCAN_RADIUS.get();
        int width = radius * 2 + 1;
        int totalPositions = width * width * width;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        while (scanCursor < totalPositions && worldQueryBudget.tryConsume(2)) {
            int index = scanCursor++;
            int x = index % width - radius;
            int z = index / width % width - radius;
            int y = index / (width * width) - radius;
            pos.set(scanOrigin.getX() + x, scanOrigin.getY() + y, scanOrigin.getZ() + z);
            if (!level.hasChunkAt(pos)) {
                continue;
            }

            BlockState state = level.getBlockState(pos);
            if (isAllowedOre(state) && isWithinWorkingArea(pos)) {
                ScoredOre candidate = new ScoredOre(pos.immutable(), targetScore(state, pos));
                MinerScanPolicy.retainBestCandidate(scanCandidates, candidate, ScoredOre::score,
                        MAX_SCAN_CANDIDATES);
            }
        }

        if (scanCursor >= totalPositions) {
            scanActive = false;
            beginCandidateSearch(null);
        }
    }

    private BlockPos deploymentAnchor() {
        if (deploymentAnchor == null) {
            deploymentAnchor = blockPosition().immutable();
        }
        return deploymentAnchor;
    }

    private boolean isMinerWithinWorkingArea() {
        BlockPos anchor = deploymentAnchor();
        return MinerScanPolicy.isWithinWorkingDistance(getX(), getY(), getZ(),
                anchor.getX() + 0.5D, anchor.getY(), anchor.getZ() + 0.5D,
                UniqolConfig.MINER_MAX_WORKING_DISTANCE.get());
    }

    private boolean isWithinWorkingArea(BlockPos pos) {
        BlockPos anchor = deploymentAnchor();
        return MinerScanPolicy.isWithinWorkingDistance(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                anchor.getX() + 0.5D, anchor.getY(), anchor.getZ() + 0.5D,
                UniqolConfig.MINER_MAX_WORKING_DISTANCE.get());
    }

    private void returnToDeploymentAnchor() {
        if (!returningToAnchor) {
            scanActive = false;
            candidateSearchActive = false;
            scanCandidates.clear();
            rankedCandidates.clear();
            targetOre = null;
            targetApproach = null;
            stagingPosition = null;
            stagedMovement = false;
            recoveryManager.reset();
            getNavigation().stop();
        }
        if (returningToAnchor && !getNavigation().isDone()) {
            return;
        }
        if (returningToAnchor && tickCount % 20 != 0) {
            return;
        }

        returningToAnchor = true;
        if (!worldQueryBudget.tryConsume(PATHFINDING_QUERY_COST)) {
            return;
        }
        BlockPos anchor = deploymentAnchor();
        Path path = getNavigation().createPath(anchor, 0);
        if (path != null && path.canReach()) {
            getNavigation().moveTo(path, 1.0D);
        } else {
            getNavigation().stop();
        }
    }

    private void tickOreTarget(ServerLevel level) {
        if (targetOre == null) {
            return;
        }

        Player owner = ownerId == null ? null : level.getPlayerByUUID(ownerId);
        ItemStack pickaxe = getMainHandItem();
        if (owner == null || !owner.isAlive() || !owner.mayBuild() || !pickaxe.is(ItemTags.PICKAXES)) {
            clearTarget();
            return;
        }
        if (!worldQueryBudget.tryConsume(TARGET_VALIDATION_QUERY_COST)) {
            return;
        }
        if (!level.hasChunkAt(targetOre)) {
            clearTarget();
            return;
        }

        BlockState state = level.getBlockState(targetOre);
        if (!isAllowedOre(state) || !state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                || !pickaxe.isCorrectToolForDrops(state) || !level.mayInteract(owner, targetOre)
                || state.getDestroySpeed(level, targetOre) < 0.0F) {
            clearTarget();
            return;
        }

        if (recoveryManager.shouldRecover(level.getGameTime(), getX(), getY(), getZ())) {
            recoverNavigation(level);
            return;
        }

        if (distanceToSqr(targetOre.getX() + 0.5D, targetOre.getY() + 0.5D,
                targetOre.getZ() + 0.5D) <= 16.0D && hasClearMiningLine(level, targetOre)) {
            if (!worldQueryBudget.tryConsume(MINE_QUERY_COST)) {
                return;
            }
            mineTarget(level, owner, pickaxe, state);
            return;
        }

        if (stagedMovement && stagingPosition != null) {
            if (distanceToSqr(stagingPosition.getX() + 0.5D, stagingPosition.getY(),
                    stagingPosition.getZ() + 0.5D) <= 2.25D) {
                stagedMovement = false;
                stagingPosition = null;
                if (!navigateToApproach(level, null, false)) {
                    getNavigation().stop();
                }
            }
            return;
        }

        if (targetApproach == null || getNavigation().isDone() && tickCount % 20 == 0) {
            if (!navigateToApproach(level, null, false)) {
                getNavigation().stop();
            }
        }
    }

    private boolean isAllowedOre(BlockState state) {
        boolean ore = state.is(COMMON_ORES) || state.is(FORGE_ORES)
                || state.is(BlockTags.COAL_ORES) || state.is(BlockTags.COPPER_ORES)
                || state.is(BlockTags.DIAMOND_ORES) || state.is(BlockTags.EMERALD_ORES)
                || state.is(BlockTags.GOLD_ORES) || state.is(BlockTags.IRON_ORES)
                || state.is(BlockTags.LAPIS_ORES) || state.is(Blocks.NETHER_GOLD_ORE)
                || state.is(Blocks.NETHER_QUARTZ_ORE) || state.is(BlockTags.REDSTONE_ORES)
                || state.is(Blocks.ANCIENT_DEBRIS);
        List<? extends String> filter = UniqolConfig.MINER_ORE_FILTER.get();
        return ore && (filter.isEmpty() || CompatFilters.matchesBlock(filter, state));
    }

    private boolean hasClearMiningLine(ServerLevel level, BlockPos target) {
        if (!worldQueryBudget.tryConsume(1)) {
            return false;
        }
        Vec3 end = Vec3.atCenterOf(target);
        BlockHitResult result = level.clip(new ClipContext(getEyePosition(), end,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this));
        return result.getType() == HitResult.Type.BLOCK && result.getBlockPos().equals(target);
    }

    private List<BlockPos> findMineApproaches(ServerLevel level, BlockPos ore, BlockPos excludedApproach) {
        if (!worldQueryBudget.tryConsume(APPROACH_QUERY_COST)) {
            return List.of();
        }
        List<BlockPos> approaches = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            BlockPos approach = ore.relative(direction);
            BlockPos above = approach.above();
            BlockPos below = approach.below();
            if (approach.equals(excludedApproach) || !isWithinWorkingArea(approach)
                    || !level.hasChunkAt(approach)
                    || !level.hasChunkAt(above) || !level.hasChunkAt(below)) {
                continue;
            }

            BlockState feet = level.getBlockState(approach);
            BlockState head = level.getBlockState(above);
            BlockState floor = level.getBlockState(below);
            if (!feet.getCollisionShape(level, approach).isEmpty()
                    || !head.getCollisionShape(level, above).isEmpty()
                    || isLava(feet) || isLava(head) || isLava(floor)
                    || !floor.isFaceSturdy(level, below, Direction.UP)) {
                continue;
            }

            double dx = approach.getX() + 0.5D - getX();
            double dy = approach.getY() - getY();
            double dz = approach.getZ() + 0.5D - getZ();
            if (!level.noCollision(this, getBoundingBox().move(dx, dy, dz))) {
                continue;
            }

            Vec3 eye = new Vec3(approach.getX() + 0.5D, approach.getY() + 1.62D,
                    approach.getZ() + 0.5D);
            if (eye.distanceToSqr(Vec3.atCenterOf(ore)) > 16.0D
                    || !hasClearMiningLineFrom(level, eye, ore)) {
                continue;
            }
            approaches.add(approach.immutable());
        }
        return approaches;
    }

    private boolean isLava(BlockState state) {
        return state.getFluidState().is(Fluids.LAVA);
    }

    private boolean hasClearMiningLineFrom(ServerLevel level, Vec3 start, BlockPos target) {
        BlockHitResult result = level.clip(new ClipContext(start, Vec3.atCenterOf(target),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this));
        return result.getType() == HitResult.Type.BLOCK && result.getBlockPos().equals(target);
    }

    private Path createApproachPath(ServerLevel level, BlockPos ore, BlockPos excludedApproach) {
        List<BlockPos> approaches = findMineApproaches(level, ore, excludedApproach);
        if (approaches.isEmpty() || !worldQueryBudget.tryConsume(PATHFINDING_QUERY_COST)) {
            return null;
        }
        Path path = ((MinerGroundPathNavigation) getNavigation()).createPathToAny(new HashSet<>(approaches));
        return path != null && path.canReach() && approaches.contains(path.getTarget()) ? path : null;
    }

    private void beginCandidateSearch(BlockPos excludedOre) {
        rankedCandidates.clear();
        rankedCandidates.addAll(scanCandidates);
        candidateSearchCursor = 0;
        excludedCandidate = excludedOre;
        candidateSearchActive = true;
        getNavigation().stop();
    }

    private void advanceCandidateSearch(ServerLevel level) {
        long gameTime = level.getGameTime();
        while (candidateSearchCursor < rankedCandidates.size()) {
            ScoredOre scoredOre = rankedCandidates.get(candidateSearchCursor);
            BlockPos candidate = scoredOre.position();
            if (candidate.equals(excludedCandidate) || !isWithinWorkingArea(candidate)
                    || isCoolingDown(candidate, gameTime)) {
                candidateSearchCursor++;
                continue;
            }

            if (worldQueryBudget.remainingQueries() < CANDIDATE_PATH_QUERY_COST) {
                return;
            }
            candidateSearchCursor++;
            if (!worldQueryBudget.tryConsume(2) || !level.hasChunkAt(candidate)) {
                continue;
            }
            if (!isAllowedOre(level.getBlockState(candidate))) {
                continue;
            }

            Path path = createApproachPath(level, candidate, null);
            if (path == null) {
                recordFailure(candidate, "no reachable safe mining approach", gameTime);
                break;
            }

            targetOre = candidate.immutable();
            candidateSearchActive = false;
            rankedCandidates.clear();
            recoveryManager.reset();
            beginMovementAlong(path);
            return;
        }
        if (candidateSearchCursor >= rankedCandidates.size()) {
            candidateSearchActive = false;
            rankedCandidates.clear();
            scanCandidates.clear();
        }
    }

    private double targetScore(BlockState state, BlockPos ore) {
        DestinationFailure failure = obstacleMemory.get(ore);
        int failures = failure == null ? 0 : failure.attempts;
        double distance = Math.sqrt(distanceToSqr(ore.getX() + 0.5D, ore.getY() + 0.5D, ore.getZ() + 0.5D));
        return MinerNavigationPolicy.targetScore(orePriority(state), distance, failures);
    }

    private int orePriority(BlockState state) {
        if (state.is(Blocks.ANCIENT_DEBRIS)) {
            return 20;
        }
        if (state.is(BlockTags.DIAMOND_ORES) || state.is(BlockTags.EMERALD_ORES)) {
            return 16;
        }
        if (state.is(BlockTags.GOLD_ORES)) {
            return 10;
        }
        if (state.is(BlockTags.IRON_ORES) || state.is(BlockTags.COPPER_ORES)) {
            return 8;
        }
        if (state.is(BlockTags.REDSTONE_ORES) || state.is(BlockTags.LAPIS_ORES)
                || state.is(Blocks.NETHER_QUARTZ_ORE) || state.is(Blocks.NETHER_GOLD_ORE)) {
            return 7;
        }
        if (state.is(BlockTags.COAL_ORES)) {
            return 4;
        }
        return 5;
    }

    private void beginMovementAlong(Path path) {
        targetApproach = path.getTarget().immutable();
        stagingPosition = null;
        stagedMovement = false;
        if (path.getNodeCount() > 8) {
            int stageNode = Math.min(4, path.getNodeCount() - 2);
            BlockPos stage = path.getNode(stageNode).asBlockPos();
            if (!stage.equals(targetApproach)) {
                stagingPosition = stage.immutable();
                stagedMovement = true;
                getNavigation().moveTo(stage.getX() + 0.5D, stage.getY(), stage.getZ() + 0.5D, 1.0D);
                return;
            }
        }
        getNavigation().moveTo(path, 1.0D);
    }

    private boolean navigateToApproach(ServerLevel level, BlockPos excludedApproach, boolean allowStaging) {
        Path path = createApproachPath(level, targetOre, excludedApproach);
        if (path == null) {
            return false;
        }
        if (allowStaging) {
            beginMovementAlong(path);
        } else {
            targetApproach = path.getTarget().immutable();
            stagingPosition = null;
            stagedMovement = false;
            getNavigation().moveTo(path, 1.0D);
        }
        return true;
    }

    private void recoverNavigation(ServerLevel level) {
        long gameTime = level.getGameTime();
        int attempt = recoveryManager.recordRecovery(gameTime);
        if (attempt == 1) {
            if (!navigateToApproach(level, null, false)) {
                getNavigation().stop();
            }
            return;
        }
        if (attempt == 2) {
            if (!navigateToApproach(level, targetApproach, false)) {
                getNavigation().stop();
            }
            return;
        }

        BlockPos failedOre = targetOre;
        recordFailure(failedOre, "navigation remained stalled after path and approach retries", gameTime);
        clearTarget();
        beginCandidateSearch(failedOre);
    }

    private boolean isCoolingDown(BlockPos ore, long gameTime) {
        DestinationFailure failure = obstacleMemory.get(ore);
        return failure != null && gameTime < failure.retryAfterTick;
    }

    private void recordFailure(BlockPos ore, String reason, long gameTime) {
        DestinationFailure failure = obstacleMemory.computeIfAbsent(ore.immutable(), ignored -> new DestinationFailure());
        failure.attempts++;
        failure.reason = reason;
        long delay = MinerNavigationPolicy.retryDelayTicks(failure.attempts);
        failure.retryAfterTick = gameTime + delay;
        LOGGER.warn("Ore Miner {} could not reach ore at {}: {}; attempt {}; retrying in {} ticks",
                getUUID(), ore, reason, failure.attempts, delay);
        obstacleMemory.entrySet().removeIf(entry -> entry.getValue().retryAfterTick <= gameTime);
        while (obstacleMemory.size() > MAX_REMEMBERED_DESTINATIONS) {
            Iterator<BlockPos> oldest = obstacleMemory.keySet().iterator();
            oldest.next();
            oldest.remove();
        }
    }

    private void mineTarget(ServerLevel level, Player owner, ItemStack pickaxe, BlockState state) {
        BlockPos pos = targetOre;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL)) {
            Block.dropResources(state, level, pos, blockEntity, owner, pickaxe);
            pickaxe.hurtAndBreak(1, this, EquipmentSlot.MAINHAND);
        }
        obstacleMemory.remove(pos);
        clearTarget();
    }

    private void clearTarget() {
        targetOre = null;
        targetApproach = null;
        stagingPosition = null;
        stagedMovement = false;
        recoveryManager.reset();
        getNavigation().stop();
    }

    private static final class DestinationFailure {
        private int attempts;
        private long retryAfterTick;
        private String reason = "unknown";
    }

    private record ScoredOre(BlockPos position, double score) {
    }

    private static final class MinerGroundPathNavigation extends GroundPathNavigation {
        private MinerGroundPathNavigation(OreMinerEntity miner, Level level) {
            super(miner, level);
            setCanOpenDoors(true);
            setCanFloat(true);
        }

        private Path createPathToAny(Set<BlockPos> destinations) {
            return super.createPath(destinations, 0, false, 1);
        }
    }
}