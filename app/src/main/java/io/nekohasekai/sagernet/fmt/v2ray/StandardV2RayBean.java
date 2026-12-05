package io.nekohasekai.sagernet.fmt.v2ray;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.trojan.TrojanBean;
import moe.matsuri.nb4a.utils.JavaUtil;

public abstract class StandardV2RayBean extends AbstractBean {

    public String uuid;
    public String encryption; // or VLESS flow

    //////// End of VMess & VLESS ////////

    // "V2Ray Transport" tcp/http/ws/quic/grpc/httpupgrade
    public String type;

    public String host;

    public String path;

    // --------------------------------------- tls?

    public String security;

    public String sni;

    public String alpn;

    public String utlsFingerprint;

    public Boolean allowInsecure;

    // --------------------------------------- reality


    public String realityPubKey;

    public String realityShortId;


    // --------------------------------------- //

    public Integer wsMaxEarlyData;
    public String earlyDataHeaderName;

    public String certificates;

    // --------------------------------------- ech

    public Boolean enableECH;

    public String echConfig;
    public String echQueryServerName;
    public Boolean disableSNI;
    public String clientCert;
    public String clientKey;
    public String certPublicKeySha256;
    public String certificateSha256;
    public Boolean tlsFragment;
    public String tlsFragmentFallbackDelay;
    public Boolean tlsRecordFragment;
    public String tlsSpoof;
    public String tlsSpoofMethod;
    public Boolean authenticatedLength;

    // --------------------------------------- Mux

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


    // --------------------------------------- //

    public Integer packetEncoding; // 1:packet 2:xudp

    // --------------------------------------- Xray Plugin (v13)
    public String vlessEncryption;
    public String xhttpMode;
    public String xhttpExtra;
    public String realitySpiderX;
    public String finalMask;
    public String headerType;
    public Integer kcpMtu;
    public Integer kcpTti;
    public String grpcMode;
    public String xdriveService;
    public String xdriveSecrets;
    public String xdriveExtra;
    public String verifyPeerCertByName;
    public String mldsa65Verify;
    // v14 (Per-profile Xray Mux XUDP & Fragment/Noise)
    public Integer xrayMuxXudpConcurrency;
    public String xrayMuxXudpQuic;
    public String xrayFragmentPackets;
    public String xrayFragmentLength;
    public String xrayFragmentInterval;
    public String xrayFragmentMaxSplit;

    @Override
    public void initializeDefaultValues() {
        super.initializeDefaultValues();

        if (JavaUtil.isNullOrBlank(uuid)) uuid = "";

        if (JavaUtil.isNullOrBlank(encryption)) encryption = "";

        if (JavaUtil.isNullOrBlank(type)) type = "tcp";
        else if ("h2".equals(type)) type = "http";

        type = type.toLowerCase();

        if (JavaUtil.isNullOrBlank(host)) host = "";
        if (JavaUtil.isNullOrBlank(path)) path = "";

        if (JavaUtil.isNullOrBlank(security)) {
            if (this instanceof TrojanBean) {
                security = "tls";
            } else {
                security = "none";
            }
        }
        if (JavaUtil.isNullOrBlank(sni)) sni = "";
        if (JavaUtil.isNullOrBlank(alpn)) alpn = "";

        if (JavaUtil.isNullOrBlank(certificates)) certificates = "";
        if (JavaUtil.isNullOrBlank(earlyDataHeaderName)) earlyDataHeaderName = "";
        if (JavaUtil.isNullOrBlank(utlsFingerprint)) utlsFingerprint = "";

        if (wsMaxEarlyData == null) wsMaxEarlyData = 0;
        if (allowInsecure == null) allowInsecure = false;
        if (packetEncoding == null) packetEncoding = 0;

        if (realityPubKey == null) realityPubKey = "";
        if (realityShortId == null) realityShortId = "";

        if (enableECH == null) enableECH = false;
        if (echQueryServerName == null) echQueryServerName = "";
        if (disableSNI == null) disableSNI = false;
        if (clientCert == null) clientCert = "";
        if (clientKey == null) clientKey = "";
        if (certPublicKeySha256 == null) certPublicKeySha256 = "";
        if (certificateSha256 == null) certificateSha256 = "";
        if (tlsFragment == null) tlsFragment = false;
        if (tlsFragmentFallbackDelay == null) tlsFragmentFallbackDelay = "";
        if (tlsRecordFragment == null) tlsRecordFragment = false;
        if (tlsSpoof == null) tlsSpoof = "";
        if (tlsSpoofMethod == null) tlsSpoofMethod = "";
        if (authenticatedLength == null) authenticatedLength = false;
        if (JavaUtil.isNullOrBlank(echConfig)) echConfig = "";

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

        if (vlessEncryption == null) vlessEncryption = "";
        if (xhttpMode == null) xhttpMode = "";
        if (xhttpExtra == null) xhttpExtra = "";
        if (realitySpiderX == null) realitySpiderX = "";
        if (finalMask == null) finalMask = "";
        if (headerType == null) headerType = "";
        if (kcpMtu == null) kcpMtu = 0;
        if (kcpTti == null) kcpTti = 0;
        if (grpcMode == null) grpcMode = "";
        if (xdriveService == null) xdriveService = "";
        if (xdriveSecrets == null) xdriveSecrets = "";
        if (xdriveExtra == null) xdriveExtra = "";
        if (verifyPeerCertByName == null) verifyPeerCertByName = "";
        if (mldsa65Verify == null) mldsa65Verify = "";
        if (xrayMuxXudpConcurrency == null) xrayMuxXudpConcurrency = 8;
        if (JavaUtil.isNullOrBlank(xrayMuxXudpQuic)) xrayMuxXudpQuic = "skip";
        if (JavaUtil.isNullOrBlank(xrayFragmentPackets)) xrayFragmentPackets = "tlshello";
        if (JavaUtil.isNullOrBlank(xrayFragmentLength)) xrayFragmentLength = "50-100";
        if (JavaUtil.isNullOrBlank(xrayFragmentInterval)) xrayFragmentInterval = "10-20";
        if (JavaUtil.isNullOrBlank(xrayFragmentMaxSplit)) xrayFragmentMaxSplit = "10";

    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(14);
        super.serialize(output);
        output.writeString(uuid);
        output.writeString(encryption);
        if (this instanceof VMessBean) {
            output.writeInt(((VMessBean) this).alterId);
        }

        output.writeString(type);
        switch (type) {
            case "tcp":
            case "quic": {
                break;
            }
            case "ws": {
                output.writeString(host);
                output.writeString(path);
                output.writeInt(wsMaxEarlyData);
                output.writeString(earlyDataHeaderName);
                break;
            }
            case "http": {
                output.writeString(host);
                output.writeString(path);
                break;
            }
            case "grpc": {
                output.writeString(path);
                break;
            }
            case "httpupgrade":
            case "xhttp":
            case "splithttp":
            case "kcp":
            case "xdrive": {
                output.writeString(host);
                output.writeString(path);
                break;
            }
        }

        output.writeString(security);
        if ("tls".equals(security)) {
            output.writeString(sni);
            output.writeString(alpn);
            output.writeString(certificates);
            output.writeBoolean(allowInsecure);
            output.writeString(utlsFingerprint);
            output.writeString(realityPubKey);
            output.writeString(realityShortId);
        }

        output.writeBoolean(enableECH);
        output.writeString(echConfig);

        output.writeInt(packetEncoding);

        output.writeBoolean(enableMux);
        output.writeBoolean(muxPadding);
        output.writeInt(muxType);
        output.writeInt(muxConcurrency);
        // v7
        output.writeInt(muxMode);
        output.writeInt(muxMaxConnections);
        output.writeInt(muxMinStreams);
        // v8
        output.writeBoolean(muxBrutal);
        output.writeInt(muxBrutalUpMbps);
        output.writeInt(muxBrutalDownMbps);
        // v11 (husi-dev parity)
        output.writeString(echQueryServerName);
        output.writeBoolean(disableSNI);
        output.writeString(clientCert);
        output.writeString(clientKey);
        output.writeString(certPublicKeySha256);
        output.writeString(certificateSha256);
        output.writeBoolean(tlsFragment);
        output.writeString(tlsFragmentFallbackDelay);
        output.writeBoolean(tlsRecordFragment);
        output.writeString(tlsSpoof);
        output.writeString(tlsSpoofMethod);
        output.writeBoolean(authenticatedLength);
        // v13 (Xray plugin parity)
        output.writeString(vlessEncryption);
        output.writeString(xhttpMode);
        output.writeString(xhttpExtra);
        output.writeString(realitySpiderX);
        output.writeString(finalMask);
        output.writeString(headerType);
        output.writeInt(kcpMtu != null ? kcpMtu : 0);
        output.writeInt(kcpTti != null ? kcpTti : 0);
        output.writeString(grpcMode);
        output.writeString(xdriveService);
        output.writeString(xdriveSecrets);
        output.writeString(xdriveExtra);
        output.writeString(verifyPeerCertByName);
        output.writeString(mldsa65Verify);
        // v14
        output.writeInt(xrayMuxXudpConcurrency != null ? xrayMuxXudpConcurrency : 8);
        output.writeString(xrayMuxXudpQuic);
        output.writeString(xrayFragmentPackets);
        output.writeString(xrayFragmentLength);
        output.writeString(xrayFragmentInterval);
        output.writeString(xrayFragmentMaxSplit);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        uuid = input.readString();
        encryption = input.readString();
        if (version >= 5 && version < 12) {
            input.readString(); // legacy vlessEncryption
        }
        if (this instanceof VMessBean) {
            ((VMessBean) this).alterId = input.readInt();
        }

        type = input.readString();
        switch (type) {
            case "tcp":
            case "quic": {
                break;
            }
            case "ws": {
                host = input.readString();
                path = input.readString();
                wsMaxEarlyData = input.readInt();
                earlyDataHeaderName = input.readString();
                break;
            }
            case "http": {
                host = input.readString();
                path = input.readString();
                break;
            }
            case "grpc": {
                path = input.readString();
                if (version < 4) {
                    // 解决老版本数据的读取问题
                    input.readString();
                    input.readString();
                }
                break;
            }
            case "httpupgrade":
            case "xhttp":
            case "splithttp":
            case "kcp":
            case "xdrive": {
                host = input.readString();
                path = input.readString();
                break;
            }
        }

        security = input.readString();
        if ("tls".equals(security)) {
            sni = input.readString();
            alpn = input.readString();
            certificates = input.readString();
            allowInsecure = input.readBoolean();
            utlsFingerprint = input.readString();
            realityPubKey = input.readString();
            realityShortId = input.readString();
        }

        if (version >= 1) {
            enableECH = input.readBoolean();
            if (version >= 3) {
                echConfig = input.readString();
            } else {
                if (enableECH) {
                    input.readBoolean();
                    input.readBoolean();
                    echConfig = input.readString();
                }
            }
        } else if (version == 0) {
            // 从老版本升级上来但是 version == 0, 可能有 enableECH 也可能没有，需要做判断
            int position = input.getByteBuffer().position(); // 当前位置

            boolean tmpEnableECH = input.readBoolean();
            int tmpPacketEncoding = input.readInt();

            input.setPosition(position); // 读后归位

            if (tmpPacketEncoding != 1 && tmpPacketEncoding != 2) {
                enableECH = tmpEnableECH;
                if (enableECH) {
                    input.readBoolean();
                    input.readBoolean();
                    echConfig = input.readString();
                }
            } // 否则后一位就是 packetEncoding
        }

        packetEncoding = input.readInt();

        if (version >= 2) {
            enableMux = input.readBoolean();
            muxPadding = input.readBoolean();
            muxType = input.readInt();
            muxConcurrency = input.readInt();
        }

        // v7
        if (version >= 7) {
            muxMode = input.readInt();
            muxMaxConnections = input.readInt();
            muxMinStreams = input.readInt();
        }

        // v8
        if (version >= 8) {
            muxBrutal = input.readBoolean();
            muxBrutalUpMbps = input.readInt();
            muxBrutalDownMbps = input.readInt();
        }

        // v11
        if (version >= 11) {
            echQueryServerName = input.readString();
            disableSNI = input.readBoolean();
            clientCert = input.readString();
            clientKey = input.readString();
            certPublicKeySha256 = input.readString();
            certificateSha256 = input.readString();
            tlsFragment = input.readBoolean();
            tlsFragmentFallbackDelay = input.readString();
            tlsRecordFragment = input.readBoolean();
            tlsSpoof = input.readString();
            tlsSpoofMethod = input.readString();
            authenticatedLength = input.readBoolean();
        }

        // v13 (Xray plugin parity)
        if (version >= 13) {
            vlessEncryption = input.readString();
            xhttpMode = input.readString();
            xhttpExtra = input.readString();
            realitySpiderX = input.readString();
            finalMask = input.readString();
            headerType = input.readString();
            kcpMtu = input.readInt();
            kcpTti = input.readInt();
            grpcMode = input.readString();
            xdriveService = input.readString();
            xdriveSecrets = input.readString();
            xdriveExtra = input.readString();
            verifyPeerCertByName = input.readString();
            mldsa65Verify = input.readString();
        }
        // v14
        if (version >= 14) {
            xrayMuxXudpConcurrency = input.readInt();
            xrayMuxXudpQuic = input.readString();
            xrayFragmentPackets = input.readString();
            xrayFragmentLength = input.readString();
            xrayFragmentInterval = input.readString();
            xrayFragmentMaxSplit = input.readString();
        }

        // Note: xhttp fields are read in the switch case above when version >= 4
        // Note: kcp fields are read in the switch case above when version >= 6
    }

    public boolean isVLESS() {
        if (this instanceof VMessBean) {
            Integer aid = ((VMessBean) this).alterId;
            return aid != null && aid == -1;
        }
        return false;
    }

}
