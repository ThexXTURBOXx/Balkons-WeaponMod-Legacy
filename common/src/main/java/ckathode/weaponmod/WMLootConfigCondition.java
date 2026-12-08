package ckathode.weaponmod;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record WMLootConfigCondition(List<String> weapons) implements LootItemCondition {

    public static final String ID = "loot_config_condition";
    public static final MapCodec<WMLootConfigCondition> CODEC =
            RecordCodecBuilder.mapCodec((instance) ->
                    instance.group(Codec.STRING.listOf().fieldOf("weapons").forGetter(WMLootConfigCondition::weapons)).apply(instance, WMLootConfigCondition::new));

    @Override
    public boolean test(LootContext lootContext) {
        return WeaponModConfig.get().enableLootTables &&
               weapons.stream().allMatch(cfg -> WeaponModConfig.get().isEnabled(cfg));
    }

    @NotNull
    @Override
    public MapCodec<? extends LootItemCondition> codec() {
        return CODEC;
    }

    @Override
    public @Nullable Boolean constantValue(@NonNull ConstantConditionEvaluationContext context) {
        return null;
    }

    @Override
    public void validate(@NonNull ValidationContext context) {
    }

    public static LootItemCondition.Builder of(String... weapons) {
        List<String> list = new ArrayList<>(weapons.length);
        Collections.addAll(list, weapons);
        return () -> new WMLootConfigCondition(list);
    }

}
