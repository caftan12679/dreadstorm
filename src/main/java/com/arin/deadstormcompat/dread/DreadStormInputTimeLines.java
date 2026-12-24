package com.arin.deadstormcompat.dread;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import mods.flammpfeil.slashblade.util.InputCommand;
import net.minecraft.resources.ResourceLocation;
import net.mrqx.sbr_core.utils.InputStream;

import java.util.EnumSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.function.Function;

/**
 * @see sbr_core 的 InputStream#checkTimeLineInput
 */
public final class DreadStormInputTimeLines {
    public static final Map<LinkedList<InputStream.TimeLineKeyInput>, ResourceLocation> INPUTS = new Object2ObjectLinkedOpenHashMap<>();
    public static final Map<LinkedList<InputStream.TimeLineKeyInput>, ResourceLocation> PRE_INPUTS = new Object2ObjectLinkedOpenHashMap<>();
    
    public static final LinkedList<InputStream.TimeLineKeyInput> RAPID_SLASH_INPUT_TIME_LINE = new LinkedList<>();
    public static final LinkedList<InputStream.TimeLineKeyInput> UPPER_SLASH_INPUT_TIME_LINE = new LinkedList<>();
    public static final LinkedList<InputStream.TimeLineKeyInput> AERIAL_CLEAVE_INPUT_TIME_LINE = new LinkedList<>();
    public static final LinkedList<InputStream.TimeLineKeyInput> VOID_SLASH_INPUT_TIME_LINE = new LinkedList<>();
    public static final LinkedList<InputStream.TimeLineKeyInput> NO_SHADOW_INPUT_TIME_LINE = new LinkedList<>();
    
    private static final Map<LinkedList<InputStream.TimeLineKeyInput>, LinkedList<InputStream.TimeLineKeyInput>> CACHED_PRE_INPUT_TIME_LINE = new Object2ObjectLinkedOpenHashMap<>();
    
    public static final InputStream.TimeLineKeyInput PRE_CLICK_INPUT_KEY = new InputStream.TimeLineKeyInput(4, -2, InputCommand.R_DOWN, EnumSet.noneOf(InputCommand.class), null);
    
    public static final Function<LinkedList<InputStream.TimeLineKeyInput>, LinkedList<InputStream.TimeLineKeyInput>> PRE_INPUT_TIME_LINE_CONVERTER = original -> {
        LinkedList<InputStream.TimeLineKeyInput> preInputTimeLine = new LinkedList<>(original);
        preInputTimeLine.addFirst(PRE_CLICK_INPUT_KEY);
        CACHED_PRE_INPUT_TIME_LINE.put(original, preInputTimeLine);
        return preInputTimeLine;
    };
    
    // 注意 1：ON_GROUND / ON_AIR 不能写在这里。InputStream 记录的 commands 是客户端上传的
    // 原始按键集合，不含这两个运行时标记（只在 IInputState#getCommands(LivingEntity) 里追加），
    // 写了会导致 containsAll 永远失败。地面/空中改为在 DreadStormComboCommands 里判断。
    //
    // 注意 2：sbr_core 1.4.1（1.20.1）的 checkTimeLineInput 不会跳过 type 为 null 的条目，
    // 它直接执行 key.type.equals(null)，而 InputType 是枚举，恒返回 false。
    // 因此这里所有 type 都必须显式写 START（按下），不能传 null。
    // （sbr_core 1.7.0/1.21.1 有 ifnull 跳过分支，所以那边的源码里可以写 null。）
    static {
        RAPID_SLASH_INPUT_TIME_LINE.add(new InputStream.TimeLineKeyInput(4, -2,
            InputCommand.FORWARD, EnumSet.noneOf(InputCommand.class), InputStream.InputType.START));
        
        UPPER_SLASH_INPUT_TIME_LINE.add(new InputStream.TimeLineKeyInput(4, -2,
            InputCommand.BACK, EnumSet.noneOf(InputCommand.class), InputStream.InputType.START));
        
        AERIAL_CLEAVE_INPUT_TIME_LINE.add(new InputStream.TimeLineKeyInput(4, -2,
            InputCommand.BACK, EnumSet.noneOf(InputCommand.class), InputStream.InputType.START));
        
        VOID_SLASH_INPUT_TIME_LINE.add(new InputStream.TimeLineKeyInput(5, -2,
            InputCommand.FORWARD, EnumSet.noneOf(InputCommand.class), InputStream.InputType.START));
        VOID_SLASH_INPUT_TIME_LINE.add(new InputStream.TimeLineKeyInput(7, -2,
            InputCommand.BACK, EnumSet.noneOf(InputCommand.class), InputStream.InputType.START));
        
        NO_SHADOW_INPUT_TIME_LINE.add(new InputStream.TimeLineKeyInput(5, -2,
            InputCommand.FORWARD, EnumSet.noneOf(InputCommand.class), InputStream.InputType.START));
        NO_SHADOW_INPUT_TIME_LINE.add(new InputStream.TimeLineKeyInput(7, -2,
            InputCommand.BACK, EnumSet.noneOf(InputCommand.class), InputStream.InputType.START));
        
        INPUTS.put(VOID_SLASH_INPUT_TIME_LINE, DreadStormComboStateRegistry.VOID_SLASH.getId());
        INPUTS.put(NO_SHADOW_INPUT_TIME_LINE, DreadStormComboStateRegistry.NO_SHADOW.getId());
        INPUTS.put(UPPER_SLASH_INPUT_TIME_LINE, DreadStormComboStateRegistry.UPPER_SLASH.getId());
        INPUTS.put(RAPID_SLASH_INPUT_TIME_LINE, DreadStormComboStateRegistry.RAPID_SLASH.getId());
        
        INPUTS.put(AERIAL_CLEAVE_INPUT_TIME_LINE, DreadStormComboStateRegistry.AERIAL_CLEAVE.getId());
        
        INPUTS.forEach((timeLine, id) ->
            PRE_INPUTS.put(getPreInputTimeLine(timeLine), id));
    }
    
    public static LinkedList<InputStream.TimeLineKeyInput> getPreInputTimeLine(LinkedList<InputStream.TimeLineKeyInput> original) {
        return CACHED_PRE_INPUT_TIME_LINE.getOrDefault(original, PRE_INPUT_TIME_LINE_CONVERTER.apply(original));
    }
}
