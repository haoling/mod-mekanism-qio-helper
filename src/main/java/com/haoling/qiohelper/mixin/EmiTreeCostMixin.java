package com.haoling.qiohelper.mixin;

import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Mekanism の EMI 連携は、エネルギー・液体・ケミカルを持てる全アイテムを「中身まで一致しないと別物」と比較する。
 * そのため、レシピツリーが要求する空のエネルギータブレットに対し、充電済みのタブレットが手持ちとして数えられない。
 * レシピツリーの手持ち・余りの照合（TreeCost）だけ、Mekanism のアイテムを中身無視で比較する。
 * EMI の一覧やクラフト転送など、ほかの比較は変えない。
 */
@Pseudo
@Mixin(targets = "dev.emi.emi.bom.TreeCost", remap = false)
public abstract class EmiTreeCostMixin {
    /** DEFAULT_COMPARISON とは別インスタンス（DEFAULT のままだと、アイテム既定の Mekanism の比較に解決される）。 */
    private static final Comparison QIOHELPER_LENIENT = Comparison.of((a, b) -> true);

    private static EmiStack qiohelper$lenient(EmiStack stack) {
        if (stack == null || stack.isEmpty()) {
            return stack;
        }
        ItemStack item = stack.getItemStack();
        if (item.isEmpty() || !BuiltInRegistries.ITEM.getKey(item.getItem()).getNamespace().startsWith("mekanism")) {
            return stack;
        }
        // 呼び出し元の EmiStack（レシピの定義）を書き換えないよう、複製に付ける
        return stack.copy().comparison(c -> QIOHELPER_LENIENT);
    }

    @ModifyVariable(method = "getRemainder", at = @At("HEAD"), argsOnly = true, require = 0)
    private EmiStack qiohelper$getRemainder(EmiStack stack) {
        return qiohelper$lenient(stack);
    }

    @ModifyVariable(method = "getChancedRemainder", at = @At("HEAD"), argsOnly = true, require = 0)
    private EmiStack qiohelper$getChancedRemainder(EmiStack stack) {
        return qiohelper$lenient(stack);
    }

    @ModifyVariable(method = "addRemainder", at = @At("HEAD"), argsOnly = true, require = 0)
    private EmiStack qiohelper$addRemainder(EmiStack stack) {
        return qiohelper$lenient(stack);
    }

    /** 手持ちの複製（calculateProgress の最初のループ）を中身無視にする。 */
    @Redirect(method = "calculateProgress", at = @At(value = "INVOKE", target = "Ldev/emi/emi/api/stack/EmiStack;copy()Ldev/emi/emi/api/stack/EmiStack;"), require = 0)
    private EmiStack qiohelper$inventoryCopy(EmiStack stack) {
        return qiohelper$lenient(stack.copy());
    }
}
