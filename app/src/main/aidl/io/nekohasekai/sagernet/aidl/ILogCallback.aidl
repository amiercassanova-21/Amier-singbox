package io.nekohasekai.sagernet.aidl;

oneway interface ILogCallback {
    void onLogs(boolean reset, in int[] levels, in String[] messages);
}
