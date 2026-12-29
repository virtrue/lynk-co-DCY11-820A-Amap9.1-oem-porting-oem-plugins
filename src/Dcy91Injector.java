import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * DCY11 通道链 9.1 移植 · 运行时注入器。
 *
 * 时序约束（方案 v2 §3）：MapApplication.initAfterCheckSign 是异步的（签名校验
 * 回调后才执行 uo init，经 kh→lh→mh 安装业务通道），固定延迟会与 lh 的安装
 * 竞争。因此用轮询：
 *   门槛 1：ECARX SDK 类存在（车机）——手机上直接放弃，行为=现状（sj 兜底通道）
 *   门槛 2：uo 已装的业务通道不再是 vo 占位（说明 lh.a() 已完成）
 *   动作：uo.c().a(new LG_DCY11_InteractionImpl(ctx)); inst.startup();
 *         （uo.startup() 有 mIsStartup 一次性门，必须自调）
 *
 * 全部异常吞掉并停止轮询，任何失败都退回官方行为，不影响宿主。
 */
public final class Dcy91Injector implements Runnable {
    private static final String TAG = "Dcy91Injector";
    private static final String GEELY_PKG_PREFIX =
            "com.autonavi.amapauto.business.factory.preassemble.geely.";
    private static final int FIRST_DELAY_MS = 3000;
    private static final int POLL_MS = 1000;
    private static final int MAX_TRIES = 120; /* ~2 分钟 */

    private final Context ctx;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int tries = 0;

    private Dcy91Injector(Context ctx) {
        this.ctx = ctx;
    }

    public static void start(Context context) {
        try {
            Dcy91Injector injector =
                    new Dcy91Injector(context != null ? context.getApplicationContext() : null);
            injector.handler.postDelayed(injector, FIRST_DELAY_MS);
            Log.i(TAG, "injector scheduled (+" + FIRST_DELAY_MS + "ms)");
        } catch (Throwable t) {
            Log.e(TAG, "start failed", t);
        }
    }

    @Override
    public void run() {
        boolean done = false;
        try {
            done = step();
        } catch (Throwable t) {
            Log.w(TAG, "inject attempt " + this.tries + " failed", t);
        }
        if (done) {
            return;
        }
        this.tries++;
        if (this.tries < MAX_TRIES) {
            this.handler.postDelayed(this, POLL_MS);
        } else {
            Log.e(TAG, "give up after " + this.tries + " tries");
        }
    }

    private boolean step() {
        /* 门槛 1：ECARX SDK 存在性（车机判定）。手机上缺失 → 静默停用。 */
        try {
            Class.forName("com.ecarx.sdk.device.DeviceAPI");
        } catch (Throwable t) {
            Log.i(TAG, "ECARX SDK absent — DCY11 channel disabled (non-car device)");
            return true;
        }

        /* 门槛 2：业务通道已安装（不再是 vo 占位）。 */
        cp current;
        try {
            current = uo.c().a();
        } catch (Throwable t) {
            Log.w(TAG, "ChannelManager not ready", t);
            return false;
        }
        if (current == null) {
            return false;
        }
        String currentClass = current.getClass().getName();
        if ("vo".equals(currentClass)) {
            return false; /* initAfterCheckSign 尚未跑完，继续等 */
        }
        if (currentClass.startsWith(GEELY_PKG_PREFIX)
                || "LG_DCY11_InteractionImpl".equals(currentClass)) {
            Log.i(TAG, "geely channel already installed: " + currentClass);
            return true; /* 进程内重复注入防护 */
        }

        /* 替换 + 自调 startup。 */
        LG_DCY11_InteractionImpl inst = new LG_DCY11_InteractionImpl(this.ctx);
        uo.c().a(inst);
        boolean ok = inst.startup();
        if (ok) {
            try { Map6Volume.start(this.ctx); }
            catch (RuntimeException | LinkageError e) { Log.w("DCYMap6", "unavailable"); }
        }
        Log.i(TAG, "DCY11 channel installed=" + ok + " (replaced " + currentClass + ")");
        return true;
    }
}
