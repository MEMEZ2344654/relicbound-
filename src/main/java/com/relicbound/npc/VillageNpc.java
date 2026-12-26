package com.relicbound.npc;

import com.relicbound.entity.ModEntities;
import com.relicbound.village.BuildingSite;
import com.relicbound.village.Reputation;
import com.relicbound.village.Resident;
import com.relicbound.village.Settlement;
import com.relicbound.village.SettlementManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/** Someone to talk to and trade with. Most of them live in a {@link Settlement}, which also brings them back if they get lost. */
public final class VillageNpc extends PathfinderMob implements Merchant {
    /** Textures per profession. */
    public static final int LOOKS = 3;

    private static final EntityDataAccessor<Integer> PROFESSION = SynchedEntityData.defineId(VillageNpc.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(VillageNpc.class, EntityDataSerializers.INT);

    private static final double TALK_DISTANCE = 8.0;
    private static final int TALK_TICKS = 600;
    private static final int TRAVELER_STAYS_TICKS = 24000;
    private static final int HIT_PENALTY = -8;
    private static final int KILL_PENALTY = -60;
    private static final double GUARD_CALL_DISTANCE = 24.0;
    private static final int REGENERATION_TICKS = 40;
    private static final float CIVILIAN_DAMAGE = 0.35F;

    private Personality personality = Personality.CHEERFUL;
    private @Nullable UUID village;
    private @Nullable MerchantOffers offers;
    /** The day the shop was filled. */
    private long stockDay = -1L;
    private int trades;
    /** Travelers leave after a while. */
    private int staysTicks = TRAVELER_STAYS_TICKS;
    private @Nullable Player customer;
    private @Nullable Player partner;
    private int partnerTicks;

    public VillageNpc(EntityType<? extends VillageNpc> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.getNavigation().setCanOpenDoors(true);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 30.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.ATTACK_DAMAGE, 6.0)
            .add(Attributes.FOLLOW_RANGE, 32.0)
            .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PROFESSION, NpcProfession.WANDERER.ordinal());
        builder.define(LOOK, 0);
    }

    // --- Who they are ----------------------------------------------------------------------------------------------

    public NpcProfession profession() {
        return NpcProfession.values()[Math.floorMod(this.entityData.get(PROFESSION), NpcProfession.values().length)];
    }

    public int look() {
        return Math.floorMod(this.entityData.get(LOOK), LOOKS);
    }

    public Personality personality() {
        return this.personality;
    }

    /** Gives them the identity of someone who lives in a village. */
    public void settle(Settlement settlement, Resident resident) {
        this.village = settlement.id();
        this.become(resident.profession(), resident.personality(), resident.name(), resident.look());
    }

    private void become(NpcProfession profession, Personality newPersonality, String name, int look) {
        this.entityData.set(PROFESSION, profession.ordinal());
        this.entityData.set(LOOK, look);
        this.personality = newPersonality;
        this.setCustomName(Component.literal(name));
        if (profession.isFighter()) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100.0);
            this.getAttribute(Attributes.ARMOR).setBaseValue(14.0);
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(9.0);
        }
        this.setHealth(this.getMaxHealth());
    }

    /** For someone without a village. */
    public static @Nullable VillageNpc spawnAlone(ServerLevel level, NpcProfession profession, BlockPos pos) {
        VillageNpc npc = ModEntities.VILLAGE_NPC.get().create(level, EntitySpawnReason.EVENT);
        if (npc != null) {
            npc.randomize(profession);
            npc.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(npc);
        }
        return npc;
    }

    private void randomize(NpcProfession profession) {
        Personality[] all = Personality.values();
        this.become(profession, all[this.random.nextInt(all.length)], NpcNames.person(this.random), this.random.nextInt(LOOKS));
    }

    /** Spawn eggs bring a traveling merchant. Forge marks this method as deprecated for callers, not for mobs. */
    @Override
    @SuppressWarnings("deprecation")
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
        if (this.village == null && this.getCustomName() == null) {
            this.randomize(NpcProfession.WANDERER);
        }
        return super.finalizeSpawn(level, difficulty, reason, group);
    }

    public @Nullable Settlement settlement() {
        return this.village != null && this.level() instanceof ServerLevel level ? SettlementManager.byId(level, this.village) : null;
    }

    public @Nullable Resident resident() {
        Settlement settlement = this.settlement();
        return settlement == null ? null : settlement.residents().stream().filter(resident -> this.getUUID().equals(resident.entity())).findFirst().orElse(null);
    }

    // --- Behavior --------------------------------------------------------------------------------------------------

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TalkGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return VillageNpc.this.profession().isFighter() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.25) {
            @Override
            public boolean canUse() {
                return !VillageNpc.this.profession().isFighter() && super.canUse();
            }
        });
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Monster.class, 8.0F, 1.0, 1.25) {
            @Override
            public boolean canUse() {
                return !VillageNpc.this.profession().isFighter() && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(5, new RoutineGoal(this));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return VillageNpc.this.profession().isFighter() && super.canUse();
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
            (target, level) -> this.profession().isFighter() && target instanceof Enemy && !(target instanceof Creeper)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
            (target, level) -> this.profession() == NpcProfession.GUARD && target instanceof ServerPlayer player && this.isHatedHere(player)));
    }

    private boolean isHatedHere(ServerPlayer player) {
        Settlement settlement = this.settlement();
        return settlement != null && settlement.standing(player) == Reputation.HOSTILE;
    }

    /** Makes a monster go for villages instead of waiting for players. */
    public static void makeEnemy(Mob raider, BlockPos center) {
        raider.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(raider, Player.class, true));
        raider.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(raider, VillageNpc.class, true));
        if (raider instanceof PathfinderMob walker) {
            raider.goalSelector.addGoal(4, new RoutineGoal.March(walker, center));
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.partner != null && (--this.partnerTicks <= 0 || !this.partner.isAlive() || this.partner.distanceTo(this) > TALK_DISTANCE)) {
            this.partner = null;
        }
        if (this.tickCount % REGENERATION_TICKS == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0F);
        }
        if (this.tickCount % 100 != 0) {
            return;
        }
        if (this.village == null) {
            this.staysTicks -= 100;
            if (this.staysTicks <= 0 && this.customer == null && this.partner == null) {
                this.discard();
            }
        } else if (this.resident() == null) {
            // The village lost track of them and someone else took their name.
            this.discard();
        }
    }

    /** Where a villager should be now. */
    BlockPos wantedPlace() {
        Settlement settlement = this.settlement();
        Resident resident = this.resident();
        if (settlement == null || resident == null) {
            return this.blockPosition();
        }
        BuildingSite site = settlement.construction();
        long time = this.level().getDayTime() % 24000L;
        boolean day = time < 12500L;
        if (this.profession().isFighter()) {
            return settlement.isUnderAttack() || !day ? settlement.center() : resident.place();
        }
        if (settlement.isUnderAttack() || !day) {
            return resident.place();
        }
        if (this.isBuilder(settlement) && site != null) {
            return site.origin().above();
        }
        // Everyone meets around noon, and stays longer when there is something to celebrate.
        return settlement.isFestive() || time > 5500L && time < 7500L ? settlement.center() : resident.place();
    }

    /** The merchant and the farmer help to build. */
    boolean isBuilder(Settlement settlement) {
        return settlement.construction() != null && (this.profession() == NpcProfession.FARMER
            || this.profession() == NpcProfession.MERCHANT && settlement.resident(NpcProfession.FARMER) == null);
    }

    boolean isTalking() {
        return this.partner != null || this.customer != null;
    }

    @Nullable Player partner() {
        return this.partner != null ? this.partner : this.customer;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        Settlement settlement = this.settlement();
        if (this.level() instanceof ServerLevel level && settlement != null) {
            if (source.getEntity() instanceof ServerPlayer player && !player.isCreative()) {
                settlement.addReputation(player, KILL_PENALTY);
            }
            settlement.onResidentDied(level, this);
            settlement.playersIn(level).forEach(player -> player.sendSystemMessage(
                Component.translatable("gui.relicbound.village.died", this.getName(), this.profession().displayName(), settlement.name()).withStyle(ChatFormatting.RED)));
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // Villages would lose too many people in attacks otherwise.
        boolean unfair = source.getEntity() instanceof Enemy && !this.profession().isFighter();
        boolean hurt = super.hurtServer(level, source, unfair ? amount * CIVILIAN_DAMAGE : amount);
        if (hurt && source.getEntity() instanceof ServerPlayer player && !player.isCreative()) {
            Settlement settlement = this.settlement();
            if (settlement != null) {
                settlement.addReputation(player, HIT_PENALTY);
                for (VillageNpc guard : level.getEntitiesOfClass(VillageNpc.class, this.getBoundingBox().inflate(GUARD_CALL_DISTANCE), npc -> npc.profession().isFighter())) {
                    guard.setTarget(player);
                }
            }
        }
        return hurt;
    }

    // --- Talking ---------------------------------------------------------------------------------------------------

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !this.isAlive() || player.isSecondaryUseActive()) {
            return super.mobInteract(player, hand);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            NpcTalk.start(serverPlayer, this);
        }
        return InteractionResult.SUCCESS;
    }

    /** Stops them from walking away. */
    void listenTo(Player player) {
        this.partner = player;
        this.partnerTicks = TALK_TICKS;
        this.getNavigation().stop();
    }

    void stopListening(Player player) {
        if (this.partner == player) {
            this.partner = null;
        }
    }

    boolean canTalkTo(Player player) {
        return this.isAlive() && player.isAlive() && !player.isSpectator() && player.level() == this.level() && player.distanceTo(this) < TALK_DISTANCE;
    }

    // --- Shop ------------------------------------------------------------------------------------------------------

    void openShop(ServerPlayer player) {
        if (!this.profession().hasShop() || this.customer != null && this.customer != player) {
            player.displayClientMessage(Component.translatable("gui.relicbound.npc.busy", this.getName()), true);
            return;
        }
        this.setTradingPlayer(player);
        NpcShops.setPrices(this.getOffers(), NpcShops.discount(player, this.personality, this.settlement()));
        this.openTradingScreen(player, Component.translatable("gui.relicbound.npc.shop", this.getName(), this.profession().displayName()), 0);
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        this.customer = player;
        if (player == null && this.offers != null) {
            this.offers.forEach(MerchantOffer::resetSpecialPriceDiff);
        }
    }

    @Override
    public @Nullable Player getTradingPlayer() {
        return this.customer;
    }

    /** Filled again every morning. */
    @Override
    public MerchantOffers getOffers() {
        long today = this.level().getDayTime() / 24000L;
        if (this.offers == null || this.stockDay != today && (this.village != null || this.stockDay < 0L)) {
            Settlement settlement = this.settlement();
            this.offers = NpcShops.stock(this.profession(), settlement == null ? 1 : settlement.level(), this.random);
            this.stockDay = today;
        }
        return this.offers;
    }

    @Override
    public void overrideOffers(MerchantOffers newOffers) {
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        this.playSound(this.getNotifyTradeSound(), 1.0F, this.getVoicePitch());
        Settlement settlement = this.settlement();
        if (settlement != null && this.level() instanceof ServerLevel level) {
            this.trades++;
            if (this.trades % 3 == 0) {
                settlement.addProsperity(level, 1);
                if (this.customer instanceof ServerPlayer player) {
                    settlement.addReputation(player, 1);
                }
            }
        }
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }

    @Override
    public boolean isClientSide() {
        return this.level().isClientSide();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.customer == player && this.canTalkTo(player);
    }

    // --- Sounds and saving -----------------------------------------------------------------------------------------

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isTalking() ? SoundEvents.VILLAGER_TRADE : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    /** Everyone has a voice of their own. */
    @Override
    public float getVoicePitch() {
        RandomSource own = RandomSource.create(this.getName().getString().hashCode());
        return 0.75F + own.nextFloat() * 0.5F;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("profession", NpcProfession.CODEC, this.profession());
        output.store("personality", Personality.CODEC, this.personality);
        output.putInt("look", this.entityData.get(LOOK));
        output.storeNullable("village", UUIDUtil.CODEC, this.village);
        output.storeNullable("offers", MerchantOffers.CODEC, this.offers);
        output.putLong("stock_day", this.stockDay);
        output.putInt("stays", this.staysTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(PROFESSION, input.read("profession", NpcProfession.CODEC).orElse(NpcProfession.WANDERER).ordinal());
        this.entityData.set(LOOK, input.getIntOr("look", 0));
        this.personality = input.read("personality", Personality.CODEC).orElse(Personality.CHEERFUL);
        this.village = input.read("village", UUIDUtil.CODEC).orElse(null);
        this.offers = input.read("offers", MerchantOffers.CODEC).orElse(null);
        this.stockDay = input.getLongOr("stock_day", -1L);
        this.staysTicks = input.getIntOr("stays", TRAVELER_STAYS_TICKS);
    }
}
