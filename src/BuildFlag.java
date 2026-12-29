/**
 * DCY11 原厂启动器 A 版构建开关。
 * javac 会内联 static final boolean。
 * 本版本启用透明状态栏及上下避让。
 * 顶部留出 64，底部留出 152。
 * 该行为还需要宿主窗口和适配配置配合。
 * 此仓库只校验 A 版构建。
 * 修改常量后应重新验证界面和触控区域。
 */
public final class BuildFlag {

    public static final boolean STATUS_BAR_IMMERSIVE = true;

    private BuildFlag() {
    }
}
