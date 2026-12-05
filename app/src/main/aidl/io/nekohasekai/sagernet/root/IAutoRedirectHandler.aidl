package io.nekohasekai.sagernet.root;

import android.os.ParcelFileDescriptor;

interface IAutoRedirectHandler {
    oneway void writeLog(int level, String message);
    ParcelFileDescriptor getJudgeFlow();
    ParcelFileDescriptor getRedirectListener();
    ParcelFileDescriptor getRouteAddressSet();
}
