package io.nekohasekai.sagernet.aidl;

import io.nekohasekai.sagernet.aidl.ILogCallback;
import io.nekohasekai.sagernet.aidl.ISagerNetServiceCallback;
import io.nekohasekai.sagernet.aidl.SpeedTestData;

interface ISagerNetService {
  int getState();
  String getProfileName();

  void registerCallback(in ISagerNetServiceCallback cb, int id);
  oneway void unregisterCallback(in ISagerNetServiceCallback cb);
  oneway void resetTraffic(in long[] profileIds);

  int urlTest();
  String detectIP();

  oneway void startSpeedTest(long runId, int durationMillis, int connections, int serverMode, String serverValue, int finalResult);
  oneway void stopSpeedTest(long runId);
  SpeedTestData speedTestStatus();

  String activeProxyListeners();
  boolean isNetworkSharingConfigurable();
  boolean setNetworkSharingEnabled(boolean enabled);

  void registerLogCallback(in ILogCallback cb);
  oneway void unregisterLogCallback(in ILogCallback cb);
  oneway void clearLogs();
}
