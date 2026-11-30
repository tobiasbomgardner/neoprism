package net.weirdninja9.neo_prism.util;

import net.minecraftforge.common.ForgeConfigSpec;

import javax.annotation.Nullable;
import java.util.Arrays;

public class ConfigUtils {
    private static int booleanConfigOptionsMadeSuccessfully = 0;
    private static int booleanConfigOptionsMadeUnSuccessfully = 0;
    private static int booleanConfigOptionCreationAttempts = 0;
    private static int floatAndDoubleConfigOptionsMadeSuccessfully = 0;
    private static int floatAndDoubleConfigOptionsMadeUnSuccessfully = 0;
    private static int floatAndDoubleConfigOptionCreationAttempts = 0;
    private static int intConfigOptionsMadeSuccessfully = 0;
    private static int intConfigOptionsMadeUnSuccessfully = 0;
    private static int intConfigOptionCreationAttempts = 0;
    private static int shortAndLongConfigOptionsMadeSuccessfully = 0;
    private static int shortAndLongConfigOptionsMadeUnSuccessfully = 0;
    private static int shortAndLongConfigOptionCreationAttempts = 0;
    private static int enumConfigOptionsMadeSuccessfully = 0;
    private static int enumConfigOptionsMadeUnSuccessfully = 0;
    private static int enumConfigOptionCreationAttempts = 0;

    public int getBooleanConfigOptionsMadeSuccessfully() {
        return booleanConfigOptionsMadeSuccessfully;
    }
    public int getBooleanConfigOptionsMadeUnSuccessfully() {
        return booleanConfigOptionsMadeUnSuccessfully;
    }
    public int getBooleanConfigOptionCreationAttempts() {
        return booleanConfigOptionCreationAttempts;
    }
    public int getDoubleConfigOptionsMadeSuccessfully() {
        return floatAndDoubleConfigOptionsMadeSuccessfully;
    }
    public int getDoubleConfigOptionsMadeUnSuccessfully() {
        return floatAndDoubleConfigOptionsMadeUnSuccessfully;
    }
    public int getDoubleConfigOptionCreationAttempts() {
        return floatAndDoubleConfigOptionCreationAttempts;
    }
    public int getIntConfigOptionsMadeSuccessfully() {
        return intConfigOptionsMadeSuccessfully;
    }
    public int getIntConfigOptionsMadeUnSuccessfully() {
        return intConfigOptionsMadeUnSuccessfully;
    }
    public int getIntConfigOptionCreationAttempts() {
        return intConfigOptionCreationAttempts;
    }
    public int getShortAndLongConfigOptionsMadeSuccessfully() {
        return shortAndLongConfigOptionsMadeSuccessfully;
    }
    public int getShortAndLongConfigOptionsMadeUnSuccessfully() {
        return shortAndLongConfigOptionsMadeUnSuccessfully;
    }
    public int getShortAndLongConfigOptionCreationAttempts() {
        return shortAndLongConfigOptionCreationAttempts;
    }
    public int getEnumConfigOptionsMadeSuccessfully() {
        return enumConfigOptionsMadeSuccessfully;
    }
    public int getEnumConfigOptionsMadeUnSuccessfully() {
        return enumConfigOptionsMadeUnSuccessfully;
    }
    public int getEnumConfigOptionCreationAttempts() {
        return enumConfigOptionCreationAttempts;
    }

    private static boolean isStringNull(@Nullable String aPossiblyNullString) {
        return aPossiblyNullString == null || aPossiblyNullString.isEmpty();
    }
    private static <T> boolean isNull(@Nullable T aPossiblyNullSomething) {
        return aPossiblyNullSomething == null;
    }
    private static boolean isBuilderNull(@Nullable final ForgeConfigSpec.Builder aPossiblyNullBuilder) {
        return isNull(aPossiblyNullBuilder);
    }
    private static boolean isACommentNull(@Nullable String... commentsWithAPossiblyNullComment) {
        if (commentsWithAPossiblyNullComment != null) {
            return Arrays.stream(commentsWithAPossiblyNullComment).anyMatch(String::isEmpty);
        } else {
            return true;
        }
    }

    public static ForgeConfigSpec.BooleanValue booleanConfigOption(final ForgeConfigSpec.Builder builder, @Nullable String translationKey, String optionName, boolean defaultValue, String... comments) throws ConfigException {
        booleanConfigOptionCreationAttempts++;
        if (isBuilderNull(builder)) {
            booleanConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("builder is NULL: '" + null + "'.");
        }

        if (isStringNull(optionName)) {
            booleanConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("optionName is NULL: '" + optionName + "'.");
        }

        boolean canCheckComments = comments.length != 0;
        if (canCheckComments) {
            if (isACommentNull(comments)) {
                booleanConfigOptionsMadeUnSuccessfully++;
                throw new ConfigException("A comment is NULL.");
            }
        }
        booleanConfigOptionsMadeSuccessfully++;
        if (isStringNull(translationKey)) {
            return builder.comment(comments).define(optionName, defaultValue);
        } else {
            return builder.comment(comments).translation(translationKey).define(optionName, defaultValue);
        }
    }
    public static ForgeConfigSpec.DoubleValue doubleConfigOption(final ForgeConfigSpec.Builder builder, @Nullable String translationKey, String optionName, double defaultValue, double minValue, double maxValue, String... comments) throws ConfigException {
        floatAndDoubleConfigOptionCreationAttempts++;
        if (isBuilderNull(builder)) {
            floatAndDoubleConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("builder is NULL: '" + null + "'.");
        }

        if (isStringNull(optionName)) {
            floatAndDoubleConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("optionName is NULL: '" + optionName + "'.");
        }

        boolean canCheckComments = comments.length != 0;
        if (canCheckComments) {
            if (isACommentNull(comments)) {
                floatAndDoubleConfigOptionsMadeUnSuccessfully++;
                throw new ConfigException("A comment is NULL.");
            }
        }

        floatAndDoubleConfigOptionsMadeSuccessfully++;
        if (isStringNull(translationKey)) {
            return builder.comment(comments).defineInRange(optionName, defaultValue, minValue, maxValue);
        } else {
            return builder.comment(comments).translation(translationKey).defineInRange(optionName, defaultValue, minValue, maxValue);
        }
    }
    public static ForgeConfigSpec.IntValue intConfigOption(final ForgeConfigSpec.Builder builder, @Nullable String translationKey, String optionName, int defaultValue, int minValue, int maxValue, String... comments) throws ConfigException {
        intConfigOptionCreationAttempts++;
        if (isBuilderNull(builder)) {
            intConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("builder is NULL: '" + null + "'.");
        }

        if (isStringNull(optionName)) {
            intConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("optionName is NULL: '" + optionName + "'.");
        }

        boolean canCheckComments = comments.length != 0;
        if (canCheckComments) {
            if (isACommentNull(comments)) {
                intConfigOptionsMadeUnSuccessfully++;
                throw new ConfigException("A comment is NULL.");
            }
        }

        intConfigOptionsMadeSuccessfully++;
        if (isStringNull(translationKey)) {
            return builder.comment(comments).defineInRange(optionName, defaultValue, minValue, maxValue);
        } else {
            return builder.comment(comments).translation(translationKey).defineInRange(optionName, defaultValue, minValue, maxValue);
        }
    }
    public static ForgeConfigSpec.LongValue longConfigOption(final ForgeConfigSpec.Builder builder, @Nullable String translationKey, String optionName, long defaultValue, long minValue, long maxValue, String... comments) throws ConfigException {
        shortAndLongConfigOptionCreationAttempts++;
        if (isBuilderNull(builder)) {
            shortAndLongConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("builder is NULL: '" + null + "'.");
        }

        if (isStringNull(optionName)) {
            shortAndLongConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("optionName is NULL: '" + optionName + "'.");
        }

        boolean canCheckComments = comments.length != 0;
        if (canCheckComments) {
            if (isACommentNull(comments)) {
                shortAndLongConfigOptionsMadeUnSuccessfully++;
                throw new ConfigException("A comment is NULL.");
            }
        }

        shortAndLongConfigOptionsMadeSuccessfully++;
        if (isStringNull(translationKey)) {
            return builder.comment(comments).defineInRange(optionName, defaultValue, minValue, maxValue);
        } else {
            return builder.comment(comments).translation(translationKey).defineInRange(optionName, defaultValue, minValue, maxValue);
        }
    }
    public static <V extends Enum<V>> ForgeConfigSpec.EnumValue<V> simpleEnumConfigOption(final ForgeConfigSpec.Builder builder, @Nullable String translationKey, String optionName, V defaultValue, String... comments) throws ConfigException {
        enumConfigOptionCreationAttempts++;
        if (isBuilderNull(builder)) {
            enumConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("builder is NULL: '" + null + "'.");
        }
        if (isStringNull(optionName)) {
            enumConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("optionName is NULL: '" + optionName + "'.");
        }
        boolean canCheckComments = comments.length != 0;
        if (canCheckComments) {
            if (isACommentNull(comments)) {
                enumConfigOptionsMadeUnSuccessfully++;
                throw new ConfigException("A comment is NULL.");
            }
        }
        enumConfigOptionsMadeSuccessfully++;
        if (isStringNull(translationKey)) {
            return builder.comment(comments).defineEnum(optionName, defaultValue);
        } else {
            return builder.comment(comments).translation(translationKey).defineEnum(optionName, defaultValue);
        }
    }
    public static <T> ForgeConfigSpec.ConfigValue<T> configValueOption(final ForgeConfigSpec.Builder builder, @Nullable String translationKey, String optionName, T defaultValue, String... comments) throws ConfigException {
        booleanConfigOptionCreationAttempts++;
        if (isBuilderNull(builder)) {
            booleanConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("builder is NULL: '" + null + "'.");
        }
        if (isStringNull(optionName)) {
            booleanConfigOptionsMadeUnSuccessfully++;
            throw new ConfigException("optionName is NULL: '" + optionName + "'.");
        }
        boolean canCheckComments = comments.length != 0;
        if (canCheckComments) {
            if (isACommentNull(comments)) {
                booleanConfigOptionsMadeUnSuccessfully++;
                throw new ConfigException("A comment is NULL.");
            }
        }
        booleanConfigOptionsMadeSuccessfully++;
        if (isStringNull(translationKey)) {
            return builder.comment(comments).define(optionName, defaultValue);
        } else {
            return builder.comment(comments).translation(translationKey).define(optionName, defaultValue);
        }
    }
}