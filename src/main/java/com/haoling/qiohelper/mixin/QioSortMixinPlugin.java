package com.haoling.qiohelper.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** QIOItemViewerContainer.ListSortType に enum 定数 CREATIVE_TAB を後付けする。 */
public class QioSortMixinPlugin implements IMixinConfigPlugin {
    private static final String FIELD = "CREATIVE_TAB";
    private static final String HOOKS = "com/haoling/qiohelper/SortHooks";
    private static final String LANG = "Lmekanism/api/text/ILangEntry;";
    private static final String CTOR_DESC = "(Ljava/lang/String;I" + LANG + LANG + "ZLjava/util/Comparator;)V";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // GITHUB_MODS 経由でサーバーにも jar が入るため、専用サーバーでは何もしない（判定できない場合は適用する）
        try {
            return net.neoforged.fml.loading.FMLEnvironment.dist != net.neoforged.api.distmarker.Dist.DEDICATED_SERVER;
        } catch (Throwable t) {
            return true;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode cn, String mixinClassName, IMixinInfo mixinInfo) {
        if (!cn.name.endsWith("$ListSortType")) {
            return;
        }
        for (FieldNode f : cn.fields) {
            if (FIELD.equals(f.name)) {
                return; // 適用済み
            }
        }
        String selfDesc = Type.getObjectType(cn.name).getDescriptor();
        List<FieldNode> constants = new ArrayList<>();
        for (FieldNode f : cn.fields) {
            if ((f.access & Opcodes.ACC_ENUM) != 0) {
                constants.add(f);
            }
        }
        int ordinal = constants.size();

        // 1. フィールド追加
        FieldNode added = new FieldNode(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL | Opcodes.ACC_ENUM, FIELD, selfDesc, null, null);
        // $VALUES より前に置く必要は無いが、見た目のため定数群の直後に入れる
        cn.fields.add(cn.fields.indexOf(constants.get(constants.size() - 1)) + 1, added);

        // 2. <clinit> で $values() を呼ぶ直前に生成コードを差し込む
        MethodNode clinit = null;
        MethodNode valuesMethod = null;
        for (MethodNode m : cn.methods) {
            if ("<clinit>".equals(m.name)) {
                clinit = m;
            } else if ("$values".equals(m.name)) {
                valuesMethod = m;
            }
        }
        if (clinit == null || valuesMethod == null) {
            throw new IllegalStateException("ListSortType の構造が想定と違います（<clinit> か $values が無い）");
        }
        AbstractInsnNode anchor = null;
        for (AbstractInsnNode insn : clinit.instructions) {
            if (insn instanceof MethodInsnNode mi && mi.getOpcode() == Opcodes.INVOKESTATIC && "$values".equals(mi.name) && mi.owner.equals(cn.name)) {
                anchor = insn;
                break;
            }
        }
        if (anchor == null) {
            throw new IllegalStateException("ListSortType.<clinit> に $values 呼び出しが見つかりません");
        }
        InsnList create = new InsnList();
        create.add(new TypeInsnNode(Opcodes.NEW, cn.name));
        create.add(new InsnNode(Opcodes.DUP));
        create.add(new LdcInsnNode(FIELD));
        create.add(new IntInsnNode(Opcodes.BIPUSH, ordinal));
        create.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "name", "()" + LANG, false));
        create.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "tooltip", "()" + LANG, false));
        create.add(new InsnNode(Opcodes.ICONST_0)); // usesCount = false
        create.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "comparator", "()Ljava/util/Comparator;", false));
        create.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, cn.name, "<init>", CTOR_DESC, false));
        create.add(new FieldInsnNode(Opcodes.PUTSTATIC, cn.name, FIELD, selfDesc));
        clinit.instructions.insertBefore(anchor, create);
        clinit.maxStack = Math.max(clinit.maxStack, 9);

        // 3. $values() を作り直して全定数を配列に入れる
        List<FieldNode> all = new ArrayList<>(constants);
        all.add(added);
        InsnList body = new InsnList();
        body.add(new IntInsnNode(Opcodes.BIPUSH, all.size()));
        body.add(new TypeInsnNode(Opcodes.ANEWARRAY, cn.name));
        for (int i = 0; i < all.size(); i++) {
            body.add(new InsnNode(Opcodes.DUP));
            body.add(new IntInsnNode(Opcodes.BIPUSH, i));
            body.add(new FieldInsnNode(Opcodes.GETSTATIC, cn.name, all.get(i).name, selfDesc));
            body.add(new InsnNode(Opcodes.AASTORE));
        }
        body.add(new InsnNode(Opcodes.ARETURN));
        valuesMethod.instructions = body;
        valuesMethod.tryCatchBlocks.clear();
        valuesMethod.localVariables = null;
        valuesMethod.maxStack = 4;
        valuesMethod.maxLocals = 0;
    }
}
