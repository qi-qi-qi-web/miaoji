package edu.nxu.miaoji.entity;

/**
 * 档案字段枚举的单一中文取值来源，与 docs/database/schema.sql 的 CHECK 一致。
 */
public final class CatEnums {

    private CatEnums() {
    }

    public enum Gender {
        MALE("公"), FEMALE("母"), UNKNOWN("未知");
        private final String label;

        Gender(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        public static Gender fromLabel(String value) {
            if (value == null) {
                return null;
            }
            String candidate = value.trim();
            for (Gender item : values()) {
                if (item.label.equals(candidate)) {
                    return item;
                }
            }
            return null;
        }
    }

    public enum Friendliness {
        CLOSE("亲人"), APPROACHABLE("可接近"), CAUTIOUS("警惕"), FEARFUL("怕人"), UNKNOWN("未知");
        private final String label;

        Friendliness(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        public static Friendliness fromLabel(String value) {
            if (value == null) {
                return null;
            }
            String candidate = value.trim();
            for (Friendliness item : values()) {
                if (item.label.equals(candidate)) {
                    return item;
                }
            }
            return null;
        }
    }

    public enum HealthStatus {
        HEALTHY("健康"), OBSERVE("需观察"), TREATMENT("治疗中"), UNKNOWN("未知");
        private final String label;

        HealthStatus(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        public static HealthStatus fromLabel(String value) {
            if (value == null) {
                return null;
            }
            String candidate = value.trim();
            for (HealthStatus item : values()) {
                if (item.label.equals(candidate)) {
                    return item;
                }
            }
            return null;
        }
    }

    public enum LifeStatus {
        ON_CAMPUS("在校"), GRADUATED("毕业"), SUSPENDED("休学"), STAR("喵星");
        private final String label;

        LifeStatus(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        public static LifeStatus fromLabel(String value) {
            if (value == null) {
                return null;
            }
            String candidate = value.trim();
            for (LifeStatus item : values()) {
                if (item.label.equals(candidate)) {
                    return item;
                }
            }
            return null;
        }
    }
}
