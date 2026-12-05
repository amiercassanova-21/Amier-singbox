package io.nekohasekai.sagernet.fmt.shadowsocks;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;
import moe.matsuri.nb4a.utils.JavaUtil;

public class ShadowsocksBean extends AbstractBean {

    public String method;
    public String password;
    public String plugin;

    public Boolean sUoT;

    public Boolean enableMux;
    public Boolean muxPadding;
    public Integer muxType;
    public Integer muxConcurrency;  // max_streams
    public Integer muxMode;         // 0: max_streams, 1: connections
    public Integer muxMaxConnections;
    public Integer muxMinStreams;
    public Boolean muxBrutal;
    public Integer muxBrutalUpMbps;
    public Integer muxBrutalDownMbps;

    // v6 (Xray-core Transport & TLS/REALITY parity with v2rayNG)
    public String type;
    public String headerType;
    public String host;
    public String path;
    public String xhttpMode;
    public String xhttpExtra;
    public Integer kcpMtu;
    public Integer kcpTti;
    public String grpcMode;
    public String xdriveService;
    public String xdriveSecrets;
    public String xdriveExtra;
    public String finalMask;
    public String security;
    public String sni;
    public String alpn;
    public String utlsFingerprint;
    public Boolean allowInsecure;
    public String echConfig;
    public String verifyPeerCertByName;
    public String certificateSha256;
    public String realityPubKey;
    public String realityShortId;
    public String realitySpiderX;
    public String mldsa65Verify;
    // v7 (Per-profile Xray Fragment/Noise)
    public Boolean tlsFragment;
    public String xrayFragmentPackets;
    public String xrayFragmentLength;
    public String xrayFragmentInterval;
    public String xrayFragmentMaxSplit;

    @Override
    public void initializeDefaultValues() {
        super.initializeDefaultValues();

        if (JavaUtil.isNullOrBlank(method)) method = "aes-256-gcm";
        if (method == null) method = "";
        if (password == null) password = "";
        if (plugin == null) plugin = "";
        if (sUoT == null) sUoT = false;

        if (enableMux == null) enableMux = false;
        if (muxPadding == null) muxPadding = false;
        if (muxType == null) muxType = 0;
        if (muxConcurrency == null) muxConcurrency = 8;
        if (muxMode == null) muxMode = 0;
        if (muxMaxConnections == null) muxMaxConnections = 4;
        if (muxMinStreams == null) muxMinStreams = 4;
        if (muxBrutal == null) muxBrutal = false;
        if (muxBrutalUpMbps == null) muxBrutalUpMbps = 100;
        if (muxBrutalDownMbps == null) muxBrutalDownMbps = 100;

        if (JavaUtil.isNullOrBlank(type)) type = "tcp";
        if (headerType == null) headerType = "";
        if (host == null) host = "";
        if (path == null) path = "";
        if (xhttpMode == null) xhttpMode = "";
        if (xhttpExtra == null) xhttpExtra = "";
        if (kcpMtu == null) kcpMtu = 0;
        if (kcpTti == null) kcpTti = 0;
        if (grpcMode == null) grpcMode = "";
        if (xdriveService == null) xdriveService = "";
        if (xdriveSecrets == null) xdriveSecrets = "";
        if (xdriveExtra == null) xdriveExtra = "";
        if (finalMask == null) finalMask = "";
        if (JavaUtil.isNullOrBlank(security)) security = "none";
        if (sni == null) sni = "";
        if (alpn == null) alpn = "";
        if (utlsFingerprint == null) utlsFingerprint = "";
        if (allowInsecure == null) allowInsecure = false;
        if (echConfig == null) echConfig = "";
        if (verifyPeerCertByName == null) verifyPeerCertByName = "";
        if (certificateSha256 == null) certificateSha256 = "";
        if (realityPubKey == null) realityPubKey = "";
        if (realityShortId == null) realityShortId = "";
        if (realitySpiderX == null) realitySpiderX = "";
        if (mldsa65Verify == null) mldsa65Verify = "";
        if (tlsFragment == null) tlsFragment = false;
        if (JavaUtil.isNullOrBlank(xrayFragmentPackets)) xrayFragmentPackets = "tlshello";
        if (JavaUtil.isNullOrBlank(xrayFragmentLength)) xrayFragmentLength = "50-100";
        if (JavaUtil.isNullOrBlank(xrayFragmentInterval)) xrayFragmentInterval = "10-20";
        if (JavaUtil.isNullOrBlank(xrayFragmentMaxSplit)) xrayFragmentMaxSplit = "10";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(7);
        super.serialize(output);
        output.writeString(method);
        output.writeString(password);
        output.writeString(plugin);
        output.writeBoolean(sUoT);
        // v3
        output.writeBoolean(enableMux);
        output.writeBoolean(muxPadding);
        output.writeInt(muxType);
        output.writeInt(muxConcurrency);
        // v4
        output.writeInt(muxMode);
        output.writeInt(muxMaxConnections);
        output.writeInt(muxMinStreams);
        // v5
        output.writeBoolean(muxBrutal);
        output.writeInt(muxBrutalUpMbps);
        output.writeInt(muxBrutalDownMbps);
        // v6
        output.writeString(type);
        output.writeString(headerType);
        output.writeString(host);
        output.writeString(path);
        output.writeString(xhttpMode);
        output.writeString(xhttpExtra);
        output.writeInt(kcpMtu != null ? kcpMtu : 0);
        output.writeInt(kcpTti != null ? kcpTti : 0);
        output.writeString(grpcMode);
        output.writeString(xdriveService);
        output.writeString(xdriveSecrets);
        output.writeString(xdriveExtra);
        output.writeString(finalMask);
        output.writeString(security);
        output.writeString(sni);
        output.writeString(alpn);
        output.writeString(utlsFingerprint);
        output.writeBoolean(allowInsecure != null && allowInsecure);
        output.writeString(echConfig);
        output.writeString(verifyPeerCertByName);
        output.writeString(certificateSha256);
        output.writeString(realityPubKey);
        output.writeString(realityShortId);
        output.writeString(realitySpiderX);
        output.writeString(mldsa65Verify);
        // v7
        output.writeBoolean(tlsFragment != null && tlsFragment);
        output.writeString(xrayFragmentPackets);
        output.writeString(xrayFragmentLength);
        output.writeString(xrayFragmentInterval);
        output.writeString(xrayFragmentMaxSplit);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        method = input.readString();
        password = input.readString();
        plugin = input.readString();
        sUoT = input.readBoolean();

        if (version >= 3) {
            enableMux = input.readBoolean();
            muxPadding = input.readBoolean();
            muxType = input.readInt();
            muxConcurrency = input.readInt();
        }
        // v4
        if (version >= 4) {
            muxMode = input.readInt();
            muxMaxConnections = input.readInt();
            muxMinStreams = input.readInt();
        }
        // v5
        if (version >= 5) {
            muxBrutal = input.readBoolean();
            muxBrutalUpMbps = input.readInt();
            muxBrutalDownMbps = input.readInt();
        }
        // v6
        if (version >= 6) {
            type = input.readString();
            headerType = input.readString();
            host = input.readString();
            path = input.readString();
            xhttpMode = input.readString();
            xhttpExtra = input.readString();
            kcpMtu = input.readInt();
            kcpTti = input.readInt();
            grpcMode = input.readString();
            xdriveService = input.readString();
            xdriveSecrets = input.readString();
            xdriveExtra = input.readString();
            finalMask = input.readString();
            security = input.readString();
            sni = input.readString();
            alpn = input.readString();
            utlsFingerprint = input.readString();
            allowInsecure = input.readBoolean();
            echConfig = input.readString();
            verifyPeerCertByName = input.readString();
            certificateSha256 = input.readString();
            realityPubKey = input.readString();
            realityShortId = input.readString();
            realitySpiderX = input.readString();
            mldsa65Verify = input.readString();
        }
        // v7
        if (version >= 7) {
            tlsFragment = input.readBoolean();
            xrayFragmentPackets = input.readString();
            xrayFragmentLength = input.readString();
            xrayFragmentInterval = input.readString();
            xrayFragmentMaxSplit = input.readString();
        }
    }

    @NotNull
    @Override
    public ShadowsocksBean clone() {
        return KryoConverters.deserialize(new ShadowsocksBean(), KryoConverters.serialize(this));
    }

    public static final Creator<ShadowsocksBean> CREATOR = new CREATOR<ShadowsocksBean>() {
        @NonNull
        @Override
        public ShadowsocksBean newInstance() {
            return new ShadowsocksBean();
        }

        @Override
        public ShadowsocksBean[] newArray(int size) {
            return new ShadowsocksBean[size];
        }
    };
}
