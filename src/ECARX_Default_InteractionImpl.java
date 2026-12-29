import android.content.Context;
import android.util.Log;

/**
 * DCY11 通道链 9.1 移植 · ECARX 默认层（四层第 3 层）。
 * 源自 4.3 ECARX_Default_InteractionImpl，逐字平移：
 *  - getUUID：XDSN 截位（[0,7)+[10,11)+[17,24)）
 *  - 10006 IS_NEED_SHOW_TIME = false
 *  - 15111 GET_EXTENAL_CUSTOM_ID = "C04010001348"（会被 LG_DCY11 覆盖）
 */
public class ECARX_Default_InteractionImpl extends JILI_AndroidO_InteractionImpl {
    private static final String TAG = "ECARX_Default_91";

    public ECARX_Default_InteractionImpl(Context context) {
        super(context);
    }

    @Override
    protected String getUUID() {
        try {
            String xdsn = super.getUUID();
            Log.d(TAG, "xdsn=" + xdsn);
            if (xdsn == null || xdsn.length() < 24) {
                return null;
            }
            return xdsn.substring(0, 7) + xdsn.substring(10, 11) + xdsn.substring(17, 24);
        } catch (Throwable t) {
            Log.w(TAG, "getUUID failed", t);
            return null;
        }
    }

    @Override
    public boolean getBooleanValue(int i) {
        if (i == 10006 /* IS_NEED_SHOW_TIME */) {
            return false;
        }
        return super.getBooleanValue(i);
    }

    @Override
    public String getStringValue(int i) {
        if (i == 15111 /* GET_EXTENAL_CUSTOM_ID */) {
            return "C04010001348";
        }
        return super.getStringValue(i);
    }
}
