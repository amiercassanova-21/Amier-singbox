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

  // SystemClock.elapsedRealtime() saat tersambung, 0 bila belum.
  long getConnectedSince();
  // Jeda di WiFi sedang berlaku: internet langsung, tanpa akun.
  boolean isWifiPaused();
  // WiFi ini memblokir DNS pilihan, jadi DNS WiFi yang dipakai. Menunggu jawaban DNS, paling lama 6 detik.
  boolean isChosenDnsBlocked();
  // Hasil tes manual, supaya riwayat ping yang sedang berjalan tidak menimpanya.
  oneway void recordPings(in long[] profileIds, in int[] pings);
  int connectionCount();
  // JSON; lihat BoxInstance.Connections di libcore.
  String connections(boolean closed);
  // Id dipisah koma; kosong = semua.
  oneway void closeConnections(String ids);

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
